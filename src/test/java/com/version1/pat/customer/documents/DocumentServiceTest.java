package com.version1.pat.customer.documents;

import com.google.common.eventbus.EventBus;
import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.changelog.ChangeLog;
import com.version1.pat.customer.changelog.ChangeLogId;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.documents.validation.ValidationMessage;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.excel.SheetType;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.AuthUtilsTest;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DocumentServiceTest {

    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ChangeLogService changeLogService;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private NotificationsService notificationsService;

    @Mock
    private EventBus eventBus;

    @InjectMocks
    private DocumentService documentService;

    private List<Document> mockDocs = new ArrayList<>();
    private Document mockDoc = new Document();
    private Document mockDoc1 = new Document();
    private Document mockDoc2 = new Document();
    private Document doc = new Document();

    private ChangeLog changeLog = new ChangeLog();

    private ChangeLogId changeLogId = new ChangeLogId();

    private ValidationMessage message = new ValidationMessage();

    private Map<String, Date> dataCollectionDates = new HashMap<>();

    private AuditInfo auditInfo = new AuditInfo();

    @BeforeEach
    public void setUp() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("Customer");

        auditInfo.setCreatedBy("user");

        mockDoc.setId(1L);
        mockDoc.setCustomer(customer);
        mockDoc.setDocumentName("Doc Name");
        mockDoc.setAuditInfo(auditInfo);
        mockDoc.setDocumentPath("test/1/unstructured/1/1_1_test-document.csv");
        mockDoc.setDataCollectionDate(new Date("11/01/1991"));
        mockDoc.setServerUtilizationStartDate(new Date("11/10/1990"));
        mockDoc.setServerUtilizationEndDate(new Date("11/12/1990"));
        mockDoc.setDocumentType(DocumentType.OFFLINE_TEMPLATE.getType());
        mockDoc.setDocumentStatus(DocumentStatus.SUBMITTED);
        mockDocs.add(mockDoc);

        customer.setDocuments(new HashSet<>(mockDocs));

        dataCollectionDates.put("dataCollectionDate", mockDoc.getDataCollectionDate());
        dataCollectionDates.put("serverUtilizationStartDate", mockDoc.getServerUtilizationStartDate());
        dataCollectionDates.put("serverUtilizationEndDate", mockDoc.getServerUtilizationEndDate());

        changeLogId.setEntityId(1L);
        changeLogId.setEntityType(EntityType.APPLICATION);

        changeLog.setId(changeLogId);
        changeLog.setEntityReference("APP1");
        changeLog.setDocumentId(mockDoc.getId());
        changeLog.setCustomerId(customer.getId());

        message.setMessage("Invalid data provided");
        message.setDocument(mockDoc);
        message.setCustomerId(customer.getId());
        message.setSheetName(SheetType.APPLICATION.getSheetName());
        mockDoc.setMessages(Arrays.asList(message));

        mockDoc1.setId(2L);
        mockDoc1.setCustomer(customer);
        mockDoc1.setDocumentName("New Doc");
        mockDoc1.setAuditInfo(auditInfo);
        mockDoc1.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        mockDoc1.setBespokeMappingOutput("{\"customerId\":\"1211\",\"documentId\":\"1111\",\"errors\":[\"Lengthmismatch:Expectedaxishas8elements,newvalueshave7elements\"]}");
        mockDoc1.setBespokeEtlOutput("{\"customerId\":\"1211\",\"documentId\":\"1111\",\"errors\":[\"Lengthmismatch:Expectedaxishas8elements,newvalueshave7elements\"]}");

        mockDoc2.setId(3L);
        mockDoc2.setCustomer(customer);
        mockDoc2.setDocumentName("New Doc 2");
        mockDoc2.setAuditInfo(auditInfo);
        mockDoc2.setDocumentType(DocumentType.AWS_MIGRATION_EVALUATOR.getType());
    }

    @Test
    public void testGetDocumentsForCustomer() {
        Long customerId = 1L;
        Long expected = 1L;

        when(documentRepository.getDocumentsForCustomer(customerId)).thenReturn(mockDocs);

        List<Document> actual = documentService.getDocumentsForCustomer(customerId);

        verify(documentRepository, times(1)).getDocumentsForCustomer(eq(customerId));

        assertEquals(expected, actual.get(0).getId());
        assertEquals("Doc Name", actual.get(0).getDocumentName());
    }

    @Test
    public void testDeleteDocumentsNoBlobConnection() {
        Customer customer = new Customer();
        customer.setId(1L);

        documentService.deleteDocuments(customer);
        verify(documentRepository, times(0)).deleteById(eq(customer.getId()));
        assertEquals(customer.getDocuments(), null);
    }

    @Test
    public void testUploadDocument() throws IOException {
        Customer customer = new Customer();
        customer.setId(1L);
        MockMultipartFile mockMultipartFile = new MockMultipartFile("file", "PortfolioToExcelRecordsExample.xlsx",
                "application/vnd.ms-excel", new ClassPathResource("PortfolioToExcelRecordsExample.xlsx").getInputStream());
        AuthUtilsTest.setupMock();
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        assertThrows(IllegalArgumentException.class, () -> {documentService.uploadDocument(mockMultipartFile, customer.getId(), "server-dependency",null ,"11/10/2016", "11/09/2016", "11/10/2016", "11/11/2016", "11/12/2016");});
        verify(documentRepository, atLeast(1)).save(any());
    }

    @Test
    public void testGetLatestDataCollectionDatesForCustomer() {
        Long customerId = 1L;

        when(documentRepository.getLatestDataCollectionDatesForCustomer(1L)).thenReturn(dataCollectionDates);
        when(documentRepository.getLatestServerUtilizationDatesForCustomer(1L)).thenReturn(dataCollectionDates);

        DataCollectionDatesDto dto = documentService.getLatestDataCollectionDatesForCustomer(customerId);

        verify(documentRepository, times(1)).getLatestDataCollectionDatesForCustomer(eq(customerId));
        verify(documentRepository, times(1)).getLatestServerUtilizationDatesForCustomer(eq(customerId));

        assertEquals(mockDoc.getDataCollectionDate(), dto.getDataCollectionDate());
        assertEquals(mockDoc.getServerUtilizationStartDate(), dto.getServerUtilizationStartDate());
        assertEquals(mockDoc.getServerUtilizationEndDate(), dto.getServerUtilizationEndDate());
    }

    @Test
    public void testUpdateDocument() {
        DocumentDto dto = new DocumentDto();
        dto.setBespokeMappingOutput("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"ApplicationType\"}]");
        dto.setUserRecommendedMapping("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"Environment\"}]");
        dto.setDocumentStatus(DocumentStatus.IN_PROGRESS);

        when(documentRepository.findById(1L)).thenReturn(Optional.ofNullable(mockDoc));
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, mockDoc);
        assertThrows(IllegalArgumentException.class, () -> {documentService.updateDocument(1L, mockDoc.getId(), dto);});

        verify(documentRepository, times(1)).save(eq(mockDoc));
        assertEquals(mockDoc.getBespokeMappingOutput(), dto.getBespokeMappingOutput());
        assertEquals(new JSONObject(dto.getUserRecommendedMapping()).get("customer_id"), String.valueOf(mockDoc.getCustomer().getId()));
        assertEquals(new JSONObject(dto.getUserRecommendedMapping()).get("document_id"), String.valueOf(mockDoc.getId()));
        assertEquals(new JSONObject(dto.getUserRecommendedMapping()).get("blob_file_path"), mockDoc.getDocumentPath());
        assertEquals(mockDoc.getDocumentStatus(), dto.getDocumentStatus());
        assertNull(mockDoc.getAdfOutput());
        assertNull(mockDoc.getBespokeEtlOutput());
    }

    @Test
    public void testUpdateDocumentWithoutUserMappings() {
        DocumentDto dto = new DocumentDto();
        dto.setBespokeMappingOutput("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"ApplicationType\"}]");

        when(documentRepository.findById(1L)).thenReturn(Optional.ofNullable(mockDoc));
        when(documentRepository.save(mockDoc)).thenReturn(mockDoc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, mockDoc);
        documentService.updateDocument(1L, mockDoc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(mockDoc));
        assertEquals(mockDoc.getBespokeMappingOutput(), dto.getBespokeMappingOutput());
        assertNull(mockDoc.getUserRecommendedMapping());
    }

    @Test
    public void testGetDocumentLogsForNewDocument() {
        when(documentRepository.getDocumentByIdForCustomer(1L,3L)).thenReturn(Optional.ofNullable(mockDoc2));
        when(changeLogService.getDocumentChangeLog(1L,3L)).thenReturn(Arrays.asList());

        assertEquals(mockDoc2.getDocumentType(), DocumentType.AWS_MIGRATION_EVALUATOR.getType());
        Map<String, Object> resultMap = documentService.getDocumentLogs(1L,3L);

        List<ChangeLog> changeLogs = (List<ChangeLog>) resultMap.get("changeLogs");
        List<Map<String,Object>> errors = (List<Map<String, Object>>) resultMap.get("errors");

        assertEquals(0, changeLogs.size());
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ADF_ERROR")));
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ETL_ERROR")));
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("MAPPING_ERROR")));
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("VALIDATION_ERROR")));
    }

    @Test
    public void testGetDocumentLogsWithValidationErrors() {
        when(documentRepository.getDocumentByIdForCustomer(1L,1L)).thenReturn(Optional.ofNullable(mockDoc));
        when(changeLogService.getDocumentChangeLog(1L,1L)).thenReturn(Arrays.asList(changeLog));

        assertEquals(mockDoc.getDocumentType(), DocumentType.OFFLINE_TEMPLATE.getType());
        Map<String, Object> resultMap = documentService.getDocumentLogs(1L,1L);

        List<ChangeLog> changeLogs = (List<ChangeLog>) resultMap.get("changeLogs");
        List<Map<String,Object>> errors = (List<Map<String, Object>>) resultMap.get("errors");

        assertTrue(changeLogs.size() != 0);
        assertEquals(changeLogs.get(0).getEntityReference(), changeLog.getEntityReference());
        assertEquals(changeLogs.get(0).getId().getEntityType(), changeLogId.getEntityType());

        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ADF_ERROR")));
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ETL_ERROR")));
        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("MAPPING_ERROR")));


        assertTrue(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("VALIDATION_ERROR")));
        ValidationMessage validationMessage = (ValidationMessage) errors.stream().filter(stringObjectMap -> stringObjectMap.get("type").equals("VALIDATION_ERROR")).findAny().get().get("description");
        assertEquals(validationMessage.getMessage(), message.getMessage());
        assertEquals(validationMessage.getSheetName(), message.getSheetName());
    }

    @Test
    public void testGetDocumentLogsWithoutValidationErrors() {
        when(documentRepository.getDocumentByIdForCustomer(1L,2L)).thenReturn(Optional.ofNullable(mockDoc1));
        when(changeLogService.getDocumentChangeLog(1L,2L)).thenReturn(Arrays.asList(changeLog));

        assertEquals(mockDoc1.getDocumentType(), DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        Map<String, Object> resultMap = documentService.getDocumentLogs(1L,2L);

        List<ChangeLog> changeLogs = (List<ChangeLog>) resultMap.get("changeLogs");
        List<Map<String,Object>> errors = (List<Map<String, Object>>) resultMap.get("errors");

        assertTrue(changeLogs.size() != 0);
        assertEquals(changeLogs.get(0).getEntityReference(), changeLog.getEntityReference());
        assertEquals(changeLogs.get(0).getId().getEntityType(), changeLogId.getEntityType());

        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ADF_ERROR")));
        assertTrue(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("ETL_ERROR")));
        assertEquals(errors.stream().filter(stringObjectMap -> stringObjectMap.get("type").equals("ETL_ERROR")).findAny().get().get("description"), "Lengthmismatch:Expectedaxishas8elements,newvalueshave7elements");
        assertTrue(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("MAPPING_ERROR")));
        assertEquals(errors.stream().filter(stringObjectMap -> stringObjectMap.get("type").equals("MAPPING_ERROR")).findAny().get().get("description"), "Lengthmismatch:Expectedaxishas8elements,newvalueshave7elements");

        assertFalse(errors.stream().anyMatch(stringObjectMap -> stringObjectMap.get("type").equals("VALIDATION_ERROR")));
    }

    @Test
    public void testUpdateDocumentNotificationForMappingFunctionResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.SUBMITTED);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("");
        doc.setId(4L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.PENDING);
        dto.setBespokeMappingOutput("test");

        when(documentRepository.findById(4L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        documentService.updateDocument(4L, doc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(doc));
        verify(notificationsService, times(1)).documentUpdateNotification(eq(4L),eq(doc.getId()), eq(doc.getAuditInfo().getCreatedBy()), eq(doc.getDocumentStatus().toString()), eq("Bespoke data mapping completed successfully, please check the document mapping."));
    }

    @Test
    public void testUpdateDocumentNotificationForMappingFunctionInProgressResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.SUBMITTED);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("test");
        doc.setId(4L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.IN_PROGRESS);
        dto.setUserRecommendedMapping("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"Environment\"}]");

        when(documentRepository.findById(4L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        assertThrows(IllegalArgumentException.class, () -> {documentService.updateDocument(4L, doc.getId(), dto);});

        verify(documentRepository, times(1)).save(eq(doc));
    }

    @Test
    public void testUpdateDocumentNotificationForMappingFunctionFailureResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.SUBMITTED);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("");
        doc.setId(4L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.FAILURE);
        dto.setBespokeMappingOutput("test");

        when(documentRepository.findById(4L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        documentService.updateDocument(4L, doc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(doc));
        verify(notificationsService, times(1)).documentUpdateNotification(eq(4L),eq(doc.getId()), eq(doc.getAuditInfo().getCreatedBy()), eq(doc.getDocumentStatus().toString()), eq("Bespoke data mapping failed, please check the document logs."));
    }

    @Test
    public void testUpdateDocumentNotificationForETLResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.IN_PROGRESS);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("test");
        doc.setUserRecommendedMapping("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"Environment\"}]");
        doc.setId(5L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.SUCCESS);
        dto.setBespokeEtlOutput("test2");

        when(documentRepository.findById(5L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        documentService.updateDocument(customer.getId(), doc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(doc));
        verify(notificationsService, times(1)).documentUpdateNotification(eq(customer.getId()),eq(doc.getId()), eq(doc.getAuditInfo().getCreatedBy()), eq(doc.getDocumentStatus().toString()), eq("ETL completed successfully, please check the document logs."));
    }

    @Test
    public void testUpdateDocumentNotificationForETLFailureResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.IN_PROGRESS);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("test");
        doc.setUserRecommendedMapping("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"Environment\"}]");
        doc.setId(5L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.FAILURE);
        dto.setBespokeEtlOutput("test2");

        when(documentRepository.findById(5L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        documentService.updateDocument(customer.getId(), doc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(doc));
        verify(notificationsService, times(1)).documentUpdateNotification(eq(customer.getId()),eq(doc.getId()), eq(doc.getAuditInfo().getCreatedBy()), eq(doc.getDocumentStatus().toString()), eq("ETL failed, please check the document logs."));
    }

    @Test
    public void testUpdateDocumentNotificationForETLPartialSuccessResponse() {
        Document doc = new Document();

        Customer customer = new Customer();
        customer.setId(2L);

        doc.setDocumentStatus(DocumentStatus.IN_PROGRESS);
        doc.setDocumentType(DocumentType.BESPOKE_DISCOVERY_DATA.getType());
        doc.setBespokeMappingOutput("test");
        doc.setUserRecommendedMapping("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"Environment\"}]");
        doc.setId(5L);
        doc.setAuditInfo(auditInfo);
        doc.setCustomer(customer);

        DocumentDto dto = new DocumentDto();
        dto.setDocumentStatus(DocumentStatus.PARTIAL_SUCCESS);
        dto.setBespokeEtlOutput("test2");

        when(documentRepository.findById(5L)).thenReturn(Optional.ofNullable(doc));
        when(documentRepository.save(doc)).thenReturn(doc);
        ModelMapper mapper = new ModelMapperConfig().modelMapper();
        mapper.map(dto, doc);

        documentService.updateDocument(customer.getId(), doc.getId(), dto);

        verify(documentRepository, times(1)).save(eq(doc));
        verify(notificationsService, times(1)).documentUpdateNotification(eq(customer.getId()),eq(doc.getId()), eq(doc.getAuditInfo().getCreatedBy()), eq(doc.getDocumentStatus().toString()), eq("ETL partially succeeded. Please review the document logs."));
    }
}