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
@SpringBootTest(classes = ApplicationsToInfrastructuresController.class)
@EnableWebMvc
class ApplicationsToInfrastructuresControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private ApplicationService applicationService;

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testLinkApplicationsToInfrastructures() throws Exception {
        List<ApplicationToInfrastructureLinkingDto> applicationToInfrastructureLinkingDtoList = new ArrayList<>();
        ApplicationToInfrastructureLinkingDto applicationToInfrastructureLinkingDto = new ApplicationToInfrastructureLinkingDto();
        applicationToInfrastructureLinkingDto.setApplicationId(1L);
        applicationToInfrastructureLinkingDto.setInfrastructureId(1L);
        applicationToInfrastructureLinkingDtoList.add(applicationToInfrastructureLinkingDto);

        mvc.perform(
            patch("/api/customers/{customerId}/applicationsToInfrastructures","1")
                    .contentType(APPLICATION_JSON_UTF8)
                    .content(ControllerUtil.requestData(applicationToInfrastructureLinkingDtoList))
                    .accept(APPLICATION_JSON_UTF8))
                    .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .linkApplicationsToInfrastructures(eq(1L),
                        anyListOf(ApplicationToInfrastructureLinkingDto.class));
    }

    @Test
    public void testLinkApplicationsToInfrastructuresWithNullIds() throws Exception {
        List<ApplicationToInfrastructureLinkingDto> applicationToInfrastructureLinkingDtoList = new ArrayList<>();
        ApplicationToInfrastructureLinkingDto applicationToInfrastructureLinkingDto = new ApplicationToInfrastructureLinkingDto();
        applicationToInfrastructureLinkingDto.setApplicationId(null);
        applicationToInfrastructureLinkingDto.setInfrastructureId(null);
        applicationToInfrastructureLinkingDtoList.add(applicationToInfrastructureLinkingDto);

        mvc.perform(
                        patch("/api/customers/{customerId}/applicationsToInfrastructures","1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(applicationToInfrastructureLinkingDtoList))
                                .accept(APPLICATION_JSON_UTF8))
                .andExpect(status().isNoContent());

        verify(applicationService, times(1))
                .linkApplicationsToInfrastructures(eq(1L),
                        anyListOf(ApplicationToInfrastructureLinkingDto.class));
    }
}