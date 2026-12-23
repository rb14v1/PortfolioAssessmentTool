package com.version1.pat.customer;

import com.version1.pat.boot.config.JacksonConfig;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck;
import com.version1.pat.customer.user.authorization.IsCustomerAdminCheck;
import com.version1.pat.features.Feature;
import com.version1.pat.features.PATFeatureService;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.AuthUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class CustomerController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private NotificationsService notificationsService;

    @Autowired
    private PATFeatureService patFeatureService;

    @GetMapping
    @ExcludeFromAuthorisationCheck
    public List<Customer> getAllCustomers() {
        try {
            List<Customer> customers = new ArrayList<>();
            log.info("Fetching List of customers present... ");
            if (patFeatureService.isEnabled(Feature.CUSTOMER_AUTH_CHECK)) {
                customers = customerService.getAllLinkedCustomers(AuthUtils.getLoggedInUserEmail());
            } else {
                customers = customerService.getAllCustomers();
            }
            return customers;
        } catch (Exception e) {
            log.error("Failed to fetch List of customers... ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{customerId}")
    public MappingJacksonValue getCustomerById(@PathVariable @NotNull Long customerId,
                                               @RequestParam(defaultValue = "summary") String view) {
        try {
            log.info("Entered getCustomerById for customer " + customerId + " and view " + view);
            MappingJacksonValue value = new MappingJacksonValue(customerService.getCustomerDto(customerId));
            if (view.equals("detail"))
                value.setSerializationView(JacksonConfig.Views.DETAIL.class);
            else
                value.setSerializationView(JacksonConfig.Views.SUMMARY.class);
            return value;
        } catch (Exception e) {
            log.error("Exception in getCustomerDetailed for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PostMapping
    @ExcludeFromAuthorisationCheck
    public ResponseEntity<Customer> addCustomer(
            @RequestBody @NotNull CustomerDto customerDto) {
        try {
            log.info("Creating new customer for client " + customerDto.getCustomerName());
            Customer customer = customerService.addCustomer(customerDto);
            return new ResponseEntity<Customer>(customer, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error(
                "Exception occurred while creating new customer for client "
                    + customerDto.getCustomerName(),
                e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PatchMapping("/{customerId}")
    @IsCustomerAdminCheck
    public ResponseEntity<Object> updateCustomer(@PathVariable @NotNull Long customerId,
                                                 @RequestBody @NotNull CustomerDto customerDto) {
        try {
            log.info("Updating customer details for customer " + customerId);
            customerService.updateCustomer(customerDto, customerId);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while updating customer details for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping("/{customerId}")
    @IsCustomerAdminCheck
    public ResponseEntity<Object> deleteCustomer(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Deleting customer details for customer " + customerId);
            customerService.deleteCustomer(customerId);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while deleting customer details for customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping(value = "/{customerId}/download", consumes = {
            MediaType.APPLICATION_OCTET_STREAM_VALUE}, produces = {
            MediaType.APPLICATION_OCTET_STREAM_VALUE})
    public ResponseEntity<ByteArrayResource> downloadPortfolioAsExcel(
            @PathVariable @NotNull Long customerId) throws IOException {
        try {
            long startTime = Calendar.getInstance().getTime().getTime();
            log.info("Downloading offline portfolio file for customer " + customerId);
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
            SXSSFWorkbook workbook = customerService.downloadCustomerPortfolioAsExcel(customer);
            HttpHeaders header = new HttpHeaders();
            header.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            header.set(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename= " + customer.getCustomerName() + "_Portfolio.xlsx");
            long startTimeForWriting = Calendar.getInstance().getTime().getTime();
            workbook.write(stream);
            workbook.close();
            workbook.dispose();
            notificationsService.downloadComplete(customerId);
            long endTimeForWriting = Calendar.getInstance().getTime().getTime();
            log.info("Time taken to write stream data to workbook for customer " + customerId + " completed in " + ((endTimeForWriting - startTimeForWriting) / 1000) + " seconds");
            long endTime = Calendar.getInstance().getTime().getTime();
            log.info("Download for customer " + customerId + " completed in " + ((endTime - startTime) / 1000) + " seconds");

            return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Exception occurred downloading offline customer file for customer " + customerId, e);
            notificationsService.downloadFailed(customerId,
                "There was an unexpected error downloading the file. Please report the issue quoting this error: " + e.getMessage());
            throw new ApiException(e.getLocalizedMessage());
        }
    }

}
