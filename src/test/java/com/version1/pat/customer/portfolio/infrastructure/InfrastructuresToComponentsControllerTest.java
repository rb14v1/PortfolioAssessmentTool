package com.version1.pat.customer.portfolio.infrastructure;

import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.util.TestConstants.APPLICATION_JSON_UTF8;
import static org.mockito.ArgumentMatchers.anyListOf;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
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
@SpringBootTest(classes = InfrastructuresToComponentsController.class)
@EnableWebMvc
class InfrastructuresToComponentsControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private InfrastructureService infrastructureService;

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    public void testLinkInfrastructuresToComponents() throws Exception {
        List<InfrastructuresToComponentsLinkingDto> InfraCompLinkingDto = new ArrayList<>();
        InfrastructuresToComponentsLinkingDto infrastructuresToComponentsLinkingDto =  new InfrastructuresToComponentsLinkingDto();
        infrastructuresToComponentsLinkingDto.setComponentId(1L);
        infrastructuresToComponentsLinkingDto.setComponentId(2L);
        InfraCompLinkingDto.add(infrastructuresToComponentsLinkingDto);

        mvc.perform(
            patch("/api/customers/{customerId}/infrastructuresToComponents","1")
                    .contentType(APPLICATION_JSON_UTF8)
                    .content(ControllerUtil.requestData(InfraCompLinkingDto))
                    .accept(APPLICATION_JSON_UTF8))
                    .andDo(print())
                    .andExpect(status().isNoContent());

        verify(infrastructureService, times(1))
                .linkInfrastructuresToComponents(eq(1L),
                        anyListOf(InfrastructuresToComponentsLinkingDto.class));

    }

    @Test
    public void testLinkInfrastructuresToComponentsWithNullIds() throws Exception {
        List<InfrastructuresToComponentsLinkingDto> InfraCompLinkingDto = new ArrayList<>();
        InfrastructuresToComponentsLinkingDto infrastructuresToComponentsLinkingDto =  new InfrastructuresToComponentsLinkingDto();
        infrastructuresToComponentsLinkingDto.setComponentId(null);
        infrastructuresToComponentsLinkingDto.setInfrastructureId(null);
        InfraCompLinkingDto.add(infrastructuresToComponentsLinkingDto);

        mvc.perform(
                        patch("/api/customers/{customerId}/infrastructuresToComponents","1")
                                .contentType(APPLICATION_JSON_UTF8)
                                .content(ControllerUtil.requestData(InfraCompLinkingDto))
                                .accept(APPLICATION_JSON_UTF8))
                .andDo(print())
                .andExpect(status().isNoContent());

        verify(infrastructureService, times(1))
                .linkInfrastructuresToComponents(eq(1L),
                        anyListOf(InfrastructuresToComponentsLinkingDto.class));

    }
}