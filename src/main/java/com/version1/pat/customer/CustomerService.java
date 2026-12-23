package com.version1.pat.customer;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.portfolio.application.ApplicationRepository;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.component.ComponentRepository;
import com.version1.pat.customer.portfolio.dependency.DependencyRepository;
import com.version1.pat.customer.portfolio.excel.PortfolioToExcelService;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureRepository;
import com.version1.pat.customer.user.CustomerUserDto;
import com.version1.pat.customer.user.CustomerUserService;
import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.util.AuthUtils;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CustomerService {

  @Autowired
  private ApplicationRepository applicationRepository;

  @Autowired
  private InfrastructureRepository infrastructureRepository;

  @Autowired
  private DependencyRepository dependencyRepository;

  @Autowired
  private ComponentRepository componentRepository;

  @Autowired
  private CustomerRepository customerRepository;

  @Autowired
  private CustomerRepositoryCustom customerRepositoryCustom;

  @Autowired
  private ApplicationService applicationService;

  @Autowired
  private CustomerConfigService CustomerConfigService;

  @Autowired
  private DocumentService documentService;

  @Autowired
  private PortfolioToExcelService portfolioToExcelService;

  @Autowired
  private ModelMapper modelMapper;

  @Autowired
  private CustomerDtoMapper customerDtoMapper;

  @Autowired
  private FieldFormattingService fieldFormattingService;

  @Autowired
  private CustomerUserService customerUserService;

  public List<Customer> getAllLinkedCustomers(String userEmail) {
    log.info("Inside getAllLinkedCustomers() method to get list of all customers for user "  + userEmail);
    return (List<Customer>) customerRepository.getAllLinkedCustomers(userEmail);
  }

  public Customer getCustomerById(Long customerId) {
    log.info(
            "Inside getCustomerById service method for fetching customer details for customer "
                    + customerId);
    return customerRepository.findById(customerId).get();
  }

  public CustomerDto getCustomerDto(Long customerId) {
    return customerDtoMapper.toDto(customerRepositoryCustom.eagerFindById(customerId));
  }

  public Customer getCustomerByIdWithEagerLoad(Long customerId) {
    log.info("Inside getCustomerByIdWithEagerLoad fetching customer " + customerId);
    return customerRepositoryCustom.eagerFindById(customerId);
  }

  public Customer addCustomer(CustomerDto customerDto) {
    log.info("Inside addCustomer " + customerDto);
    Customer customer = new Customer();
    fieldFormattingService.format(customerDto);
    modelMapper.map(customerDto, customer);
    AuditInfo auditInfo = new AuditInfo(AuthUtils.getLoggedInUserEmail(),
        LocalDateTime.now(ZoneOffset.UTC));
    customer.setAuditInfo(auditInfo);
    customerRepository.save(customer);
    CustomerConfigService.copyDefaultCustomerConfig(customer.getId());
    customerUserService.saveCustomerUsers(customer, Collections.singletonList(new CustomerUserDto(AuthUtils.getLoggedInUserEmail(), Boolean.TRUE)));
    return customer;
  }

  public void updateCustomer(CustomerDto customerDto, Long customerId) {
    log.info("Inside updateCustomer for customer "+ customerId);
    Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
    optionalCustomer.ifPresentOrElse(customer -> {
      fieldFormattingService.format(customerDto);
      modelMapper.map(customerDto, customer);
      customer.getAuditInfo().setModifiedBy(AuthUtils.getLoggedInUserEmail());
      customer.getAuditInfo().setLastModifiedDate(LocalDateTime.now(ZoneOffset.UTC));
      customerRepository.save(customer);
    }, () -> {
      throw new ApiException("Specific customer " + customerId + " not found");
    });
  }

  public void deleteCustomer(Long customerId) {
    log.info("Inside deleteCustomer for customer " + customerId);
    Optional<Customer> optionalCustomer = customerRepository.findById(customerId);
    optionalCustomer.ifPresentOrElse(customer -> {
      documentService.deleteDocuments(customer);
      customerRepository.deleteById(customerId);
    }, () -> {
      throw new ApiException("Specific customer " + customerId + " not found");
    });
  }

  public SXSSFWorkbook downloadCustomerPortfolioAsExcel(Customer customer)
      throws Exception {
    log.info("Inside downloadCustomerPortfolioAsExcel for customer " + customer.getId());
    return portfolioToExcelService.writePortfolioToExcel(customer);
  }

    public List<Customer> getAllCustomers() {
      log.info("Inside getAllCustomers method to fetch all customer details");
      return customerRepository.findAll();
    }

  public void updateCustomerWithCalculatedEmissions(String response, Customer customer) {
    log.info("Inside updateCustomerWithCalculatedEmissions method to update customer " + customer.getId() + " with latest carbon emission details");
    customer.setCarbonEmissions(response);
    customer.getAuditInfo().setModifiedBy(AuthUtils.getLoggedInUserEmail());
    customer.getAuditInfo().setLastModifiedDate(LocalDateTime.now(ZoneOffset.UTC));
    customerRepository.save(customer);
  }
}