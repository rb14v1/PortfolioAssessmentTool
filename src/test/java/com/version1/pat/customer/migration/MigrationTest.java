package com.version1.pat.customer.migration;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectTest;

public class MigrationTest {

  private static Customer mockCustomer;
  public static Migration getMockMigration(){
    Project project = ProjectTest.getMockProject();
    mockCustomer = CustomerTest.getMockCustomer();
    mockCustomer.setId(1l);
    project.setCustomer(mockCustomer);
    Migration migration = new Migration(project);
    migration.setId(1l);
    project.setMigration(migration);
    return migration;
  }
}
