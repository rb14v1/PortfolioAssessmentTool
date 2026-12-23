package com.version1.pat.customer.migration;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.Customer;
import com.version1.pat.customer.CustomerTest;
import com.version1.pat.customer.Project;
import com.version1.pat.customer.ProjectTest;
import com.version1.pat.customer.ProjectType;
import com.version1.pat.util.ControllerUtil;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = MigrationController.class)
@EnableWebMvc
public class MigrationControllerTest {

  @Autowired
  WebApplicationContext webApplicationContext;

  private MockMvc mvc;

  @MockBean
  private MigrationService migrationService;
  private Migration mockMigration = null;
  private Project mockProject = null;
  private Migration mockMigration1 = null;
  private Project mockProject1 = new Project();
  private List<Migration> mockMigrations = new ArrayList<>();
  private Customer mockCustomer;

  @BeforeEach
  public void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    mockCustomer = CustomerTest.getMockCustomer();
    mockMigration = MigrationTest.getMockMigration();
    mockProject = ProjectTest.getMockProject();
    mockProject.setCustomer(mockCustomer);
    mockProject1.setId(2L);
    mockProject1.setType(ProjectType.MIGRATION);
    mockProject1.setAtlasProjectCode(58239641);
    mockProject1.setAtlasProjectName("Google Cloud Migration");
    mockProject1.setCustomer(mockCustomer);
    mockMigration1 = new Migration(mockProject1);
    mockMigration1.setId(2L);
    mockMigrations.add(mockMigration);
    mockMigrations.add(mockMigration1);
  }

  @Test
  public void testGetMigrationById() throws Exception {
    when(migrationService.getMigrationById(1L, 1L)).thenReturn((mockMigration));
    MvcResult mvcResult = mvc.perform(
            get("/api/customers/{customerId}/migrations/{migrationId}", "1", "1"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(APPLICATION_XML_UTF8))
        .andReturn();
    verify(migrationService, times(1)).getMigrationById(1L, 1L);
    NodeList migrationProject = ControllerUtil.xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

    for (int count = 0; count < migrationProject.getLength(); count++) {
      Node node = migrationProject.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockProject.getId().toString(),
            element.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(mockProject.getAtlasProjectCode(),
            Integer.parseInt(
                element.getElementsByTagName("atlasProjectCode").item(0).getTextContent()));
      }
    }
  }

  @Test
  public void testGetMigrations() throws Exception {
    when(migrationService.getMigrations(1L)).thenReturn(mockMigrations);

    MvcResult mvcResult = mvc.perform(
            get("/api/customers/{customerId}/migrations", "1"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(APPLICATION_XML_UTF8))
        .andReturn();

    verify(migrationService, times(1)).getMigrations(1L);
    NodeList migrationProject = ControllerUtil.xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");
    for (int count = 0; count < migrationProject.getLength(); count++) {
      Node node = migrationProject.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockMigrations.get(count).getId().toString(),
            element.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(mockMigrations.get(count).getProject().getAtlasProjectName(),
            element.getElementsByTagName("atlasProjectName").item(0).getTextContent());
        assertEquals(mockMigrations.get(count).getProject().getAtlasProjectCode(),
            Integer.parseInt(
                element.getElementsByTagName("atlasProjectCode").item(0).getTextContent()));
      }
    }
  }

  @Test
  public void testCreateMigration() throws Exception {
    MigrationDto mockMigrationDto = new MigrationDto();
    mockMigrationDto.setAtlasProjectCode(mockProject.getAtlasProjectCode().toString());
    mockMigrationDto.setAtlasProjectName(mockProject.getAtlasProjectName());

    when(migrationService.createMigration(any(), any())).thenReturn(mockMigration);

    mvc.perform(
            post("/api/customers/{customerId}/migrations", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationDto))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isCreated())
        .andExpect(content().json("{\"id\":1}}"));

    verify(migrationService, times(1)).createMigration(any(MigrationDto.class), any(Long.class));

  }

  @Test
  public void testUpdateMigration() throws Exception {
    MigrationDto mockMigrationDto = new MigrationDto();
    mockMigrationDto.setAtlasProjectName("AWS Cloud Migration");

    mvc.perform(
            patch("/api/customers/{customerId}/migrations/{migrationId}", "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationDto))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationService, times(1)).updateMigration(any(MigrationDto.class), eq(1L), eq(1L));
  }

  @Test
  public void testDeleteMigration() throws Exception {
    mvc.perform(
            delete("/api/customers/{customerId}/migrations/{migrationId}",
                "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationService, times(1))
        .deleteMigration(eq(1L), eq(1L));

  }

  @Test
  public void testUploadCustomerMigrationDocument() throws Exception {
    MockMultipartFile mockMultipartFile = new MockMultipartFile("file", "TestDocument.txt",
            "text/plain", "<Document></Document>".getBytes());

    mvc.perform(
                    multipart("/api/customers/{customerId}/migrations/{migrationId}/upload","1","1")
                            .file(mockMultipartFile)
                            .param("fileType", "xml"))
            .andExpect(status().isCreated())
            .andExpect(content().string("Migration offline template document upload is successful"));

    verify(migrationService, times(1))
            .uploadCustomerMigrationDocument(any(MultipartFile.class), eq(1L), eq(1L));
  }

}
