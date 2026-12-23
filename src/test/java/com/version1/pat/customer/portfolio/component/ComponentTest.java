package com.version1.pat.customer.portfolio.component;

import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraComp;
import com.version1.pat.customer.portfolio.link_tables.infracomp.InfraCompId;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ComponentTest {

    @Test
    public void removeComponentTest() {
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

        AppComp appComp = new AppComp();
        appComp.setComponent(component);
        appComp.setApplication(application1);
        appComp.setDescription("App Compo linking");
        appComp.setId(new AppCompId(application1.getId(), component.getId()));

        application1.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));

        infrastructure.setComponents(new HashSet<>(Arrays.asList(infraComp)));
        component.setInfrastructures(new HashSet<>(Arrays.asList(infraComp)));

        application1.setComponents(new HashSet<>(Arrays.asList(appComp)));
        component.setApplications(new HashSet<>(Arrays.asList(appComp)));

        component.removeComponent();

        assertTrue(component.getApplications().size() == 0);
        assertTrue(component.getInfrastructures().size() == 0);
    }

    @Test
    public void testResetOfScopeValueFromTrueToFalse() throws IllegalAccessException {
        Component component = new Component();
        component.setComponentName("comp 1");
        component.setInScope(false);
        component.calculateEntityCompleteness();
        assertEquals(0, component.getDataCompletenessDerived());

        component.setInScope(true);
        component.calculateEntityCompleteness();
        assertEquals(12, component.getDataCompletenessDerived());
    }
}
