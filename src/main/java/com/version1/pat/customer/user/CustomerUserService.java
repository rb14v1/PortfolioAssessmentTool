package com.version1.pat.customer.user;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class CustomerUserService {

    @Autowired
    private CustomerUsersRepository customerUsersRepository;

    @Autowired
    private ModelMapper modelMapper;

    public void saveCustomerUsers(Customer customer, List<CustomerUserDto> customerUserDtos) {
        log.info("Inside saveCustomerUsers() service class method to add respective user to customer " + customer.getId());
        List<CustomerUser> customerUsers = new ArrayList<>();
        customerUserDtos.stream().forEach(customerUserDto -> {
            CustomerUser customerUser = new CustomerUser();
            customerUser.setId(new CustomerUserId(customer.getId(), customerUserDto.getUserEmail()));
            customerUser.setCustomer(customer);
            customerUser.setUserEmail(customerUserDto.getUserEmail());
            customerUser.setIsCustomerAdmin(customerUserDto.getIsCustomerAdmin());
            customerUsers.add(customerUser);
        });
        customerUsersRepository.saveAllAndFlush(customerUsers);
    }

    public void deleteCustomerUsers(Customer customer, List<String> userEmailList) {
        log.info("Inside deleteCustomerUsers() service class method to delete respective list of customer users " + userEmailList + " associated to customer " + customer.getId());
        List<CustomerUser> usersForDeletion = customer.getCustomerUsers().stream().filter(customerUser -> userEmailList.contains(customerUser.getUserEmail())).collect(Collectors.toList());
        List<CustomerUser> existingAdminsList = customer.getCustomerUsers().stream().filter(customerUser -> customerUser.getIsCustomerAdmin().equals(true)).collect(Collectors.toList());
        List<CustomerUser> incomingAdminsList = usersForDeletion.stream().filter(customerUser -> customerUser.getIsCustomerAdmin().equals(true)).collect(Collectors.toList());
        if (existingAdminsList.size() != incomingAdminsList.size()) {
            customerUsersRepository.deleteAll(usersForDeletion);
        } else {
            log.error("Cannot delete users from existing customer " + customer.getId() + " make sure at least one customer admin present");
            throw new ApiException("Cannot delete users from existing customer " + customer.getId()+ " make sure at least one customer admin present");
        }
    }

    public List<CustomerUser> getCustomerUsers(Customer customer) {
        log.info("Inside getCustomerUsers() service class method for fetching list of linked customer user details associated to customer " + customer.getId());
        return new ArrayList<>(customer.getCustomerUsers());
    }

    public void updateCustomerUser(Customer customer, CustomerUserDto dto) {
        log.info("Inside updateCustomerUser() service class method to update respective customer user " + dto.getUserEmail() + " details associated to customer " + customer.getId());
        CustomerUser userDetailsForUpdation = customer.getCustomerUsers().stream().filter(customerUser -> dto.getUserEmail().equals(customerUser.getUserEmail())).findFirst().get();
        List<CustomerUser> existingAdminsList = customer.getCustomerUsers().stream().filter(customerUser -> customerUser.getIsCustomerAdmin().equals(true)).collect(Collectors.toList());
        if (existingAdminsList.size() > 1 || dto.getIsCustomerAdmin().equals(Boolean.TRUE)) {
            this.modelMapper.map(dto, userDetailsForUpdation);
            customerUsersRepository.save(userDetailsForUpdation);
        } else {
            log.error("Cannot update customer user " + dto.getUserEmail() + "  from existing customer " + customer.getId() + " make sure at least one customer admin present");
            throw new ApiException("Cannot update customer user " + dto.getUserEmail() + "  from existing customer " + customer.getId()+ " make sure at least one customer admin present");
        }
    }
}
