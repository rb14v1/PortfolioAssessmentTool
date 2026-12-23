package com.version1.pat.customer.portfolio.serverdependency;

import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/serverdependencies")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class ServerDependencyController {

  @Autowired
  private ServerDependencyService serverDependencyService;

  @GetMapping
  public List<ServerDependencyDto> getServerDependenciesForCustomer(@PathVariable @NotNull Long customerId){

      log.info("getting list of server dependencies associate to customer " + customerId);
      return serverDependencyService.getServerDependenciesForCustomer(customerId);

  }
}
