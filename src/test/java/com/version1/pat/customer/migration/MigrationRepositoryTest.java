package com.version1.pat.customer.migration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@DataJpaTest
@ActiveProfiles("application-test")
@TestPropertySource(locations = "classpath:application-test.properties")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
public class MigrationRepositoryTest {

  @Autowired
  private TestEntityManager entityManager;

  @Autowired
  private MigrationRepository migrationRepository;

  private Migration mockMigration = null;
  private Customer mockCustomer = null;
  private Project mockProject = null;

  @Test
  public void context() {
    assertNotNull(entityManager);
    assertNotNull(migrationRepository);
  }

  @BeforeEach
  public void setUp() {
    mockCustomer = CustomerTest.getMockCustomer();
    mockProject = ProjectTest.getMockProject();
    mockProject.setCustomer(mockCustomer);
    mockMigration = MigrationTest.getMockMigration();
  }

  @Test
  void testGetCount() {
    entityManager.merge(mockCustomer);
    entityManager.merge(mockProject);
    entityManager.merge(mockMigration);

    entityManager.flush();

    Long actual = migrationRepository.count();

    assertEquals(1, actual);
  }
}
