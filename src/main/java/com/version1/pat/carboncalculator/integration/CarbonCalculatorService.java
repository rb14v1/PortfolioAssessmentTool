package com.version1.pat.carboncalculator.integration;

import java.util.*;

import static com.version1.pat.customer.documents.DocumentType.AZURE_MIGRATE;
import static com.version1.pat.util.Constants.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.version1.pat.carboncalculator.integration.model.request.*;
import com.version1.pat.carboncalculator.integration.model.response.AggregatedEmissionProjections;
import com.version1.pat.carboncalculator.integration.model.response.AggregatedEmissions;
import com.version1.pat.carboncalculator.integration.model.response.EmissionFigures;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

@Service
@Slf4j
public class CarbonCalculatorService {
    @Autowired
    private InfrastructureRepository infrastructureRepository;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private CarbonCalculatorHttpClient httpClient;

    @Value("${carbon.calculator.url}")
    public String REST_API;

    @Value("${spring.cloud.azure.active-directory.credential.client-id}")
    private String clientId;

    @Value("${carbon.calculator.client.secret}")
    private String clientSecret;

    @Value("${carbon.calculator.client.scope}")
    private String clientScope;

    @Value("${bespoke.function.client.token.url}")
    private String clientTokenUrl;

    /**
     * Retrieves ClientId from Carbon Footprint
     *
     * @return String - containing ClientId
     */
    public String clientRegistration() {
        ResponseEntity responseEntity = httpClient.get(REST_API + EMISSIONS_REGISTRATION);
        if (responseEntity.getStatusCode() == HttpStatus.OK) {
            String body = Objects.requireNonNull(responseEntity.getBody()).toString();
            return body.replace("Your Client Id is: ", "");
        }
        return responseEntity.getStatusCode().toString();
    }

