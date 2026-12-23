package com.version1.pat.customer.portfolio.application;

import static com.version1.pat.util.ControllerUtil.xmlParser;
import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyListOf;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.component.Component;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppComp;
import com.version1.pat.customer.portfolio.link_tables.appcomp.AppCompId;
import com.version1.pat.customer.portfolio.link_tables.appinfra.AppInfra;
import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.util.ControllerUtil;
import com.version1.pat.validation.ValidationService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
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
@SpringBootTest(classes = ApplicationController.class)
@EnableWebMvc
class ApplicationControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private ApplicationService applicationService;

    @MockBean
    private ValidationService validationService;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private FieldFormattingService fieldFormattingService;

    private Application mockApp2 = new Application();
    private List<Application> mockApps1 = new ArrayList<>();

    private List<ApplicationDto> mockAppsDtos = new ArrayList<>();
    private List<Application> mockApps2 = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        Infrastructure infrastructure = new Infrastructure();
        infrastructure.setId(1L);
        infrastructure.setName("Infra One");
        Set<Infrastructure> infrastructures = new HashSet<>();

        AppInfra applicationInfrastructure = new AppInfra();
        applicationInfrastructure.setInfrastructure(infrastructure);

        Component component = new Component();
        component.setId(1L);
        component.setComponentName("Comp Name");
        Set<Component> components = new HashSet<>();
        components.add(component);

        Application app1 = new Application();
        app1.setId(1L);
        app1.setName("App One");
        applicationInfrastructure.setApplication(app1);

        AppComp appComp = new AppComp();
        appComp.setComponent(component);
        appComp.setApplication(app1);
        appComp.setId(new AppCompId(app1.getId(), component.getId()));
        Set<AppComp> appCompSet = new HashSet<>(Arrays.asList(appComp));
        app1.setComponents(appCompSet);

        Set<AppInfra> applicationInfrastructureSet = new HashSet<>(Arrays.asList(applicationInfrastructure));
        app1.setInfrastructures(applicationInfrastructureSet);

        mockApp2.setId(2L);
        mockApp2.setName("App Two");
        mockApp2.setInScope(true);
        mockApp2.setComponents(appCompSet);

        mockApps1.add(app1);
        mockApps2.add(app1);
        mockApps2.add(mockApp2);

        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.setId(1L);
        applicationDto.setName("App One");
        mockAppsDtos.add(applicationDto);
    }

    @Test
    public void testGetApplicationsForCustomer() throws Exception {

        when(applicationService.getApplicationsForCustomer(1L)).thenReturn(mockAppsDtos);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).getApplicationsForCustomer(eq(1L));

        NodeList applications = xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < applications.getLength(); count++) {
            Node node = applications.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockApps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockApps1.get(count).getName(),
                        element.getElementsByTagName("name").item(0).getTextContent());
            }
        }

        assertEquals(1, applications.getLength());
    }

    @Test
    public void testGetApplicationsForInfrastructure() throws Exception {
        Long infrastructureId = 1L;
        Long customerId = 1L;

        when(applicationService.getApplicationsForInfrastructure(customerId, infrastructureId)).thenReturn(mockApps1);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/linked-to-infrastructure", "1")
                                .param("infrastructureId", infrastructureId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).getApplicationsForInfrastructure(eq(customerId), eq(infrastructureId));

        NodeList applications = xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < applications.getLength(); count++) {
            Node node = applications.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockApps1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockApps1.get(count).getName(),
                        element.getElementsByTagName("name").item(0).getTextContent());
            }
        }

        assertEquals(1, applications.getLength());
    }

    @Test
    public void testGetApplicationsForComponent() throws Exception {
        Long componentId = 1L;
        Long customerId = 1L;

        when(applicationService.getApplicationsForComponent(customerId, componentId)).thenReturn(mockApps2);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/linked-to-component","1")
                                .param("componentId", componentId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).getApplicationsForComponent(eq(customerId), eq(componentId));

        NodeList applications = xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < applications.getLength(); count++) {
            Node node = applications.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockApps2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockApps2.get(count).getName(),
                        element.getElementsByTagName("name").item(0).getTextContent());

            }
        }

        assertEquals(2, applications.getLength());
    }

    @Test
    public void testGetApplicationById() throws Exception {
        Long applicationId = 2L;
        Long customerId = 1L;

        when(applicationService.getApplicationById(customerId, applicationId)).thenReturn(mockApp2);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/{applicationId}","1", "2"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).getApplicationById(eq(customerId), eq(applicationId));

        NodeList applications = xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("Application");

        for (int count = 0; count < applications.getLength(); count++) {
            Node node = applications.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockApp2.getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockApp2.getName(),
                        element.getElementsByTagName("name").item(0).getTextContent());

            }
        }

        assertEquals(1, applications.getLength());
    }

    @Test
    public void testGetUnlinkedApplicationsForInfrastructure() throws Exception {
        Long infrastructureId = 25L;
        Long customerId = 10L;

        List<Application> mockApps3 = new ArrayList<>();
        mockApps3.add(mockApp2);

        when(applicationService.getUnlinkedApplicationsForInfrastructure(customerId, infrastructureId))
                .thenReturn(mockApps3);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/unlinked-to-infrastructure", "10")
                                .param("infrastructureId", infrastructureId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).
                getUnlinkedApplicationsForInfrastructure(eq(customerId), eq(infrastructureId));

        assertEquals(HttpStatus.OK.value() , mvcResult.getResponse().getStatus());
    }

    @Test
    public void testGetUnlinkedApplicationsForComponent() throws Exception {
        Long componentId = 25L;
        Long customerId = 10L;

        List<Application> mockApps3 = new ArrayList<>();
        mockApps3.add(mockApp2);

        when(applicationService.getUnlinkedApplicationsForComponent(customerId, componentId)).thenReturn(mockApps3);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/unlinked-to-component", "10")
                                .param("componentId", componentId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).
                getUnlinkedApplicationsForComponent(eq(customerId), eq(componentId));

        assertEquals(HttpStatus.OK.value() , mvcResult.getResponse().getStatus());
    }

    @Test
    public void testGetUnlinkedApplicationsForDependency() throws Exception {
        Long dependencyId = 25L;
        Long customerId = 10L;

        List<Application> mockApps3 = new ArrayList<>();
        mockApps3.add(mockApp2);

        when(applicationService.getUnlinkedApplicationsForDependency(customerId, dependencyId))
                .thenReturn(mockApps3);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/applications/unlinked-to-dependency", "10")
                                .param("dependencyId", dependencyId.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(applicationService, times(1)).
                getUnlinkedApplicationsForDependency(eq(customerId), eq(dependencyId));

        assertEquals(HttpStatus.OK.value() , mvcResult.getResponse().getStatus());
    }

    @Test
    public void testSaveApplications() throws Exception {
        List<ApplicationDto> applicationDtoList = new ArrayList<>();
        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.setName("Test AppDto");
        applicationDto.setId(1L);
        applicationDtoList.add(applicationDto);

        Document doc = new Document();
        doc.setId(1L);
        doc.setDocumentType(DocumentType.AZURE_MIGRATE.getType());
        applicationDto.setDocument(doc);

        when(documentService.findById(any())).thenReturn(Optional.of(doc));

        mvc.perform(
                        post("/api/customers/{customerId}/applications", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(applicationDtoList))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .saveList(any(List.class));
    }

    @Test
    public void testSaveApplication() throws Exception {
        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.setName("Test AppDto");
        applicationDto.setId(1L);
        applicationDto.setCustomerId(1L);

        mvc.perform(
                        patch("/api/customers/{customerId}/applications/{entityId}",
                                "1", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(applicationDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .saveSingle(any(ApplicationDto.class));
    }

    @Test
    public void testDeleteApplication() throws Exception {
        mvc.perform(
                        delete("/api/customers/{customerId}/applications/{applicationId}",
                                "1", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isOk());

        verify(applicationService, times(1))
                .deleteApplication(eq(1L),eq(1L));

    }

    @Test
    void testLinkApplicationsToDependenciesWithNullIds() throws Exception {
        List<ApplicationsToDependenciesLinkingDto> applicationsToDependenciesLinkingDtoList = new ArrayList<>();
        ApplicationsToDependenciesLinkingDto applicationsToDependenciesLinkingDto = new ApplicationsToDependenciesLinkingDto();
        applicationsToDependenciesLinkingDto.setApplicationId(null);
        applicationsToDependenciesLinkingDto.setDependencyId(null);
        applicationsToDependenciesLinkingDtoList.add(applicationsToDependenciesLinkingDto);

        mvc.perform(
                        patch("/api/customers/{customerId}/applications/dependencies","1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(applicationsToDependenciesLinkingDtoList))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .linkApplicationsToDependencies(eq(1L),anyListOf(ApplicationsToDependenciesLinkingDto.class));
    }

    @Test
    public void testGetUnlinkedApplicationsForMigration() throws Exception {
        when(applicationService.getUnlinkedApplicationsForMigration(1L))
            .thenReturn(mockApps2);

        MvcResult mvcResult = mvc.perform(
                get("/api/customers/{customerId}/applications/unlinked-to-migration", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(applicationService, times(1))
            .getUnlinkedApplicationsForMigration(eq(1L));

        NodeList app = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
            .getElementsByTagName("item");

        for (int count = 0; count < app.getLength(); count++) {
            Node node = app.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockApps2.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockApps2.get(count).getName(),
                    element.getElementsByTagName("name").item(0).getTextContent());
            }
        }

        assertEquals(2, app.getLength());
    }

}