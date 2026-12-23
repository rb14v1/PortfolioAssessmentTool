package com.version1.pat.customer.portfolio.infrastructure;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class InfrastructureTest {

    @Test
    public void removeInfrastructureTest() {
        Application application1 = new Application();
        application1.setId(1l);
        application1.setName("App 1");

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra 1");
        infrastructure.setId(1l);

        Component component = new Component();
        component.setComponentName("Comp 1");
        component.setId(1l);

        AppInfra appInfra = new AppInfra();
        appInfra.setApplication(application1);
        appInfra.setInfrastructure(infrastructure);
        appInfra.setDescription("App Infra linking");
        appInfra.setId(new AppInfraId(application1.getId(), infrastructure.getId()));

        InfraComp infraComp = new InfraComp();
        infraComp.setInfrastructure(infrastructure);
        infraComp.setComponent(component);
        infraComp.setDescription("Infra Compo linking");
        infraComp.setId(new InfraCompId(component.getId(), infrastructure.getId()));

        application1.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));

        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp)));
        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp)));

        infrastructure.removeInfrastructure();

        assertTrue(infrastructure.getApplications().size() == 0);
        assertTrue(infrastructure.getComponents().size() == 0);
    }


    @Test
    public void testGetCompletenessInScopeIsNull() throws IllegalAccessException {
        Infrastructure infra = new Infrastructure();
        infra.setInScope(null);
        infra.calculateEntityCompleteness();
        assertEquals(0, infra.getDataCompletenessDerived());
    }

    @Test
    public void testGetCompletenessInScopeIsTrue() throws IllegalAccessException {

        Infrastructure infra1 = new Infrastructure();
        infra1.setInScope(true);
        infra1.calculateEntityCompleteness();

        //Setting some @RequiredForCompleteness properties
        Infrastructure infra2 = new Infrastructure();
        infra2.setName("Infrastructure2");
        infra2.setInScope(true);
        infra2.setOperatingSystem("Os");
        infra2.setEndOfSupportDate(Date.valueOf("2022-12-12"));
        infra2.setAuditInfo(new AuditInfo());

        infra2.calculateEntityCompleteness();

        assertEquals(infra1.getDataCompletenessDerived(), 0);
        assertTrue(infra2.getDataCompletenessDerived() > 0 && infra2.getDataCompletenessDerived() < 100);
    }

    @Test
    public void testResetOfScopeValueFromTrueToFalseInfra() throws IllegalAccessException {
        Infrastructure infra = new Infrastructure();
        infra.setName("Infra 1");
        infra.setInScope(false);
        infra.calculateEntityCompleteness();
        assertEquals(0, infra.getDataCompletenessDerived());

        infra.setInScope(true);
        infra.calculateEntityCompleteness();
        assertEquals(25, infra.getDataCompletenessDerived());
    }
}
