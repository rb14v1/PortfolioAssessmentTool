package com.version1.pat.customer.portfolio.application;

import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static org.mockito.ArgumentMatchers.anyListOf;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.util.ControllerUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = ApplicationsToComponentsController.class)
@EnableWebMvc
class ApplicationsToComponentsControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private ApplicationService applicationService;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void testLinkApplicationsToInfrastructures() throws Exception {
        List<ApplicationsToComponentsLinkingDto> applicationsToComponentsLinkingDtoList = new ArrayList<>();
        ApplicationsToComponentsLinkingDto applicationsToComponentsLinkingDto = new ApplicationsToComponentsLinkingDto();
        applicationsToComponentsLinkingDto.setApplicationId(1L);
        applicationsToComponentsLinkingDto.setComponentId(1L);
        applicationsToComponentsLinkingDtoList.add(applicationsToComponentsLinkingDto);

        mvc.perform(
            patch("/api/customers/{customerId}/applicationsToComponents","1")
                    .contentType(APPLICATION_JSON_UTF8)
                    .content(ControllerUtil.requestData(applicationsToComponentsLinkingDtoList))
                    .accept(APPLICATION_JSON_UTF8))
                    .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .linkApplicationsToComponents(eq(1L),anyListOf(ApplicationsToComponentsLinkingDto.class));
    }

    @Test
    void testLinkApplicationsToInfrastructuresWithNullIds() throws Exception {
        List<ApplicationsToComponentsLinkingDto> applicationsToComponentsLinkingDtoList = new ArrayList<>();
        ApplicationsToComponentsLinkingDto applicationsToComponentsLinkingDto = new ApplicationsToComponentsLinkingDto();
        applicationsToComponentsLinkingDto.setApplicationId(null);
        applicationsToComponentsLinkingDto.setComponentId(null);
        applicationsToComponentsLinkingDtoList.add(applicationsToComponentsLinkingDto);

        mvc.perform(
                        patch("/api/customers/{customerId}/applicationsToComponents","1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(applicationsToComponentsLinkingDtoList))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .linkApplicationsToComponents(eq(1L),anyListOf(ApplicationsToComponentsLinkingDto.class));
    }
}