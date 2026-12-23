package com.version1.pat.customer.migration.wave.migrationrecord;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyListOf;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.migration.wave.MigrationWave;
import com.version1.pat.customer.migration.wave.MigrationWaveTest;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationService;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.component.ComponentService;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureService;
import com.version1.pat.util.ControllerUtil;
import com.version1.pat.validation.ValidationService;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
@SpringBootTest(classes = MigrationRecordController.class)
@EnableWebMvc
public class MigrationRecordControllerTest {

  @Autowired
  WebApplicationContext webApplicationContext;

  private MockMvc mvc;

  @MockBean
  private MigrationRecordService migrationRecordService;

  @MockBean
  private ValidationService validationService;
  @MockBean
  private InfrastructureService infrastructureService;
  @MockBean
  private ApplicationService applicationService;
  @MockBean
  private ComponentService componentService;

  private MigrationRecord mockMigrationRecord = null;
  private MigrationWave mockMigrationWave = null;
  private MigrationRecordDto mockMigrationRecordDto = null;
  private List<MigrationRecord> mockMigrationRecords = new ArrayList<>();
  private List<MigrationRecordDto> mockMigrationRecordDtoList = new ArrayList<>();
  private MigrationRecordDetail mockMigrationRecordDetail = null;
  private List<MigrationRecordDetail> mockMigrationRecordDetailList = new ArrayList<>();
  private Infrastructure mockInfra1 = new Infrastructure();
  private Application mockApp2 = new Application();
  private Component mockComp1 = new Component();

  @BeforeEach
  public void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    mockMigrationRecord = MigrationRecordTest.getMockMigrationRecord();
    mockMigrationWave = MigrationWaveTest.getMockMigrationWave();
    mockMigrationRecords.add(mockMigrationRecord);
    mockMigrationRecordDto = new MigrationRecordDto();
    mockMigrationRecordDto.setPortfolioEntityId(
        mockMigrationRecord.getPortfolioEntityId().toString());
    mockMigrationRecordDto.setPortfolioEntityType(
        mockMigrationRecord.getPortfolioEntityType().toString());
    mockMigrationRecordDtoList.add(mockMigrationRecordDto);
    mockMigrationRecordDetail = MigrationRecordDetailTest.getMockMigrationRecordDetail();
    mockMigrationRecordDetailList.add(mockMigrationRecordDetail);
    mockInfra1.setId(2L);
    mockInfra1.setInScope(true);
    mockInfra1.setInfrastructureType("Infra One");
    mockApp2.setId(2L);
    mockApp2.setName("App Two");
    mockComp1.setId(1L);
    mockComp1.setComponentName("Comp One");
  }

  @Test
  public void testGetMigrationRecordById() throws Exception {
    when(migrationRecordService.getMigrationRecordById(1L)).thenReturn((mockMigrationRecord));
    MvcResult mvcResult = mvc.perform(
            get("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords/{recordId}",
                "1", "1",
                "1", "1"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(APPLICATION_XML_UTF8))
        .andReturn();
    verify(migrationRecordService, times(1)).getMigrationRecordById(1L);
    NodeList migrationProject = ControllerUtil.xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

    for (int count = 0; count < migrationProject.getLength(); count++) {
      Node node = migrationProject.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockMigrationRecord.getId().toString(),
            element.getElementsByTagName("id").item(0).getTextContent());
        assertEquals(mockMigrationRecord.getPortfolioEntityId(),
            Integer.parseInt(
                element.getElementsByTagName("portfolioEntityId").item(0).getTextContent()));
      }
    }
  }

  @Test
  public void testGetMigrationRecords() throws Exception {
    when(migrationRecordService.getMigrationRecords(1l, 1l, 1L)).thenReturn(
        mockMigrationRecordDetailList);
    when(infrastructureService.getInfrastructureById(null,
        mockMigrationRecord.getPortfolioEntityId()))
        .thenReturn(mockInfra1);
    when(applicationService.getApplicationById(null,
        mockMigrationRecord.getPortfolioEntityId())).thenReturn(mockApp2);
    when(componentService.getComponentById(null,
        mockMigrationRecord.getPortfolioEntityId())).thenReturn(mockComp1);

    MvcResult mvcResult = mvc.perform(
            get("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords",
                "1", "1", "1"))
        .andExpect(status().isOk())
        .andExpect(content().contentType(APPLICATION_XML_UTF8))
        .andReturn();

    verify(migrationRecordService, times(1)).getMigrationRecords(1l, 1l, 1L);
    NodeList migrationProject = ControllerUtil.xmlParser(
        mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");
    for (int count = 0; count < migrationProject.getLength(); count++) {
      Node node = migrationProject.item(count);
      if (node.getNodeType() == Node.ELEMENT_NODE) {
        Element element = (Element) node;

        assertEquals(mockMigrationRecordDetailList.get(count).getPortfolioEntityType().toString(),
            element.getElementsByTagName("portfolioEntityType").item(0).getTextContent());
        assertEquals(mockMigrationRecordDetailList.get(count).getStatus(),
            element.getElementsByTagName("status").item(0).getTextContent());
      }
    }
  }

  @Test
  public void testCreateMigrationRecords() throws Exception {
    when(migrationRecordService.createMigrationRecords(any(), any(), any(), any())).thenReturn(
        mockMigrationRecords);

    mvc.perform(
            post("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords",
                "1", "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationRecordDtoList))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isCreated())
        .andExpect(content().json("[{\"id\":1}]"));

    verify(migrationRecordService, times(1)).createMigrationRecords(any(List.class),
        any(Long.class), any(Long.class), any(Long.class));

  }

  @Test
  public void testUpdateMigrationRecords() throws Exception {
    mockMigrationRecordDto.setStatus(MigrationStatus.MIGRATED.toString());
    mvc.perform(
            patch(
                "/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords",
                "1", "1",
                "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationRecords))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationRecordService, times(1)).updateMigrationRecords(anyListOf(MigrationRecordDto.class),
        eq(1L), eq(1L), eq(1L));
  }

  @Test
  public void testDeleteMigrationRecords() throws Exception {
    mvc.perform(
            delete(
                "/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords",
                "1", "1", "1")
                .contentType(APPLICATION_JSON_UTF8)
                .content(ControllerUtil.requestData(mockMigrationRecords))
                .accept(APPLICATION_JSON_UTF8))
        .andExpect(status().isNoContent());

    verify(migrationRecordService, times(1))
        .deleteMigrationRecords(anyListOf(MigrationRecord.class), eq(1L), eq(1L), eq(1L));

  }
}
