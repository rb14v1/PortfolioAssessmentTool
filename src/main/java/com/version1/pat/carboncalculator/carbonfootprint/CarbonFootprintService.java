package com.version1.pat.carboncalculator.carbonfootprint;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import com.version1.pat.carboncalculator.integration.model.request.EmissionsCalculationRequest;
import com.version1.pat.carboncalculator.integration.model.request.Workload;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.portfolio.datacentre.DataCentre;
import com.version1.pat.util.AuthUtils;
import com.version1.pat.carboncalculator.integration.CarbonCalculatorService;
import com.version1.pat.carboncalculator.integration.model.response.AggregatedEmissionProjections;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureService;
import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CarbonFootprintService {
    @Autowired
    private InfrastructureService infrastructureService;

    @Autowired
    private CarbonFootprintRepository carbonFootprintRepository;

    @Autowired
    private CarbonCalculatorService carbonCalculatorService;

    @Autowired
    private CustomerService customerService;

    @Deprecated
    public List<CarbonFootprint> getCarbonFootprintForCustomerOld(Long customerId) {
        log.info("Inside getCarbonFootprintForCustomerOld service method for customer " + customerId);
        if (null == carbonFootprintRepository.findExistingClientId(customerId) ||
            carbonFootprintRepository.findExistingClientId(customerId).isEmpty()) {
            return performCalculations(customerId,
                customerService.getCustomerById(customerId).getInfrastructures());
        }
        return carbonFootprintRepository.getCarbonFootprintForCustomer(customerId);
    }

    public String getCarbonFootprintForCustomer(Long customerId) {
        log.info("Inside getCarbonFootprintForCustomer service method for customer " + customerId);
        return performUpdatedCalculations(customerId, customerService.getCustomerById(customerId).getInfrastructures());
    }

    public List<CarbonFootprint> refreshEmptyInfraCarbonData(Long customerId) {
        log.info("Inside refreshEmptyInfraCarbonData service method for customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);

        List<Long> calcInfrastructureIds = carbonFootprintRepository
            .getCarbonFootprintForCustomer(customerId)
            .stream()
            .map(cf -> cf.getInfrastructure().getId())
            .distinct()
            .collect(Collectors.toList());

        List<CarbonFootprint> outOfDateCarbonData = carbonFootprintRepository
            .getCarbonFootprintForCustomer(customerId)
            .stream()
            .filter(cf -> cf.getInfrastructure().getAuditInfo().getLastModifiedDate()
                .isAfter(cf.getAuditInfo().getLastModifiedDate()))
            .distinct()
            .collect(Collectors.toList());
        outOfDateCarbonData.forEach(cf -> carbonFootprintRepository.deleteById(cf.getId()));

        List<Long> nonCalcInfrastructureIds = customer.getInfrastructures()
            .stream()
            .map(Infrastructure::getId)
            .filter(id -> !calcInfrastructureIds.contains(id))
            .collect(Collectors.toList());

        nonCalcInfrastructureIds.addAll(outOfDateCarbonData.stream()
            .map(cf -> cf.getInfrastructure().getId()).distinct().collect(Collectors.toList()));
        log.info("nonCalcInfrastructureIds + outOfDateCarbonData: " + nonCalcInfrastructureIds);

        Set<Infrastructure> data = customer.getInfrastructures()
            .stream()
            .filter(infra -> nonCalcInfrastructureIds.contains(infra.getId()))
            .collect(Collectors.toSet());
        return data.isEmpty() ? new ArrayList<>() : performCalculations(customerId, data);
    }

    public List<CarbonFootprint> findByInfrastructureId(Long customerId, String infrastructureId) {
        log.info("Inside findByLabel service method for customer " + customerId);
        return carbonFootprintRepository.findByInfrastructureId(customerId, Long.valueOf(infrastructureId));
    }

    public CarbonFootprint findByInfrastructureIdAndYear(Long customerId, Integer year, String infrastructureId) {
        log.info("Inside findByLabelAndYear service method for customer " + customerId);
        return carbonFootprintRepository.findByInfrastructureIdAndYear(customerId, year,
            Long.valueOf(infrastructureId));
    }

    @Deprecated

    private List<CarbonFootprint> performCalculations(Long customerId, Set<Infrastructure> infrastructures) {
        log.info("Inside performCalculations service method for customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        String clientId = Optional.ofNullable(carbonFootprintRepository.findExistingClientId(customerId))
            .orElseGet(() -> carbonCalculatorService.clientRegistration());

        List<CarbonFootprint> carbonFoot = new ArrayList<>();
        boolean result = Arrays.stream(HttpStatus.values()).anyMatch(status -> status.name().equals(clientId));

        if (!result) {
            String userId = AuthUtils.getLoggedInUserEmail();
            AuditInfo auditInfo = new AuditInfo(userId, LocalDateTime.now(ZoneOffset.UTC));

            for (Infrastructure infrastructure : infrastructures) {
                if (!infrastructure.hasCarbonCalcVmRequiredFields()
                    && infrastructure.getMachineType() == null || infrastructure.getMachineType().equalsIgnoreCase(
                    "physical")) {
                    log.info("Following infrastructure(id={}) does not contain all required fields to perform a " +
                        "calculation request or is physical server!", infrastructure.getId());
                    break;
                }

                carbonCalculatorService.emissionsCalculation(clientId, infrastructure, customerId);
                AggregatedEmissionProjections aggregatedEmissionProjections =
                    carbonCalculatorService.getClientProjectedEmissionsSavingForCalculation(clientId,
                        infrastructure.getId().toString());

                carbonFoot.addAll(aggregatedEmissionProjections.getEmissionProjections()
                    .stream()
                    .map(ep -> new CarbonFootprint(
                        null,
                        auditInfo,
                        clientId,
                        ep.getOnPremEmissions().getOperationalEmissions(),
                        ep.getOnPremEmissions().getEmbodiedEmissions(),
                        ep.getOnPremEmissions().getTotalEmissions(),
                        ep.getOnCloudEmissions().getOperationalEmissions(),
                        ep.getOnCloudEmissions().getEmbodiedEmissions(),
                        ep.getOnCloudEmissions().getTotalEmissions(),
                        ep.getSavings().getOperationalEmissionSavings(),
                        ep.getSavings().getEmbodiedEmissionSavings(),
                        ep.getSavings().getTotalSavings(),
                        ep.getOnPremReductionFactor(),
                        ep.getYear(),
                        infrastructure,
                            customer))
                    .collect(Collectors.toList()));
            }
            carbonFootprintRepository.saveAll(carbonFoot);
            return carbonFoot;
        }
        log.error("Did not receive clientId, received HTTP Status: {}. " +
            "Therefore emissionSaving Calculation and save not performed!", clientId);
        throw new ApiException("Did not receive clientId, received HTTP Status: " + clientId);
    }

    public String performUpdatedCalculations(Long customerId, Set<Infrastructure> infrastructures) {
        log.info("Inside performUpdatedCalculations service method for customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        Set<DataCentre> dataCentres = customer.getDataCenters();
        List<com.version1.pat.carboncalculator.integration.model.request.DataCentre> centres = new ArrayList<>();
        EmissionsCalculationRequest emissionsCalculationRequest = new EmissionsCalculationRequest();
        List<Workload> workloads = new ArrayList<>();

        dataCentres.forEach(centre -> {
            com.version1.pat.carboncalculator.integration.model.request.DataCentre dataCentre = new com.version1.pat.carboncalculator.integration.model.request.DataCentre();
            dataCentre.setCarbonIntensity(centre.getCarbonIntensity());
            dataCentre.setName(centre.getName());
            dataCentre.setPue(centre.getPue());
            centres.add(dataCentre);
        });

        emissionsCalculationRequest.setDataCentres(new ArrayList<>(centres));
        String userId = AuthUtils.getLoggedInUserEmail();
        AuditInfo auditInfo = new AuditInfo(userId, LocalDateTime.now(ZoneOffset.UTC));

        for (Infrastructure infrastructure : infrastructures) {
            if (!infrastructure.hasCarbonCalcVmRequiredFields()
                    && infrastructure.getMachineType() == null || infrastructure.getMachineType().equalsIgnoreCase(
                    "physical")) {
                log.info("Following infrastructure(id={}) does not contain all required fields to perform a " +
                        "calculation request or is physical server!", infrastructure.getId());
                continue;
            }

            workloads.add(carbonCalculatorService.fetchWorkloadDetails(infrastructure, customerId));
        }
        emissionsCalculationRequest.setLabel("emission_details_for_customer_"+customerId);
        emissionsCalculationRequest.setWorkloads(new ArrayList<>(workloads.stream().filter(Objects::nonNull).collect(Collectors.toList())));
        String response =  carbonCalculatorService.fetchCarbonEmissionsFigures(customerId, emissionsCalculationRequest);
        customerService.updateCustomerWithCalculatedEmissions(response, customer);
        return response;
    }

    public Map<String,String> getCarbonFootprintSummaryForCustomer(Long customerId) {
        log.info("Inside getCarbonFootprintSummaryForCustomer service method for fetching emission summary against customer " + customerId);
        Customer customer = customerService.getCustomerById(customerId);
        Map<String,String> emissionSummary = new HashMap<>();
        Optional.ofNullable(customer.getCarbonEmissions()).ifPresentOrElse(s -> {
            double totalSavings = 0.0;
            double totalEmissions = 0.0;
            double totalSavingsPercentage = 0.0;

            JSONArray projections = new JSONObject(s).getJSONArray("projections");
            List<JSONObject> filteredProjections = StreamSupport.stream(projections.spliterator(), false)
                    .map(val -> (JSONObject) val)
                    .filter(val -> val.getInt("dataCenterReductionFactor") == 0)
                    .collect(Collectors.toList());

            for (JSONObject projection : filteredProjections) {
                JSONObject savings = projection.getJSONObject("savings");
                JSONObject dataCenterEmissions = projection.getJSONObject("dataCenterEmissions");

                double savingsTotal = savings.getDouble("totalSavings");
                double dataCenterTotalEmissions = dataCenterEmissions.getDouble("totalEmissions");

                totalSavings += savingsTotal;
                totalEmissions += dataCenterTotalEmissions;
            }

            if (totalEmissions > 0) {
                totalSavingsPercentage = (totalSavings / totalEmissions) * 100;
            }
            emissionSummary.put("totalSavings", String.valueOf(totalSavings));
            emissionSummary.put("totalSavingsPercentage", String.valueOf(totalSavingsPercentage));
            emissionSummary.put("calculatedOn", new JSONObject(s).optString("calculatedOn", null));
        }, () -> {
            throw new ApiException("Carbon emissions not found for the customer {} " + customerId);
        });
        return emissionSummary;
    }
}
