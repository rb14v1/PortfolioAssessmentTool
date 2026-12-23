package com.version1.pat.customer.migration.wave;

import static com.version1.pat.util.ControllerUtil.xmlParser;
import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyLong;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.MigrationService;
import com.version1.pat.customer.migration.MigrationTest;
import com.version1.pat.util.ControllerUtil;
import java.util.Arrays;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = MigrationWaveController.class)
@EnableWebMvc
public class MigrationWaveControllerTest {

  @Autowired
  WebApplicationContext webApplicationContext;

  private MockMvc mvc;

  private MigrationWave mockMigrationWave = null;

  private Migration mockMigration = null;

  @MockBean
  private MigrationWaveService migrationWaveService;

  @MockBean
  private MigrationService migrationService;


  @BeforeEach
  public void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    mockMigrationWave = MigrationWaveTest.getMockMigrationWave();
    mockMigration = MigrationTest.getMockMigration();
    mockMigration.setWaves(Arrays.asList(mockMigrationWave));
  }

  @Test
  public void testCreateMigration() throws Exception {
    MigrationWaveDto migrationWaveDto = new MigrationWaveDto();

    Mockito.when(migrationWaveService.createWave(migrationWaveDto, 1l, 1L))
        .thenReturn(mockMigrationWave);

    mvc.perform(
            post("/api/customers/1/migrations/1/waves")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(migrationWaveDto))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isCreated());

    verify(migrationWaveService, times(1)).createWave(any(MigrationWaveDto.class), anyLong(),
        anyLong());
  }

  @Test
  public void testGetMigrationWaveById() throws Exception {

    when(migrationService.getMigrationById(1l, 1L)).thenReturn(mockMigration);

    MvcResult mvcResult = mvc.perform(
            get("/api/customers/1/migrations/1/waves/1"))
        .andExpect(status().isOk())
        .andReturn();

    verify(migrationService).getMigrationById(1L, 1L);
    NodeList migrationWave = xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("MigrationWave");

    for (int count = 0; count < migrationWave.getLength(); count++) {
      Node node = migrationWave.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockMigrationWave.getId().toString(),
            element.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(mockMigrationWave.getName(),
            element.getElementsByTagName("name").item(0).getTextContent());
      }
    }
  }

  @Test
  public void testGetMigrationWaveById_InvalidId() throws Exception {

    when(migrationService.getMigrationById(1l, 1L)).thenReturn(mockMigration);

    MvcResult mvcResult = mvc.perform(
            get("/api/customers/1/migrations/1/waves/2"))
        .andExpect(status().isNotFound())
        .andReturn();

    verify(migrationService).getMigrationById(1L, 1L);
  }

  @Test
  public void testGetMigrationWaves() throws Exception {
    when(migrationService.getMigrationById(1l, 1L)).thenReturn(mockMigration);
    when(migrationWaveService.getMigrationWaves(mockMigration.getId(), 1L)).thenReturn(
        mockMigration.getWaves());

    MvcResult mvcResult = mvc.perform(
            get("/api/customers/1/migrations/{migrationId}/waves", "1"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(APPLICATION_XML_UTF8))
        .andReturn();

    verify(migrationWaveService, times(1)).getMigrationWaves(1l, 1L);
    NodeList migrationWaves = ControllerUtil.xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");
    for (int count = 0; count < migrationWaves.getLength(); count++) {
      Node node = migrationWaves.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockMigration.getWaves().get(count).getId().toString(),
            element.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(mockMigration.getWaves().get(count).getName(),
            element.getElementsByTagName("name").item(0).getTextContent());
      }
    }
  }

  @Test
  public void testUpdateMigrationWave() throws Exception {
    MigrationWaveDto mockMigrationWaveDto = new MigrationWaveDto();
    mockMigrationWaveDto.setName("New Wave");

    mvc.perform(
            patch("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}", "1", "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationWaveDto))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationWaveService, times(1)).updateMigrationWave(any(MigrationWaveDto.class), eq(1L),
        eq(1L), eq(1L));
  }

  @Test
  public void testDeleteMigrationWave() throws Exception {
    mvc.perform(
            delete("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}",
                "1", "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationWaveService, times(1))
        .deleteMigrationWave(eq(1L), eq(1L), eq(1L));

  }
}
