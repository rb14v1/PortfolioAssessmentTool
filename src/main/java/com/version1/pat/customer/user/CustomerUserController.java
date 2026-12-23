package com.version1.pat.customer.user;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.user.authorization.IsCustomerAdminCheck;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;

@RestController
@RequestMapping("/api/customers/{customerId}/customer-users")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class CustomerUserController {

    @Autowired
    private CustomerUserService customerUserService;

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<CustomerUser>> getCustomerUsers(@PathVariable @NotNull Long customerId) {
        try {
            log.info("Fetching list of customer user details associated to customer " + customerId);
            Customer customer = customerService.getCustomerById(customerId);
            return ResponseEntity.ok(customerUserService.getCustomerUsers(customer));
        } catch (Exception e) {
            log.error("Exception occurred while fetching list of customer user details associated to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PostMapping
    @IsCustomerAdminCheck
    public ResponseEntity<Object> saveCustomerUsers(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<CustomerUserDto> customerUserDtoList) {
        try {
            log.info("Saving list of customer user details to customer " + customerId);
            Customer customer = customerService.getCustomerById(customerId);
            customerUserService.saveCustomerUsers(customer, customerUserDtoList);
            return new ResponseEntity<Object>("Successfully added users to customer " + customerId, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Exception occurred while saving list of customer user details to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PatchMapping
    @IsCustomerAdminCheck
    public ResponseEntity<Object> updateCustomerUser(@PathVariable @NotNull Long customerId, @RequestBody @NotNull CustomerUserDto dto) {
        try {
            log.info("Updating customer user details " + dto.getUserEmail() + "  associated to customer " + customerId);
            Customer customer = customerService.getCustomerById(customerId);
            customerUserService.updateCustomerUser(customer, dto);
            return new ResponseEntity<Object>("Successfully updated customer user " + dto.getUserEmail() + " details associated to customer " + customerId, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("Exception occurred while updating customer user " + dto.getUserEmail() + " details associated to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping
    @IsCustomerAdminCheck
    public ResponseEntity<Object> deleteCustomerUsers(@PathVariable @NotNull Long customerId, @RequestBody @NotNull List<String> userEmailList) {
        try {
            log.info("Deleting list of customer user details " +  userEmailList + " associated to customer " + customerId);
            Customer customer = customerService.getCustomerById(customerId);
            customerUserService.deleteCustomerUsers(customer, userEmailList);
            return new ResponseEntity<Object>("Successfully deleted users " + userEmailList + " linked to customer " + customerId, HttpStatus.OK);
        } catch (Exception e) {
            log.error("Exception occurred while deleting list of customer user details " +  userEmailList + " associated to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
