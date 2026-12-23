package com.version1.pat.customer.documents;

import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.util.ControllerUtil.xmlParser;
import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static com.version1.pat.util.TestConstants.APPLICATION_XML_UTF8;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.changelog.ChangeLog;
import com.version1.pat.customer.changelog.ChangeLogId;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.portfolio.EntityType;
import com.version1.pat.notifications.NotificationsService;
import com.version1.pat.util.ControllerUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.core.io.ClassPathResource;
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
@SpringBootTest(classes = DocumentController.class)
@EnableWebMvc
class DocumentControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private NotificationsService notificationsService;

    @MockBean
    private ChangeLogService changeLogService;

    private List<ChangeLog> mockChangeLogs = new ArrayList<>();

    private Customer customer = new Customer();

    private ChangeLog changeLog = new ChangeLog();

    private ChangeLogId changeLogId = new ChangeLogId();

    private Document mockDoc = new Document();
    private List<Document> mockDocuments = new ArrayList<>();

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        mockDoc.setId(1L);
        mockDoc.setDocumentName("Doc One");
        mockDoc.setAuditInfo(new AuditInfo());
        mockDocuments.add(mockDoc);

        customer.setId(1l);

        changeLogId.setEntityId(1L);
        changeLogId.setEntityType(EntityType.APPLICATION);

        changeLog.setId(changeLogId);
        changeLog.setEntityReference("APP1");
        changeLog.setDocumentId(mockDoc.getId());
        changeLog.setCustomerId(customer.getId());

        mockChangeLogs.add(changeLog);
    }

    @Test
    public void testGetDocumentsForCustomer() throws Exception {
        when(documentService.getDocumentsForCustomer(1L)).thenReturn(mockDocuments);

        MvcResult mvcResult = mvc.perform(get("/api/customers/{customerId}/documents", "1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(documentService, times(1)).getDocumentsForCustomer(1L);

        NodeList docs = ControllerUtil.xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        for (int count = 0; count < docs.getLength(); count++) {
            Node node = docs.item(count);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;

                assertEquals(mockDocuments.get(count).getId().toString(),
                        element.getElementsByTagName("id").item(0).getTextContent());
                assertEquals(mockDocuments.get(count).getDocumentName(),
                        element.getElementsByTagName("documentName").item(0).getTextContent());
            }
        }

        assertEquals(1, docs.getLength());
    }

    @Test
    public void testUploadDocument() throws Exception {
        MockMultipartFile mockMultipartFile = new MockMultipartFile("file", "PortfolioToExcelRecordsExample.xlsx",
                "application/vnd.ms-excel", new ClassPathResource("PortfolioToExcelRecordsExample.xlsx").getInputStream());

        mvc.perform(
            multipart("/api/customers/{customerId}/documents","1")
                    .file(mockMultipartFile)
                    .param("fileType", "aws-migration-evaluator").param("subFileType", "applications").param("dataCollectionDate", "01/01/1999")
                    .param("serverUtilizationStartDate", "01/10/1999")
                    .param("serverUtilizationEndDate", "01/10/2000")
                    .param("serverDependencyDataCollectionStart", "01/10/2000")
                    .param("serverDependencyDataCollectionEnd", "31/10/2000"))
                    .andExpect(status().isCreated())
                    .andExpect(content().string("Document upload is successful"));

        verify(documentService, times(1))
                    .uploadDocument(any(MultipartFile.class), eq(1L), eq("aws-migration-evaluator"),eq("applications"),eq("01/01/1999"),eq("01/10/1999"),eq("01/10/2000"),eq("01/10/2000"),eq("31/10/2000"));
    }

    @Test
    public void testUploadUnstructuredDocument() throws Exception {
        MockMultipartFile mockMultipartFile = new MockMultipartFile("file", "PortfolioToExcelRecordsExample.xlsx",
                "application/vnd.ms-excel", new ClassPathResource("PortfolioToExcelRecordsExample.xlsx").getInputStream());

        mvc.perform(
                        multipart("/api/customers/{customerId}/documents","1")
                                .file(mockMultipartFile)
                                .param("fileType", "unstructured"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Document upload is successful"));

        verify(documentService, times(1))
                .uploadDocument(any(MultipartFile.class), eq(1L), eq("unstructured"), eq(null), eq(null), eq(null), eq(null), eq(null), eq(null));
    }

    @Test
    public void testGetDocumentChangeLog() throws Exception {
        when(changeLogService.getDocumentChangeLog(1L,1L)).thenReturn(mockChangeLogs);
        MvcResult mvcResult = mvc.perform(
                        get("/api/customers/{customerId}/documents/{documentId}/changelogs", "1","1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_XML_UTF8))
                .andReturn();

        verify(changeLogService, times(1)).getDocumentChangeLog(1L,1L);

        NodeList changelogs = xmlParser(mvcResult.getResponse().getContentAsString()).getElementsByTagName("item");

        assertEquals(1, changelogs.getLength());
    }

    @Test
    public void testUpdateDocument() throws Exception {
        DocumentDto dto = new DocumentDto();
        dto.setBespokeMappingOutput("[{\"object_name\":\"application\",\"max_value\":0.1937191547704874,\"user_input\":\"Function\",\"alias\":\"ApplicationType\"}]");

        mvc.perform(
                        patch("/api/customers/{customerId}/documents/{documentId}", "1", "1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(dto))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(documentService, times(1))
                .updateDocument(eq(1L), eq(1L), any(DocumentDto.class));
    }

}