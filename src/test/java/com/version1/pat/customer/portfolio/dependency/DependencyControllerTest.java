package com.version1.pat.customer.portfolio.dependency;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.util.ControllerUtil;
import com.version1.pat.validation.ValidationService;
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
@SpringBootTest(classes = DependencyController.class)
@EnableWebMvc
class DependencyControllerTest{

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private DependencyService dependencyService;

    @MockBean
    private ValidationService validationService;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private FieldFormattingService fieldFormattingService;

    private Dependency mockDependency1 = new Dependency();
    private Dependency mockDependency2 = new Dependency();
    private List<Dependency> mockDependencies1 = new ArrayList<>();
    private List<Dependency> mockDependencies2 = new ArrayList<>();


    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockDependency1.setId(1L);
        mockDependency1.setDependencyType("Dependency One");

        mockDependency2.setId(2L);
        mockDependency2.setDependencyType("Dependency One");

        mockDependencies1.add(mockDependency1);
        mockDependencies2.add(mockDependency1);
        mockDependencies2.add(mockDependency2);
    }

    @Test
    public void testGetDependenciesForCustomer() throws Exception {
        when(dependencyService.getDependenciesForCustomer(1L)).thenReturn(mockDependencies1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/dependencies", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(dependencyService, times(1)).getDependenciesForCustomer(eq(1L));

        NodeList dependencies = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < dependencies.getLength(); count++) {
            Node node = dependencies.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDependencies1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDependencies1.get(count).getDependencyType(),
                        element.getElementsByTagName("dependencyType").item(0).getTextContent());
            }
        }

        assertEquals(1, dependencies.getLength());
    }

    @Test
    public void testGetDependenciesForApplication() throws Exception {
        when(dependencyService.getDependenciesForApplication(1L, 1L)).thenReturn(mockDependencies2);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/dependencies/linked-to-application", "1")
                        .param("applicationId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(dependencyService, times(1)).getDependenciesForApplication(eq(1L), eq(1L));

        NodeList dependencies = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < dependencies.getLength(); count++) {
            Node node = dependencies.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDependencies2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDependencies2.get(count).getDependencyType(),
                        element.getElementsByTagName("dependencyType").item(0).getTextContent());
            }
        }

        assertEquals(2, dependencies.getLength());
    }

    @Test
    public void testGetDependencyById() throws Exception {
        when(dependencyService.getDependencyById(1L, 1L)).thenReturn(mockDependency1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/dependencies/{dependencyId}",
                        "1","1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(dependencyService, times(1)).getDependencyById(eq(1L), eq(1L));

        NodeList dependencies = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("Dependency");

        for (int count = 0; count < dependencies.getLength(); count++) {
            Node node = dependencies.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDependency1.getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDependency1.getDependencyType(),
                        element.getElementsByTagName("dependencyType").item(0).getTextContent());
            }
        }

        assertEquals(1, dependencies.getLength());
    }

    @Test
    public void testGetUnlinkedDependenciesForApplication() throws Exception {
        when(dependencyService.getUnlinkedDependenciesForApplication(1L, 1L)).thenReturn(mockDependencies2);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/dependencies/unlinked-to-application", "1")
                        .param("applicationId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(dependencyService, times(1)).getUnlinkedDependenciesForApplication(eq(1L), eq(1L));

        NodeList dependencies = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < dependencies.getLength(); count++) {
            Node node = dependencies.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDependencies2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDependencies2.get(count).getDependencyType(),
                        element.getElementsByTagName("dependencyType").item(0).getTextContent());
            }
        }

        assertEquals(2, dependencies.getLength());
    }

    @Test
    public void testSaveDependencies() throws Exception {
        List<DependencyDto> dependencyDtoList = new ArrayList<>();
        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setId(1L);
        dependencyDto.setDependentOn("Tech");

        dependencyDtoList.add(dependencyDto);

        Document doc = new Document();
        doc.setId(1L);
        doc.setDocumentType(DocumentType.AZURE_MIGRATE.getType());
        dependencyDto.setDocument(doc);

        when(documentService.findById(any())).thenReturn(Optional.of(doc));

        mvc.perform(post("/api/customers/{customerId}/dependencies/","1")
                        .contentType(APPLICATION_JSON_UTF8)
                        .content(ControllerUtil.requestData(dependencyDtoList))
                        .accept(APPLICATION_JSON_UTF8))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(dependencyService, times(1))
                .saveList(any(List.class));
    }

    @Test
    public void testSaveDependency() throws Exception {
        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setId(1L);
        dependencyDto.setCustomerId(1L);
        dependencyDto.setDependentOn("Tech");

        mvc.perform(
                        patch("/api/customers/{customerId}/dependencies/{entityId}","1", "1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(dependencyDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(dependencyService, times(1))
                .saveSingle(any(DependencyDto.class));
    }

    @Test
    public void testDeleteDependency() throws Exception {
        mvc.perform(
                        delete("/api/customers/{customerId}/dependencies/{dependencyId}",
                                "1", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isOk());

        verify(dependencyService, times(1))
                .deleteDependency(eq(1L),eq(1L));

    }
}