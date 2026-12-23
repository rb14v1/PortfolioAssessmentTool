package com.version1.pat.notifications;

import java.util.Optional;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.util.AuthUtilsTest;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.util.ControllerUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultHandlers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = NotificationsController.class)
@EnableWebMvc
public class NotificationsControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private DocumentService documentService;

    @MockBean
    private NotificationsService notificationsService;

    @Mock
    private Object listener;

    private Document doc;

    private ADFNotificationDto notificationDto;

    @BeforeEach
    public void setUp() {
        this.mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        this.doc = new Document();
        this.doc.setId(1l);
        this.doc.setCustomer(new Customer());
        this.doc.getCustomer().setId(1l);
        this.doc.setAuditInfo(new AuditInfo());
        this.doc.getAuditInfo().setCreatedBy(AuthUtilsTest.EMAIL);
        this.notificationDto = new ADFNotificationDto();
        this.notificationDto.setNotificationType(NotificationType.UPLOAD_UPDATE);
        this.notificationDto.setMessage("Uploaded");
    }

    @Test
    public void testGetNotifications() throws Exception {

        AuthUtilsTest.setupMock();
        doNothing().when(notificationsService).register(AuthUtilsTest.EMAIL, listener);

        mvc.perform(get("/api/notifications"))
                .andExpect(request().asyncStarted())
                .andDo(MockMvcResultHandlers.log())
                .andReturn();
    }

    @Test
    public void testPostADFNotificationSuccess() throws Exception {
        AuthUtilsTest.setupMock();
        when(documentService.findById(1l)).thenReturn(Optional.of(doc));
        doNothing().when(notificationsService).uploadNotification(1l, 1l, AuthUtilsTest.EMAIL, notificationDto);

        mvc.perform(post("/api/notifications/customer/1/document/1")
                        .contentType(APPLICATION_JSON_UTF8)
                        .content(ControllerUtil.requestData(notificationDto))
                        .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isCreated())
                .andExpect(content().string("Created"));

    }

    @Test
    public void testPostADFNotificationDocNotFound() throws Exception {
        AuthUtilsTest.setupMock();
        when(documentService.findById(1l)).thenReturn(Optional.empty());
        mvc.perform(post("/api/notifications/customer/1/document/1")
                        .contentType(APPLICATION_JSON_UTF8)
                        .content(ControllerUtil.requestData(notificationDto))
                        .accept(MediaType.TEXT_PLAIN))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Unable to find document with id 1"));

    }
}
