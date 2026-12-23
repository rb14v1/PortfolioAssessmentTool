package com.version1.pat.customer;

import com.version1.pat.customer.businesscapability.BusinessCapability;
import com.version1.pat.customer.businesscapability.SubCapability;
import com.version1.pat.customer.businesscapability.SubCapabilityApp;
import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import com.version1.pat.customer.user.CustomerUser;
import com.version1.pat.customer.user.CustomerUserId;
import com.version1.pat.util.AuthUtilsTest;

import java.util.Arrays;
import java.util.HashSet;

public class CustomerTest {

    public static Customer getMockCustomer() {
        Customer customer = new Customer();
        customer.setInfrastructures(new HashSet<>());
        customer.setApplications(new HashSet<>());
        customer.setDependencies(new HashSet<>());
        customer.setComponents(new HashSet<>());
        customer.setDocuments(new HashSet<>());
        customer.setCustomerConfigs(new HashSet<>());
        customer.setProjects(new HashSet<>());
        return customer;
    }

    public static Customer getMockCustomerFullyPopulated() {
        Customer customer = new Customer();
        customer.setId(1l);
        customer.setCustomerName("Test Customer");
        customer.setStatus("Status");
        customer.setComment("Test Comment");
        customer.setTargetCloud("Azure");
        customer.setAuditInfo(new AuditInfo());
        customer.getAuditInfo().setCreatedBy("john.bolger@version1.com");

        Application app1 = new Application();
        app1.setId(1l);
        app1.setName("App 1");

        Application app2 = new Application();
        app2.setId(2l);
        app2.setName("App 2");

        Infrastructure infra1 = new Infrastructure();
        infra1.setId(1l);
        infra1.setName("Infra 1");

        Infrastructure infra2 = new Infrastructure();
        infra2.setId(2l);
        infra2.setName("Infra 2");

        Infrastructure infra3 = new Infrastructure();
        infra3.setId(3l);
        infra3.setName("Infra 3");

        Infrastructure infra4 = new Infrastructure();
        infra4.setId(4l);
        infra4.setName("Infra 4");

        Component comp1 = new Component();
        comp1.setId(1l);
        comp1.setComponentType("Database");
        comp1.setComponentName("Db 1");

        Component comp2 = new Component();
        comp2.setId(2l);
        comp2.setComponentType("Database");
        comp2.setComponentName("Db 2");

        AppInfra app1Infra1 = new AppInfra();
        app1Infra1.setApplication(app1);
        app1Infra1.setInfrastructure(infra1);
        AppInfraId app1Infra1Id = new AppInfraId();
        app1Infra1Id.setApplicationId(app1Infra1.getApplication().getId());
        app1Infra1Id.setInfrastructureId(app1Infra1.getInfrastructure().getId());
        app1Infra1.setId(app1Infra1Id);

        AppInfra app2Infra1 = new AppInfra();
        app2Infra1.setApplication(app2);
        app2Infra1.setInfrastructure(infra1);
        AppInfraId app2Infra1Id = new AppInfraId();
        app2Infra1Id.setApplicationId(app2Infra1.getApplication().getId());
        app2Infra1Id.setInfrastructureId(app2Infra1.getInfrastructure().getId());
        app2Infra1.setId(app2Infra1Id);

        app1.setInfrastructures(new HashSet<>(Arrays.asList(app1Infra1)));
        app2.setInfrastructures(new HashSet<>(Arrays.asList(app2Infra1)));
        infra1.setApplications(new HashSet<>(Arrays.asList(app1Infra1, app2Infra1)));
        infra2.setApplications(new HashSet<>());
        infra3.setApplications(new HashSet<>());
        infra4.setApplications(new HashSet<>());

        InfraComp infra3Comp1 = new InfraComp();
        infra3Comp1.setComponent(comp1);
        infra3Comp1.setInfrastructure(infra3);
        InfraCompId infra3Comp1Id = new InfraCompId();
        infra3Comp1Id.setComponentId(infra3Comp1.getComponent().getId());
        infra3Comp1Id.setInfrastructureId(infra3Comp1.getInfrastructure().getId());
        infra3Comp1.setId(infra3Comp1Id);

        InfraComp infra4Comp2 = new InfraComp();
        infra4Comp2.setComponent(comp2);
        infra4Comp2.setInfrastructure(infra4);
        InfraCompId infra4Comp2Id = new InfraCompId();
        infra4Comp2Id.setComponentId(infra4Comp2.getComponent().getId());
        infra4Comp2Id.setInfrastructureId(infra4Comp2.getInfrastructure().getId());
        infra4Comp2.setId(infra4Comp2Id);

        comp1.setInfrastructures(new HashSet<>(Arrays.asList(infra3Comp1)));
        comp2.setInfrastructures(new HashSet<>(Arrays.asList(infra4Comp2)));
        infra3.setComponents(new HashSet<>(Arrays.asList(infra3Comp1)));
        infra4.setComponents(new HashSet<>(Arrays.asList(infra4Comp2)));
        infra1.setComponents(new HashSet<>());
        infra2.setComponents(new HashSet<>());

        AppComp app1Comp1 = new AppComp();
        app1Comp1.setComponent(comp1);
        app1Comp1.setApplication(app1);
        app1Comp1.setDescription("app1Comp1");
        AppCompId app1Comp1Id = new AppCompId();
        app1Comp1Id.setApplicationId(app1Comp1.getApplication().getId());
        app1Comp1Id.setComponentId(app1Comp1.getComponent().getId());
        app1Comp1.setId(app1Comp1Id);

        AppComp app1Comp2 = new AppComp();
        app1Comp2.setComponent(comp2);
        app1Comp2.setApplication(app1);
        app1Comp1.setDescription("app1Comp2");
        AppCompId app1Comp2Id = new AppCompId();
        app1Comp2Id.setApplicationId(app1Comp2.getApplication().getId());
        app1Comp2Id.setComponentId(app1Comp2.getComponent().getId());
        app1Comp2.setId(app1Comp2Id);

        AppComp app2Comp2 = new AppComp();
        app2Comp2.setComponent(comp2);
        app2Comp2.setApplication(app2);
        app2Comp2.setDescription("app2Comp2");
        AppCompId app2Comp2Id = new AppCompId();
        app2Comp2Id.setApplicationId(app2Comp2.getApplication().getId());
        app2Comp2Id.setComponentId(app2Comp2.getComponent().getId());
        app2Comp2.setId(app2Comp2Id);

        app1.setComponents(new HashSet<>(Arrays.asList(app1Comp1, app1Comp2)));
        app2.setComponents(new HashSet<>(Arrays.asList(app2Comp2)));
        comp1.setApplications(new HashSet<>(Arrays.asList(app1Comp1)));
        comp2.setApplications(new HashSet<>(Arrays.asList(app1Comp2, app2Comp2)));

        Dependency dep1 = new Dependency();
        dep1.setApplication(app1);
        dep1.setComments("Dep 1");
        customer.setDependencies(new HashSet<>(Arrays.asList(dep1)));

        BusinessCapability cap1 = new BusinessCapability();
        cap1.setCustomer(customer);
        cap1.setId(1l);
        cap1.setName("External");

        BusinessCapability cap2 = new BusinessCapability();
        cap2.setCustomer(customer);
        cap2.setId(2l);
        cap2.setName("Internal");

        customer.setBusinessCapabilities(new HashSet<>(Arrays.asList(cap1, cap2)));

        SubCapability subCapability1 = new SubCapability();
        subCapability1.setBusinessCapability(cap1);
        subCapability1.setName("Finance");

        cap1.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability1)));

        SubCapabilityApp subCapApp1 = new SubCapabilityApp();
        subCapApp1.setApplication(app1);
        subCapApp1.setSubCapability(subCapability1);

        subCapability1.setApplications(new HashSet<>(Arrays.asList(subCapApp1)));
        app1.setSubCapabilities(new HashSet<>(Arrays.asList(subCapApp1)));

        SubCapability subCapability2 = new SubCapability();
        subCapability2.setBusinessCapability(cap2);
        subCapability2.setName("Online");

        cap2.setSubCapabilities(new HashSet<>(Arrays.asList(subCapability2)));

        SubCapabilityApp subCapApp2 = new SubCapabilityApp();
        subCapApp2.setApplication(app2);
        subCapApp2.setSubCapability(subCapability2);

        subCapability2.setApplications(new HashSet<>(Arrays.asList(subCapApp2)));
        app2.setSubCapabilities(new HashSet<>(Arrays.asList(subCapApp2)));

        MigrationRecord migrationRecord = new MigrationRecord();
        migrationRecord.setStatus(MigrationStatus.NOT_STARTED);
        migrationRecord.setPortfolioEntityId(app1.getId());
        migrationRecord.setPortfolioEntityType(EntityType.APPLICATION);

        MigrationRecord migrationRecord1 = new MigrationRecord();
        migrationRecord1.setStatus(MigrationStatus.NOT_STARTED);
        migrationRecord1.setPortfolioEntityId(infra1.getId());
        migrationRecord1.setPortfolioEntityType(EntityType.INFRASTRUCTURE);

        MigrationRecord migrationRecord2 = new MigrationRecord();
        migrationRecord2.setStatus(MigrationStatus.NOT_STARTED);
        migrationRecord2.setPortfolioEntityId(comp1.getId());
        migrationRecord2.setPortfolioEntityType(EntityType.COMPONENT);

        Project project = new Project();
        project.setId(1L);
        project.setCustomer(customer);

        Migration migration = new Migration(project);
        migration.setId(1L);

        MigrationWave migrationWave = new MigrationWave();
        migrationWave.setId(2L);
        migrationWave.setName("Wave1");
        migrationWave.setMigration(migration);
        migrationWave.setMigrationRecords(new HashSet<>(Arrays.asList(migrationRecord, migrationRecord1, migrationRecord2)));

        migrationRecord.setMigrationWave(migrationWave);
        migrationRecord1.setMigrationWave(migrationWave);
        migrationRecord2.setMigrationWave(migrationWave);

        project.setMigration(migration);
        migration.setWaves(Arrays.asList(migrationWave));

        CustomerUser customerUser = new CustomerUser();
        customerUser.setIsCustomerAdmin(Boolean.TRUE);
        customerUser.setUserEmail(AuthUtilsTest.EMAIL);
        customerUser.setCustomer(customer);
        customerUser.setId(new CustomerUserId(customer.getId(), AuthUtilsTest.EMAIL));

        customer.setInfrastructures(new HashSet<>(Arrays.asList(infra1, infra2, infra3, infra4)));
        customer.setApplications(new HashSet<>(Arrays.asList(app1, app2)));
        customer.setDependencies(new HashSet<>(Arrays.asList(dep1)));
        customer.setComponents(new HashSet<>(Arrays.asList(comp1, comp2)));
        customer.setProjects(new HashSet<>(Arrays.asList(project)));

        customer.setCustomerUsers(new HashSet<>(Arrays.asList(customerUser)));


        return customer;
    }
}
