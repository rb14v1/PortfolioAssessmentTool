package com.version1.pat.customer;

import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompService;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraService;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompService;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.QueryHints;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class CustomerRepositoryCustomImpl implements CustomerRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Autowired
    public CustomerRepositoryCustomImpl(EntityManager em) {
        this.em = em;
    }

    @Autowired
    private AppInfraService appInfraService;

    @Autowired
    private AppCompService appCompService;

    @Autowired
    private InfraCompService infraCompService;

    @Override
    public Customer eagerFindById(Long customerId) {
        Customer customer = em.createQuery("select distinct d from Customer d left join fetch d.applications where d.id =:customerId", Customer.class)
                .setParameter("customerId", customerId)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getSingleResult();

        customer = em.createQuery("select distinct d from Customer d left join fetch d.infrastructures where d = :customer", Customer.class)
                .setParameter("customer", customer)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getSingleResult();

        customer = em.createQuery("select distinct d from Customer d left join fetch d.components where d =:customer", Customer.class)
                .setParameter("customer", customer)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getSingleResult();

        customer = em.createQuery("select distinct d from Customer d left join fetch d.dependencies where d = :customer", Customer.class)
                .setParameter("customer", customer)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getSingleResult();

        customer = em.createQuery("select distinct d from Customer d left join fetch d.documents where d = :customer", Customer.class)
                .setParameter("customer", customer)
                .setHint(QueryHints.PASS_DISTINCT_THROUGH, false)
                .getSingleResult();

        log.info("Found Customer with id " + customerId);
        if (customer != null) {
            log.info("Related Apps count: " + customer.getApplications().size());
            log.info("Related Infra count: " + customer.getInfrastructures().size());
            log.info("Related Components count: " + customer.getComponents().size());
            log.info("Related Dependencies count: " + customer.getDependencies().size());

            List<AppInfra> appInfras = appInfraService.findByCustomerId(customer.getId());
            log.info("App-To-Infra Link count: " + appInfras.size());

            List<AppComp> appComps = appCompService.findByCustomerId(customer.getId());
            log.info("App-To-Comp Link count: " + appInfras.size());

            List<InfraComp> infraComps = infraCompService.findByCustomerId(customer.getId());
            log.info("Infra-To-Comp Link count: " + appInfras.size());

            Customer finalCustomer = customer;
            appInfras.stream().forEach(appInfra -> {
                appInfra.setApplication(finalCustomer.getApplications().stream().filter(app -> app.getId().equals(appInfra.getId().getApplicationId())).findFirst().get());
                appInfra.setInfrastructure(finalCustomer.getInfrastructures().stream().filter(infra -> infra.getId().equals(appInfra.getId().getInfrastructureId())).findFirst().get());
            });

            appComps.stream().forEach(appComp -> {
                appComp.setApplication(finalCustomer.getApplications().stream().filter(app -> app.getId().equals(appComp.getId().getApplicationId())).findFirst().get());
                appComp.setComponent(finalCustomer.getComponents().stream().filter(comp -> comp.getId().equals(appComp.getId().getComponentId())).findFirst().get());
            });

            infraComps.stream().forEach(infraComp -> {
                infraComp.setInfrastructure(finalCustomer.getInfrastructures().stream().filter(infra -> infra.getId().equals(infraComp.getId().getInfrastructureId())).findFirst().get());
                infraComp.setComponent(finalCustomer.getComponents().stream().filter(comp -> comp.getId().equals(infraComp.getId().getComponentId())).findFirst().get());
            });

            customer.getApplications().stream().forEach(application -> {
                application.setComponents(appComps.stream().filter(appComp -> appComp.getId().getApplicationId().equals(application.getId())).collect(Collectors.toSet()));
                application.setInfrastructures(appInfras.stream().filter(appInfra -> appInfra.getId().getApplicationId().equals(application.getId())).collect(Collectors.toSet()));
                application.setDependencies(finalCustomer.getDependencies().stream().filter(dependency -> dependency.getApplication() != null && dependency.getApplication().getId().equals(application.getId())).collect(Collectors.toSet()));
            });

            customer.getComponents().stream().forEach(component -> {
                component.setApplications(appComps.stream().filter(appComp -> appComp.getId().getComponentId().equals(component.getId())).collect(Collectors.toSet()));
                component.setInfrastructures(infraComps.stream().filter(infraComp -> infraComp.getId().getComponentId().equals(component.getId())).collect(Collectors.toSet()));
            });

            customer.getInfrastructures().stream().forEach(infrastructure -> {
                infrastructure.setApplications(appInfras.stream().filter(appInfra -> appInfra.getId().getInfrastructureId().equals(infrastructure.getId())).collect(Collectors.toSet()));
                infrastructure.setComponents(infraComps.stream().filter(infraComp -> infraComp.getId().getInfrastructureId().equals(infrastructure.getId())).collect(Collectors.toSet()));
            });

        }

        log.info("Returning with customer : " + customer);
        return customer;
    }
}