    /**
     * Calls endpoint to perform an emissions calculation
     *
     * @param uniqueId       - clientId for interactions with Carbon Footprint
     * @param infrastructure - infrastructure details provided by client
     * @param customerId    - customerId required for docType details
     */
    @Deprecated
    public void emissionsCalculation(String uniqueId, Infrastructure infrastructure, Long customerId) {
        log.info("Emissions Calculation");

        // Confirm customer has at least one source document from azure-migrate
        List<Document> docs = documentService.getDocumentsForCustomer(customerId);
        Customer customer = infrastructure.getCustomer();
        boolean azureDataPresent = false;
        for (Document doc : docs) {
            if (DocumentType.ofType(doc.getDocumentType()) == AZURE_MIGRATE) {
                azureDataPresent = true;
                break;
            }
        }
        EmissionsCalculationRequest emissionsCalculationRequest = new EmissionsCalculationRequest();
        if (azureDataPresent) {
            if (infrastructure.getHost() != null && infrastructure.getHost().hasCarbonCalcHostRequiredFields()
                && infrastructure.getHost().getDataCentre().hasAllFields()) {
//                emissionsCalculationRequest = createWorkloadObject( infrastructure, infrastructure.getHost(),
//                    infrastructure.getHost().getDataCentre());
            } else {
                log.info("Infrastructure(id={}) does not have a linked host machine or does not contains all " +
                        "host infrastructure / datacentre required properties. Please review dataset.",
                    infrastructure.getId());
                return;
            }
        } else {
            log.info(
                "Following infrastructure(id={}) record cannot contain Azure-Migrate data as document type not linked!",
                infrastructure.getId());
            return;
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            String json = ow.writeValueAsString(emissionsCalculationRequest);

            HttpEntity<String> request = new HttpEntity<>(json, headers);
            UriComponentsBuilder uriComponentsBuilder =
                UriComponentsBuilder.fromUriString(REST_API + EMISSIONS_CALCULATIONS);

            log.info("Response emissionsCalculation:" +
                httpClient.post(uriComponentsBuilder, request, EmissionFigures.class));
        } catch (Exception e) {
            log.error("Failed to perform Emissions Calculation for infrastructureId "
                + infrastructure.getId().toString(), e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    public Workload fetchWorkloadDetails(Infrastructure infrastructure, Long customerId) {
        log.info("Inside service method fetchWorkloadDetails() to generate workload object for infrastructure " + infrastructure.getName());
        Workload workload = new Workload();

        if (infrastructure.getHost() != null && infrastructure.getHost().hasCarbonCalcHostRequiredFields()
                && infrastructure.getHost().getDataCentre().hasAllFields()) {
            workload = createWorkloadObject(infrastructure, infrastructure.getHost(),
                    infrastructure.getHost().getDataCentre());
        } else {
            log.info("Infrastructure(id={}) does not have a linked host machine or does not contains all " +
                            "host infrastructure / datacentre required properties. Please review dataset.",
                    infrastructure.getId());
            return null;
        }

        return workload;
    }

    public Workload createWorkloadObject(Infrastructure infrastructure,
                                         Infrastructure hostInfrastructure,
                                         com.version1.pat.customer.portfolio.datacentre.DataCentre onPremDataCentre) {
        log.info("Inside service method createWorkloadObject() for generating workload object for infrastructure " + infrastructure.getId());

        DataCenterVirtualMachine dataCenterVirtualMachine = new DataCenterVirtualMachine();
        CloudVirtualMachine cloudVirtualMachine = new CloudVirtualMachine();
        HostMachine hostMachine = new HostMachine();
        Workload workload = new Workload();

        dataCenterVirtualMachine.setDataCentre(onPremDataCentre.getName()); // Must be present in onPremDataCenters
        dataCenterVirtualMachine.setName(infrastructure.getName());
        dataCenterVirtualMachine.setVcpUs(infrastructure.getCores());
        dataCenterVirtualMachine.setMemory(infrastructure.getRam());
        dataCenterVirtualMachine.setAverageCPUUsage(
                Double.parseDouble(infrastructure.getActualProcessorUtilization()));
        dataCenterVirtualMachine.setRunningTime(
                Optional.ofNullable(infrastructure.getRunningTimeHrsPerDay()).orElse(HOURS_PER_DAY)); // Defaults 24
        dataCenterVirtualMachine.setHdDs(infrastructure.getHddCount());
        dataCenterVirtualMachine.setSsDs(infrastructure.getSsdCount());

        hostMachine.setProcessor(hostInfrastructure.getProcessor());
        hostMachine.setSockets(hostInfrastructure.getSockets());
        hostMachine.setCores(hostInfrastructure.getCores());
        hostMachine.setThreads(hostInfrastructure.getThreads());
        double hostMemory = (double) hostInfrastructure.getRam() / MBS_IN_GB;
        hostMachine.setMemory(hostMemory);
        dataCenterVirtualMachine.setHostMachine(hostMachine);

        cloudVirtualMachine.setUniqueId(infrastructure.getId()+"_"+infrastructure.getName());
        cloudVirtualMachine.setName(infrastructure.getRecommendedSize());
        cloudVirtualMachine.setProvider(infrastructure.getRecommendedProvider());
        cloudVirtualMachine.setRegion(infrastructure.getRecommendedRegion());
        cloudVirtualMachine.setRunningTime(
                Optional.ofNullable(infrastructure.getRecommendedUpTime()).orElse(HOURS_PER_DAY)); // Default to 24
        cloudVirtualMachine.setAvgCPUUtilisation(
                Double.parseDouble(infrastructure.getActualProcessorUtilization()));
        cloudVirtualMachine.setHdDs(infrastructure.getTier4StorageCount());
        cloudVirtualMachine.setSsDs(
                infrastructure.getTier1StorageCount() + infrastructure.getTier2StorageCount() +
                        infrastructure.getTier3StorageCount());

        workload.setDataCenterVirtualMachine(dataCenterVirtualMachine);
        workload.setCloudVirtualMachine(cloudVirtualMachine);

        return workload;
    }

    /**
     * Calls endpoint to retrieve all the calculated emission projections for client
     *
     * @param clientId - Client Id for user
     * @return AggregatedEmissionProjections - Client projected emissions saving
     */
    public AggregatedEmissionProjections getClientProjectedEmissionsSaving(String clientId) {
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder
            .fromUriString(REST_API + EMISSIONS_CLIENTS + clientId + CALCULATIONS + PROJECTIONS);
        return httpClient.getProjections(uriComponentsBuilder)[0];
    }

    /**
     * Calls endpoint to retrieve single calculation emission projections for client
     *
     * @param clientId         - Client Id for user
     * @param calculationLabel - label for calculation
     * @return AggregatedEmissionProjections - Client projected emissions saving data for calculation
     */
    public AggregatedEmissionProjections getClientProjectedEmissionsSavingForCalculation(String clientId,
                                                                                         String calculationLabel) {
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder
            .fromUriString(
                REST_API + EMISSIONS_CLIENTS + clientId + CALCULATIONS_FORWARD + calculationLabel + PROJECTIONS);

        return httpClient.get(uriComponentsBuilder, AggregatedEmissionProjections.class);
    }

    /**
     * Retrieves all calculations for provided clientId
     *
     * @param clientId - Client Id for user
     * @return AggregatedEmissions - all calculation emission figures for client
     */
    public AggregatedEmissions getAllCalculationsForClient(String clientId) {
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder
            .fromUriString(REST_API + EMISSIONS_CLIENTS + clientId + CALCULATIONS);
        return httpClient.getEmissions(uriComponentsBuilder);
    }

    /**
     * Retrieves calculation for provided clientId
     *
     * @param clientId         - Client Id for user
     * @param calculationLabel - label for calculation
     * @return Figures - of emissions for single calculation for client
     */
    public EmissionFigures getCalculationForClient(String clientId, String calculationLabel) {
        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder
            .fromUriString(REST_API + EMISSIONS_CLIENTS + clientId + CALCULATIONS_FORWARD + calculationLabel);
        return httpClient.get(uriComponentsBuilder, EmissionFigures.class);
    }

    public String fetchCarbonEmissionsFigures(Long customerId, EmissionsCalculationRequest emissionsCalculationRequest) {
        try {
            log.info("Inside fetchCarbonEmissionsFigures() for fetching emission figures by calling cCal external API");
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization","Bearer "+ httpClient.getToken(clientId, clientSecret, clientScope, clientTokenUrl));

            ObjectWriter ow = new ObjectMapper().writer().withDefaultPrettyPrinter();
            String json = ow.writeValueAsString(emissionsCalculationRequest);

            HttpEntity<String> request = new HttpEntity<>(json, headers);
            UriComponentsBuilder uriComponentsBuilder =
                    UriComponentsBuilder.fromUriString(REST_API);

            return httpClient.post(uriComponentsBuilder, request, String.class);
        } catch (Exception e) {
            log.error("Failed to perform Emissions Calculation for customer "
                    + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
