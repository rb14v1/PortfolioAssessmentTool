package com.version1.pat.customer.portfolio.serverdependency;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ServerDependencyService {

  @Autowired
  private ServerDependencyRepository serverDependencyRepository;
  @Autowired
  protected ModelMapper modelMapper;


  public List<ServerDependencyDto> getServerDependenciesForCustomer(Long customerId) {
    try{
      log.info("getting list of server dependencies associate to customer " + customerId);
      List<ServerDependency> sd = serverDependencyRepository.getServerDependenciesForCustomer(customerId);
      Map<Infrastructure, Map<Infrastructure, Long>>  counted = countBySourceAndDestination(sd);

      Map<String, ServerDependency> uniquePairs = new HashMap<>();
      for (ServerDependency serverDependency : sd) {
        String key = serverDependency.getSource().getId() + "-" + serverDependency.getDestination().getId();
        uniquePairs.put(key, serverDependency);
      }


      ModelMapper modelMapper = new ModelMapper();
      List<ServerDependencyDto> result = new ArrayList<>();
      for (ServerDependency serverDependency : uniquePairs.values()) {
        ServerDependencyDto dto = modelMapper.map(serverDependency, ServerDependencyDto.class);
        Infrastructure source = serverDependency.getSource();
        Infrastructure destination = serverDependency.getDestination();
        if (counted.containsKey(source) && counted.get(source).containsKey(destination)) {
          dto.setFrequency(counted.get(source).get(destination));
        }
        result.add(dto);
      }

      return result;
    } catch (Exception e){
      log.error("Exception occurred while fetching list of server dependencies associate to customer " + customerId);
      throw new ApiException(e.getMessage());
    }
  }
  private Map<Infrastructure, Map<Infrastructure, Long>> countBySourceAndDestination(List<ServerDependency> serverDependencies) {
    return serverDependencies.stream()
        .collect(Collectors.groupingBy(ServerDependency::getSource, Collectors.groupingBy(ServerDependency::getDestination, Collectors.counting())));
  }

}
