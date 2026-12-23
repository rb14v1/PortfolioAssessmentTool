package com.version1.pat.customer.portfolio.application;

import com.version1.pat.customer.portfolio.dependency.Dependency;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfraId;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ApplicationTest {

    @Test
    public void testHashcodeComparison() {

        //Testing that the callSuper method works as expected, and that comparison is still based on Id column only

        Application application1 = new Application();
        application1.setId(1l);

        Application application2 = new Application();
        application2.setId(2l);

        List<Application> apps = new ArrayList<>();
        apps.add(application1);
        apps.add(application2);

        Application application3 = new Application();
        application3.setId(3l);

        assertTrue(apps.contains(application2));
        assertFalse(apps.contains(application3));

        application3.setId(2l);
        assertTrue(apps.contains(application3));

        application3.setId(3l);
        assertFalse(apps.contains(application3));
    }

    @Test
    public void removeApplicationTest() {
        Application application1 = new Application();
        application1.setId(1l);
        application1.setName("App 1");

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setName("Infra 1");
        infrastructure.setId(1l);

        Dependency dependency = new Dependency();
        dependency.setId(2l);

        AppInfra appInfra = new AppInfra();
        appInfra.setApplication(application1);
        appInfra.setInfrastructure(infrastructure);
        appInfra.setDescription("App Infra linking");
        appInfra.setId(new AppInfraId(application1.getId(), infrastructure.getId()));

        application1.setInfrastructures(new HashSet<>(Arrays.asList(appInfra)));
        infrastructure.setApplications(new HashSet<>(Arrays.asList(appInfra)));
        application1.setDependencies(new HashSet<>(Arrays.asList(dependency)));

        application1.removeApplication();

        assertTrue(application1.getInfrastructures().size() == 0);
        assertTrue(application1.getDependencies().size() == 0);
    }

    @Test
    public void testGetCompletenessInScopeIsNull() throws IllegalAccessException {
        Application app = new Application();
        app.setInScope(null);
        app.calculateEntityCompleteness();
        assertEquals(0, app.getDataCompletenessDerived());
    }


    @Test
    public void testGetCompletenessInScopeIsTrue() throws IllegalAccessException {

        Application app1 = new Application();
        app1.setInScope(true);
        app1.calculateEntityCompleteness();

        //Setting some @RequiredForCompleteness properties
        Application app2 = new Application();
        app2.setInScope(true);
        app2.setName("Application2");
        app2.setApplicationGroup("Group");
        app2.setType("Type");
        app2.setPublicFacing(true);
        app2.setDataClassification("Data");
        app2.setSupportStatus("Support");
        app2.setBusinessOwner("BusinessOwner");
        app2.setTechnicalOwner("TechnicalOwner");
        app2.calculateEntityCompleteness();

        assertEquals(app1.getDataCompletenessDerived(), 0);
        assertTrue(app2.getDataCompletenessDerived() > 0 && app2.getDataCompletenessDerived() < 100);


    }

    @Test
    public void testResetOfScopeValueFromTrueToFalseApp() throws IllegalAccessException {
        Application application = new Application();
        application.setName("App 1");
        application.setInScope(false);
        application.calculateEntityCompleteness();
        assertEquals(0, application.getDataCompletenessDerived());

        application.setInScope(true);
        application.calculateEntityCompleteness();
        assertEquals(10, application.getDataCompletenessDerived());
    }

}
