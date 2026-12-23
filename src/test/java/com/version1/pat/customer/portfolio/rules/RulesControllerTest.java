package com.version1.pat.customer.portfolio.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.version1.pat.customer.portfolio.rules.RulesController;
import com.version1.pat.customer.portfolio.rules.RulesService;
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

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = RulesController.class)
@EnableWebMvc
class RulesControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    @MockBean
    private RulesService rulesService;

    @Test
    public void testApplyRules() throws Exception {

        MockMvc mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        MvcResult mvcResult = mvc.perform(
            put("/api/customers/{customerId}/rules","5"))
                .andExpect(status().isCreated())
                .andExpect(content().string("Rules applied successfully for all entities which are present in the customer 5"))
                .andReturn();

        verify(rulesService, times(1))
                .applyRules(eq(5L), isNull());

        assertEquals("Rules applied successfully for all entities which are present in the customer 5",
                mvcResult.getResponse().getContentAsString());
    }

    @Test
    public void testApplyRulesWithDocId() throws Exception {

        MockMvc mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        MvcResult mvcResult = mvc.perform(
                put("/api/customers/{customerId}/rules?documentId=1","5"))
            .andExpect(status().isCreated())
            .andExpect(content().string("Rules applied successfully for all entities which are present in the customer 5"))
            .andReturn();

        verify(rulesService, times(1))
            .applyRules(eq(5L), eq(1l));

        assertEquals("Rules applied successfully for all entities which are present in the customer 5",
            mvcResult.getResponse().getContentAsString());
    }
}