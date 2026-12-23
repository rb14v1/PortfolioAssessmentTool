package com.version1.pat.util.bespokemapping;

import org.json.JSONArray;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@SpringBootTest(classes = BespokeMappingController.class)
@EnableWebMvc
public class BespokeMappingControllerTest {

    @Autowired
    WebApplicationContext webApplicationContext;

    private MockMvc mvc;

    @MockBean
    private BespokeMappingService bespokeMappingService;

    @BeforeEach
    public void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }


    @Test
    public void testGetBespokeMappingSchema() throws Exception {
        when(bespokeMappingService.getBespokeMappingSchema()).thenReturn("[{\"property\":\"name\",\"object\":\"infrastructure\",\"datatype\":\"string\",\"unit\":\"\"},{\"property\":\"environment\",\"object\":\"infrastructure\",\"datatype\":\"string\",\"unit\":\"\"}]");
        MvcResult mvcResult = mvc.perform(
                        get("/api/bespoke/schema"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.valueOf("text/plain;charset=ISO-8859-1")))
                .andReturn();
        verify(bespokeMappingService, times(1)).getBespokeMappingSchema();
        JSONArray output = new JSONArray(mvcResult.getResponse().getContentAsString());
        assertEquals(output.length(), 2);
        assertEquals(output.getJSONObject(0).get("object"), "infrastructure");
    }
}
