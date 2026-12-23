package com.version1.pat.customer.user;

import com.version1.pat.boot.config.ModelMapperConfig;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerRepository;
import com.version1.pat.customer.CustomerService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static java.lang.Boolean.FALSE;
import static java.lang.Boolean.TRUE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Transactional
public class CustomerUserServiceIntegrationTest {

    @Autowired
    private CustomerUsersRepository customerUsersRepository;

    @Autowired
    private CustomerUserService customerUserService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ModelMapper modelMapper;

    private Customer customer = new Customer();

    private CustomerUser customerUser = new CustomerUser();
    private CustomerUser customerUser1 = new CustomerUser();

    private Set<CustomerUser> customerUsers = new HashSet<>();

    @BeforeAll
    @Commit
    public void beforeSetup() {
        customer.setCustomerName("Customer 1");
        customer = customerRepository.save(customer);

        customerUser.setCustomer(customer);
        customerUser.setUserEmail("test3.user@version1.com");
        customerUser.setId(new CustomerUserId(customer.getId(), "test3.user@version1.com"));
        customerUser.setIsCustomerAdmin(TRUE);
        customerUser = customerUsersRepository.save(customerUser);

        customerUsers.add(customerUser);
        customer.setCustomerUsers(customerUsers);
    }

    @Test
    public void testGetCustomerUsers(){
        List<CustomerUser> customerUsers = customerUserService.getCustomerUsers(customer);
        assertEquals(customerUsers.get(0).getId().getCustomerId(), customer.getId());
        assertEquals(customerUsers.get(0).getId().getUserEmail(), "test3.user@version1.com");
        assertEquals(customerUsers.get(0).getIsCustomerAdmin(), TRUE);
    }

    @Test
    public void  testSaveCustomerUsers() {
        CustomerUserDto customerUserDto = new CustomerUserDto("test.user@version1.com", TRUE);
        CustomerUserDto customerUserDto1 = new CustomerUserDto("test1.user@version1.com", TRUE);
        CustomerUserDto customerUserDto2 = new CustomerUserDto("test2.user@version1.com", TRUE);
        customerUserService.saveCustomerUsers(customer, Arrays.asList(customerUserDto, customerUserDto1,customerUserDto2));
        List<Customer> customerList = customerService.getAllLinkedCustomers("test.user@version1.com");
        assertEquals(customerList.isEmpty(), false);
        assertEquals(customerList.get(0).getCustomerName(), "Customer 1");

        List<Customer> customerList1 = customerService.getAllLinkedCustomers("test1.user@version1.com");
        assertEquals(customerList1.isEmpty(), false);
        assertEquals(customerList1.get(0).getCustomerName(), "Customer 1");

        List<Customer> customerList2 = customerService.getAllLinkedCustomers("test2.user@version1.com");
        assertEquals(customerList2.isEmpty(), false);
        assertEquals(customerList2.get(0).getCustomerName(), "Customer 1");
    }

    @Test
    public void testDeleteCustomerUsers() {

        customerUser1.setCustomer(customer);
        customerUser1.setUserEmail("test4.user@version1.com");
        customerUser1.setId(new CustomerUserId(customer.getId(), "test4.user@version1.com"));
        customerUser1.setIsCustomerAdmin(FALSE);
        customerUser1 = customerUsersRepository.save(customerUser1);
        customerUsers.add(customerUser1);
        customer.setCustomerUsers(customerUsers);

        assertEquals(customer.getCustomerUsers().size(), 2);
        customerUserService.deleteCustomerUsers(customer, Arrays.asList(customerUser1.getUserEmail()));
        List<Customer> customerList = customerService.getAllLinkedCustomers("test4.user@version1.com");
        assertEquals(customerList.isEmpty(), true);
    }

    @Test
    public void testDeleteCustomerUsersOnlyAdmin() {
        assertThrows(ApiException.class, () -> customerUserService.deleteCustomerUsers(customer, Arrays.asList(customerUser.getUserEmail())),"Cannot delete all users from existing customer " + customer.getId()+ " make sure least one customer admins present");
        List<Customer> customerList = customerService.getAllLinkedCustomers("test3.user@version1.com");
        assertEquals(customerList.isEmpty(), false);
    }

    @Test
    public void testIsCustomerAdminColumn(){
        CustomerUser user = new CustomerUser();
        user.setCustomer(customer);
        user.setUserEmail("test.user.1@version1.com");
        user.setId(new CustomerUserId(customer.getId(), "test3.user@version1.com"));
        user.setIsCustomerAdmin(TRUE);
        user = customerUsersRepository.save(user);
        CustomerUser user1 = customerUsersRepository.getById(user.getId());
        assertEquals(user1.getIsCustomerAdmin(), true);
    }

    @Test
    public void testUpdateCustomerUser() {
        CustomerUserDto dto = new CustomerUserDto();
        dto.setUserEmail("test3.user@version1.com");
        dto.setIsCustomerAdmin(FALSE);
        assertEquals(customer.getCustomerUsers().size(), 1);
        assertEquals(customer.getCustomerUsers().stream().map(CustomerUser::getIsCustomerAdmin).findAny().get(), true);
        assertThrows(ApiException.class, () -> {customerUserService.updateCustomerUser(customer, dto);});
    }

    @Test
    public void testUpdateCustomerUserWithMoreThanOneAdmin() {
        CustomerUser user = new CustomerUser();
        user.setCustomer(customer);
        user.setUserEmail("test5.user@version1.com");
        user.setId(new CustomerUserId(customer.getId(), "test5.user@version1.com"));
        user.setIsCustomerAdmin(TRUE);
        user = customerUsersRepository.save(user);
        customer.setCustomerUsers(new HashSet<>(Arrays.asList(customerUser,user)));

        assertEquals(customer.getCustomerUsers().size(), 2);
        customer.getCustomerUsers().forEach(customerUser2 -> {
            assertEquals(customerUser2.getIsCustomerAdmin(), true);
        });
        CustomerUserDto dto = new CustomerUserDto();
        dto.setUserEmail("test5.user@version1.com");
        dto.setIsCustomerAdmin(FALSE);
        customerUserService.updateCustomerUser(customer, dto);
        assertEquals(user.getIsCustomerAdmin(), dto.getIsCustomerAdmin());
    }

}
