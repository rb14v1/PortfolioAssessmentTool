package com.version1.pat.customer.portfolio.infrastructure;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.util.ControllerUtil;
import com.version1.pat.validation.ValidationService;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
@SpringBootTest(classes = InfrastructureController.class)
@EnableWebMvc
class InfrastructureControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private InfrastructureService infrastructureService;

    @MockBean
    private ValidationService validationService;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private FieldFormattingService fieldFormattingService;

    private Infrastructure mockInfra1 = new Infrastructure();
    private Infrastructure mockInfra2 = new Infrastructure();
    private List<Infrastructure> mockInfrastructures1 = new ArrayList<>();
    private List<Infrastructure> mockInfrastructures2 = new ArrayList<>();


    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockInfra1.setId(1L);
        mockInfra1.setInScope(true);
        mockInfra1.setInfrastructureType("Infra One");

        mockInfra2.setId(2L);
        mockInfra2.setInfrastructureType("Infra Two");

        mockInfrastructures1.add(mockInfra1);
        mockInfrastructures2.add(mockInfra1);
        mockInfrastructures2.add(mockInfra2);
    }

    @Test
    public void testGetInfrastructuresForCustomer() throws Exception {
        when(infrastructureService.getInfrastructuresForCustomer(1L)).thenReturn(mockInfrastructures1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/infrastructures", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1)).getInfrastructuresForCustomer(eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures1.get(count).getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(1, infra.getLength());
    }

    @Test
    public void testGetInfrastructuresForApplication() throws Exception {
        when(infrastructureService.getInfrastructuresForApplication(1L, 1L))
                .thenReturn(mockInfrastructures1);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/infrastructures/linked-to-application", "1")
                        .param("applicationId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1))
                .getInfrastructuresForApplication(eq(1L), eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures1.get(count).getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(1, infra.getLength());
    }

    @Test
    public void testGetInfrastructuresForComponent() throws Exception {
        when(infrastructureService.getInfrastructuresForComponent(1L, 1L))
                .thenReturn(mockInfrastructures1);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/infrastructures/linked-to-component", "1")
                                .param("componentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1))
                .getInfrastructuresForComponent(eq(1L), eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures1.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures1.get(count).getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(1, infra.getLength());
    }

    @Test
    public void testGetInfrastructureById() throws Exception {
        when(infrastructureService.getInfrastructureById(1L, 1L))
                .thenReturn(mockInfra1);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/infrastructures/{infrastructureId}", "1", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1))
                .getInfrastructureById(eq(1L), eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("Infrastructure");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfra1.getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfra1.getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(1, infra.getLength());
    }

    @Test
    public void testGetUnlinkedInfrastructuresForApplication() throws Exception {
        when(infrastructureService.getUnlinkedInfrastructuresForApplication(1L, 1L))
                .thenReturn(mockInfrastructures2);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/infrastructures/unlinked-to-application", "1")
                                .param("applicationId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1))
                .getUnlinkedInfrastructuresForApplication(eq(1L), eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures2.get(count).getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(2, infra.getLength());
    }

    @Test
    public void testGetUnlinkedInfrastructuresForComponent() throws Exception {
        when(infrastructureService.getUnlinkedInfrastructuresForComponent(1L, 1L))
                .thenReturn(mockInfrastructures2);

        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/infrastructures/unlinked-to-component", "1")
                                .param("componentId", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(infrastructureService, times(1))
                .getUnlinkedInfrastructuresForComponent(eq(1L), eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
                .getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures2.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures2.get(count).getInfrastructureType(),
                        element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(2, infra.getLength());
    }

    @Test
    public void testSaveInfrastructures() throws Exception {
        List<InfrastructureDto> infrastructureDtoList = new ArrayList<>();
        InfrastructureDto infrastructureDto =  new InfrastructureDto();
        infrastructureDto.setId(1L);
        infrastructureDto.setInfrastructureType("Test");
        infrastructureDtoList.add(infrastructureDto);

        Document doc = new Document();
        doc.setId(1L);
        doc.setDocumentType(DocumentType.AZURE_MIGRATE.getType());
        infrastructureDto.setDocument(doc);

        when(documentService.findById(any())).thenReturn(Optional.of(doc));

        mvc.perform(
                        post("/api/customers/{customerId}/infrastructures/","1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(infrastructureDtoList))
                                .accept(APPLICATION_JSON_UTF8))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(infrastructureService, times(1))
                .saveList(any(List.class));
    }

    @Test
    public void testSaveInfrastructure() throws Exception {
        InfrastructureDto infrastructureDto =  new InfrastructureDto();
        infrastructureDto.setId(1L);
        infrastructureDto.setInfrastructureType("Test");
        infrastructureDto.setCustomerId(1L);

        mvc.perform(
                        patch("/api/customers/{customerId}/infrastructures/{entityId}","1", "1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(infrastructureDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(infrastructureService, times(1))
                .saveSingle(any(InfrastructureDto.class));
    }

    @Test
    public void testDeleteInfrastructure() throws Exception {
        mvc.perform(
                        delete("/api/customers/{customerId}/infrastructures/{infrastructureId}",
                                "1", "1" )
                                .contentType(APPLICATION_JSON_UTF8)
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isOk());

        verify(infrastructureService, times(1))
                .deleteInfrastructure(eq(1L),eq(1L));

    }

    @Test
    public void testGetUnlinkedInfrastructuresForMigration() throws Exception {
        when(infrastructureService.getUnlinkedInfrastructuresForMigration(1L))
            .thenReturn(mockInfrastructures2);

        MvcResult mvcResult = mvc.perform(
                get("/api/customers/{customerId}/infrastructures/unlinked-to-migration", "1"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(APPLICATION_XML_UTF8))
            .andReturn();

        verify(infrastructureService, times(1))
            .getUnlinkedInfrastructuresForMigration(eq(1L));

        NodeList infra = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString())
            .getElementsByTagName("item");

        for (int count = 0; count < infra.getLength(); count++) {
            Node node = infra.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockInfrastructures2.get(count).getId().toString(),
                    element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockInfrastructures2.get(count).getInfrastructureType(),
                    element.getElementsByTagName("infrastructureType").item(0).getTextContent());
            }
        }

        assertEquals(2, infra.getLength());
    }
}