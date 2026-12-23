package com.version1.pat.customer.documents;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.TimeUnit;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobContainerClientBuilder;
import com.azure.storage.blob.models.DeleteSnapshotsOptionType;
import com.azure.storage.blob.specialized.BlobInputStream;
import com.azure.storage.queue.QueueClient;
import com.azure.storage.queue.QueueClientBuilder;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.changelog.ChangeLog;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.util.AuthUtils;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.notifications.DownloadStep;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@Slf4j
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ChangeLogService changeLogService;

    @Value("${blob.connection-string}")
    private String connectionString;

    @Value("${blob.container-name}")
    private String containerName;

    @Value("${blob.bespoke-container-name}")
    private String bespokeContainerName;

    @Value("${blob.bespoke-storage-queue-name}")
    private String bespokeQueueName;

    @Value("classpath:Offline-Portfolio-Template.xlsx")
    private Resource template;

    @Autowired
    private NotificationsService notificationsService;

    @Autowired
    private ModelMapper modelMapper;


    public Optional<Document> findById(Long documentId) {
        return documentRepository.findById(documentId);
    }

    public List<Document> getDocumentsForCustomer(Long customerId) {
        log.info("Entered into getDocumentsForCustomer method for customer " + customerId);
        return documentRepository.getDocumentsForCustomer(customerId);
    }

    public void uploadDocument(MultipartFile file, Long customerId, String fileType, String reference)
        throws IOException {

        log.info("Entered into uploadDocument method for customer " + customerId);
        uploadDocument(file, customerId, fileType, reference, null, null, null, null, null);
    }

    public void uploadDocument(MultipartFile file, Long customerId, String fileType, String reference, String dataCollectionDate, String serverUtilizationStartDate, String serverUtilizationEndDate, String serverDependencyDataCollectionStart, String serverDependencyDataCollectionEnd)
            throws IOException {
        log.info("Entered into overloaded uploadDocument method for customer " + customerId);
        Customer customer = customerRepository.findById(customerId).get();
        customer.setServerDependencyDataCollectionStart(DateUtils.stringToDate(serverDependencyDataCollectionStart));
        customer.setServerDependencyDataCollectionEnd(DateUtils.stringToDate(serverDependencyDataCollectionEnd));
        customerRepository.save(customer);
        Document document = saveDocumentToDatabase(customer, fileType, dataCollectionDate, serverUtilizationStartDate, serverUtilizationEndDate);
        document.updateDocumentNameAndDocumentPath(file.getOriginalFilename(), fileType, reference);
        documentRepository.save(document);
        log.info("File path: " + document.getDocumentPath());
        uploadToBlobStorage(file, document);
    }

    private Document saveDocumentToDatabase(Customer customer, String fileType, String dataCollectionDate, String startStorageUtilizationDate, String endStorageUtilizationDate) {
        log.info("Adding new document for customer " + customer.getId());
        Document document = new Document();
        AuditInfo auditInfo = new AuditInfo();
        auditInfo.setCreatedBy(AuthUtils.getLoggedInUserEmail());
        auditInfo.setCreatedDate(LocalDateTime.now(ZoneOffset.UTC));
        document.setCustomer(customer);
        document.setDocumentStatus(DocumentStatus.SUBMITTED);
        document.setDocumentType(fileType);
        document.setAuditInfo(auditInfo);
        document.setDataCollectionDate(DateUtils.stringToDate(dataCollectionDate));
        document.setServerUtilizationStartDate(DateUtils.stringToDate(startStorageUtilizationDate));
        document.setServerUtilizationEndDate(DateUtils.stringToDate(endStorageUtilizationDate));
        documentRepository.save(document);
        return document;
    }

    public void deleteDocuments(Customer customer) {
        if (Optional.ofNullable(customer.getDocuments()).filter(documents -> !documents.isEmpty()).isPresent()) {
            try {
                log.info("Deleting all documents associated with the customer " + customer.getId());
                BlobContainerClient container = new BlobContainerClientBuilder().connectionString(
                        connectionString).containerName(containerName).buildClient();
                customer.getDocuments().stream().forEach((document) -> {
                    deleteCleanContainerDocuments(document.getDocumentPath(), document.getDocumentType(), customer.getId());
                    BlobClient blob = container.getBlobClient(document.getDocumentPath());
                    deleteBlob(document.getDocumentPath(), blob);
                });
            } catch (Exception e) {
                log.error("Exception deleting documents for customer " + customer.getId(), e);
                throw new ApiException(e.getLocalizedMessage());
            }
        }
    }

    private BinaryData downloadFile(String filePath) {
        long startTimeForDownload = Calendar.getInstance().getTime().getTime();
        log.info("Downloading file at path " + filePath);
        BinaryData data = null;
        BlobContainerClient container = new BlobContainerClientBuilder().connectionString(
            connectionString).containerName(containerName).buildClient();

        BlobClient blobClient = container.getBlobClient(filePath);
        try (BlobInputStream blobIS = blobClient.openInputStream()) {
            blobIS.read();
            data = blobClient.downloadContent();
        } catch (IOException e) {
            e.printStackTrace();
        }
        long endTimeForDownload = Calendar.getInstance().getTime().getTime();
        log.info("Time taken to download file from blob storage completed in.. " +
            ((endTimeForDownload - startTimeForDownload) / 1000) + " seconds");
        return data;
    }

    public XSSFWorkbook downloadWorkbook(Customer customer) {
        log.info("Entered downloadWorkbook for customer " + customer.getId());

        long startTime = Calendar.getInstance().getTime().getTime();

        notificationsService.notifyDownloadBegun(customer.getId());

        byte[] bytes;
        XSSFWorkbook workbook;
        try {
            if (customer.getLastUploadedOfflinePortfolioDoc().isPresent()) {
                BinaryData data = downloadFile(customer.getLastUploadedOfflinePortfolioDoc().get().getDocumentPath());
                InputStream is = new ByteArrayInputStream(data.toBytes());
                is.reset();
                workbook = new XSSFWorkbook(is);
            } else {
                workbook = new XSSFWorkbook(this.template.getInputStream());
            }
        } catch (Exception e) {
            log.error("Exception downloading workbook for  " + customer.getId() + ". Error = " + e.getMessage(), e);
            throw new ApiException(
                "Exception downloading workbook for  " + customer.getId() + ". Error = " + e.getMessage());
        }

        notificationsService.downloadUpdate(customer.getId(), DownloadStep.STEP_1_WORKBOOK_LOADED);

        long endTime = Calendar.getInstance().getTime().getTime();
        log.info(
            "Download document for customer " + customer.getId() + " completed in " + ((endTime - startTime) / 1000) +
                " seconds");

        log.info("Exiting downloadWorkbook for customer " + customer.getId());
        return workbook;
    }

    byte[] downloadExcelTemplate() {
        try {
            return this.template.getInputStream().readAllBytes();
        } catch (Exception e) {
            log.error("Exception occurred in downloadExcelTemplate. Error = " + e.getMessage(), e);
            throw new ApiException("Exception occurred in downloadExcelTemplate. Error = " + e.getMessage());
        }
    }

    byte[] downloadDoc(Long customerId, Long documentId) {
        byte[] bytes = null;
        try {
            Optional<Document> doc = documentRepository.getDocumentByIdForCustomer(customerId, documentId);
            if(doc.isPresent())
                bytes = downloadFile(doc.get().getDocumentPath()).toBytes();
        } catch (Exception e) {
            log.error("Exception occurred in downloadExcelTemplate. Error = " + e.getMessage(), e);
            throw new ApiException("Exception occurred in downloadExcelTemplate. Error = " + e.getMessage());
        }
        return bytes;
    }

    void deleteCleanContainerDocuments(String documentPath, String documentType, Long customerId) {
        try {
            log.info("Deleting all documents associated with the customer " + customerId + " present in clean container");
            BlobContainerClient container = new BlobContainerClientBuilder().connectionString(
                    connectionString).containerName("clean").buildClient();
            String actualDocumentName = (FilenameUtils.removeExtension(FilenameUtils.getName(documentPath)).replaceAll(" ", "_")).replaceAll("_-_","_").toLowerCase();
            String actualDocumentPath = FilenameUtils.getPath(documentPath).concat(actualDocumentName);
            if (documentType.equals("customer-data")) {
                for (SheetType sheetType : SheetType.values()){
                    String sheetPath = actualDocumentPath.concat("_"+sheetType.getSheetName().toLowerCase()+".json");
                    BlobClient blob = container.getBlobClient(sheetPath);
                    deleteBlob(sheetPath, blob);
                    sheetPath = null;
                }
            } else if (documentType.equals("azure-migrate")) {
                String allAssessedMachinesFilePath = actualDocumentPath.concat("_all_assessed_machines.json");
                BlobClient blob = container.getBlobClient(allAssessedMachinesFilePath);
                deleteBlob(allAssessedMachinesFilePath, blob);
            } else if (documentType.equals("movere-infrastructure")) {
                String movereInfraFilePath = actualDocumentPath.concat(".json");
                BlobClient blob = container.getBlobClient(movereInfraFilePath);
                deleteBlob(movereInfraFilePath, blob);
            }
        } catch (Exception e) {
            log.error("Exception deleting documents linked to customer " + customerId + " present in clean container", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    void deleteBlob(String documentPath, BlobClient blob){
        try{
            log.info("entered into deleteBlob method to delete file present under path " + documentPath);
            if (documentPath != null && blob.exists()) {
                blob.deleteWithResponse(DeleteSnapshotsOptionType.INCLUDE, null, null, null);
                log.info("Deleted document present at path " + documentPath);
            }
        } catch (Exception e) {
            log.error("Exception occurred under deleteBlob method to delete file present under path " + documentPath);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    void uploadToBlobStorage(MultipartFile file, Document document) throws IOException {
        BlobContainerClient container;
        if (document.getDocumentType().equalsIgnoreCase("bespoke-discovery-data") || document.getDocumentType().equalsIgnoreCase("server-dependencies")) {
            container = new BlobContainerClientBuilder().connectionString(
                    connectionString).containerName(bespokeContainerName).buildClient();
        } else {
            container = new BlobContainerClientBuilder().connectionString(
                    connectionString).containerName(containerName).buildClient();
        }
        BlobClient blob = container.getBlobClient(document.getDocumentPath());
        blob.upload(file.getInputStream(), file.getSize(), true);
    }

    public DataCollectionDatesDto getLatestDataCollectionDatesForCustomer(Long customerId) {
        DataCollectionDatesDto dto  = new DataCollectionDatesDto();
        Map<String, Date> latestDataCollectionDate = documentRepository.getLatestDataCollectionDatesForCustomer(customerId);
        Map<String, Date> latestServerDates = documentRepository.getLatestServerUtilizationDatesForCustomer(customerId);
        if (!latestDataCollectionDate.isEmpty()) {
            dto.setDataCollectionDate(latestDataCollectionDate.get("dataCollectionDate"));
            if (latestServerDates.get("serverUtilizationStartDate") != null && latestServerDates.get("serverUtilizationEndDate") != null) {
                dto.setServerUtilizationStartDate(latestServerDates.get("serverUtilizationStartDate"));
                dto.setServerUtilizationEndDate(latestServerDates.get("serverUtilizationEndDate"));
                long diff = dto.getServerUtilizationEndDate().getTime() - dto.getServerUtilizationStartDate().getTime();
                dto.setTotalServerUtilizationDays(String.valueOf(TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS)));
            }
        }
        return dto;
    }

    public void updateDocument(Long customerId, Long documentId, DocumentDto dto) {
        log.info("Entered updateDocument method for updating document " + documentId + " associated with customer " + customerId);
        Optional<Document> document = documentRepository.findById(documentId);
        if (document.isEmpty()) {
            throw new ApiException("Specific document " + documentId + " not found for customer " + customerId);
        } else if (dto.getUserRecommendedMapping() != null) {
            try {
                JSONArray userRecommendedMapping = new JSONArray(dto.getUserRecommendedMapping());
                Map<String,Object> payload = new HashMap<>();
                payload.put("customer_id", String.valueOf(customerId));
                payload.put("document_id", String.valueOf(documentId));
                payload.put("blob_file_path", document.get().getDocumentPath());
                payload.put("mapping",userRecommendedMapping);
                dto.setUserRecommendedMapping(new JSONObject(payload).toString());
            } catch (Exception e) {
                throw new ApiException("Provided user recommended mapping is not a proper JSON array " + dto.getUserRecommendedMapping() + " associated with document " + documentId + " for customer " + customerId);
            }
        }
        this.modelMapper.map(dto, document.get());
        var entity = documentRepository.save(document.get());
        if (dto.getUserRecommendedMapping() != null) {
            QueueClient queueClient = new QueueClientBuilder()
                    .connectionString(connectionString)
                    .queueName(bespokeQueueName)
                    .buildClient();
            byte[] messageBytes = dto.getUserRecommendedMapping().getBytes(StandardCharsets.UTF_8);
            String base64EncodedMessage = Base64.getEncoder().encodeToString(messageBytes);
            queueClient.sendMessage(base64EncodedMessage);
            entity.setDocumentStatus(DocumentStatus.IN_PROGRESS);
            documentRepository.save(entity);
        }
        Optional.of(entity.getDocumentType().equalsIgnoreCase(DocumentType.BESPOKE_DISCOVERY_DATA.getType())).ifPresent(doc -> {
            if (entity.getBespokeMappingOutput() != null && Optional.ofNullable(entity.getUserRecommendedMapping()).isEmpty()) {
                Optional.of(entity)
                        .filter(e -> e.getDocumentStatus() == DocumentStatus.PENDING)
                        .ifPresentOrElse(
                                e -> notificationsService.documentUpdateNotification(customerId, e.getId(), e.getAuditInfo().getCreatedBy(), e.getDocumentStatus().toString(), "Bespoke data mapping completed successfully, please check the document mapping."),
                                () -> { notificationsService.documentUpdateNotification(customerId, entity.getId(), entity.getAuditInfo().getCreatedBy(), entity.getDocumentStatus().toString(), "Bespoke data mapping failed, please check the document logs."); }
                        );
            } else {
                Optional.of(entity)
                        .filter(e -> e.getDocumentStatus() == DocumentStatus.IN_PROGRESS)
                        .ifPresentOrElse(
                                e -> notificationsService.documentUpdateNotification(customerId, e.getId(), e.getAuditInfo().getCreatedBy(), e.getDocumentStatus().toString(), "Mapping instructions successfully submitted to ETL."),
                                () -> {
                                    Optional.of(entity)
                                            .filter(e -> e.getDocumentStatus() == DocumentStatus.PARTIAL_SUCCESS)
                                            .ifPresentOrElse(
                                                    e -> notificationsService.documentUpdateNotification(customerId, e.getId(), e.getAuditInfo().getCreatedBy(), e.getDocumentStatus().toString(), "ETL partially succeeded. Please review the document logs."),
                                                    () -> {
                                                        Optional.of(entity)
                                                                .filter(e -> e.getDocumentStatus() == DocumentStatus.SUCCESS)
                                                                .ifPresentOrElse(
                                                                        e -> notificationsService.documentUpdateNotification(customerId, e.getId(), e.getAuditInfo().getCreatedBy(), e.getDocumentStatus().toString(), "ETL completed successfully, please check the document logs."),
                                                                        () -> { notificationsService.documentUpdateNotification(customerId, entity.getId(), entity.getAuditInfo().getCreatedBy(), entity.getDocumentStatus().toString(), "ETL failed, please check the document logs."); }
                                                                );
                                                    }
                                            );
                                    });

            }
        });
    }

    public Map<String, Object> getDocumentLogs(Long customerId, Long documentId) {
        log.info("Entered getDocumentLogs method for fetching success/failure logs associated with document " + documentId + " linked to customer " + customerId);
        Map<String, Object> result = new HashMap<>();
        List<Map<String,Object>> errors = new ArrayList<>();
        Optional<Document> document = documentRepository.getDocumentByIdForCustomer(customerId, documentId);
        List<ChangeLog> changeLogs = changeLogService.getDocumentChangeLog(customerId, documentId);
        if (document.isEmpty()) {
            throw new ApiException("Specific document " + documentId + " not found for customer " + customerId);
        }
        result.put("changeLogs", changeLogs != null || changeLogs.size() != 0 ? changeLogs : "");
        Optional.ofNullable(document.get().getMessages()).ifPresent(validationMessages -> validationMessages.forEach(validationMessage -> {
            errors.add(Map.of("type","VALIDATION_ERROR","description",validationMessage));
        }));
        if (document.get().getDocumentType().equalsIgnoreCase("bespoke-discovery-data")) {
            Optional.ofNullable(document.get().getBespokeEtlOutput()).ifPresent(s -> {
                List<String> errorLists = getBespokeErrorDetails(s, documentId);
                errorLists.forEach(error -> {
                    errors.add(Map.of("type","ETL_ERROR","description",error));
                });
            });
            Optional.ofNullable(document.get().getBespokeMappingOutput()).ifPresent(s -> {
                List<String> errorLists = getBespokeErrorDetails(s, documentId);
                errorLists.forEach(error -> {
                    errors.add(Map.of("type","MAPPING_ERROR","description",error));
                });
            });
        } else {
            Optional.ofNullable(document.get().getAdfOutput()).ifPresent(s -> {
                errors.add(Map.of("type","ADF_ERROR","description",document.get().getAdfOutput()));
            });
        }
        result.put("errors", errors);
        return result;
    }

    private List<String> getBespokeErrorDetails (String bespokeOutput, Long documentId) {
        log.info("Entered getBespokeErrorDetails method for fetching error details for associated document " + documentId);
        JSONObject output = new JSONObject(bespokeOutput);
        List<String> errorLogs = new ArrayList<>();
        if ( output.has("errors")) {
            JSONArray errorsArray = output.getJSONArray("errors");
            for (int i = 0; i < errorsArray.length(); i++) {
                errorLogs.add(errorsArray.getString(i));
            }
        }
        return errorLogs;
    }


}