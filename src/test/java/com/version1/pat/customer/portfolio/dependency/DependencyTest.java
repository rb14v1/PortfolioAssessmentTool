package com.version1.pat.customer.portfolio.dependency;

import com.version1.pat.customer.portfolio.application.Application;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class DependencyTest {

    @Test
    public void removeDependencyTest() {
        Application application1 = new Application();
        application1.setId(1l);
        application1.setName("App 1");

        Dependency dependency = new Dependency();
        dependency.setId(1l);
        dependency.setComments("dependency 1");
        dependency.setApplication(application1);
        application1.setDependencies(new HashSet<>(Arrays.asList(dependency)));

        dependency.removeDependency();

        assertNull(dependency.getApplication());
    }

    @Test
    public void testResetOfScopeValueFromTrueToFalse() throws IllegalAccessException {
        Dependency dependency = new Dependency();
        dependency.setDependentOn("Dep 1");
        dependency.setInScope(false);
        dependency.calculateEntityCompleteness();
        assertEquals(0, dependency.getDataCompletenessDerived());

        dependency.setInScope(true);
        dependency.calculateEntityCompleteness();
        assertEquals(16, dependency.getDataCompletenessDerived());
    }
}
