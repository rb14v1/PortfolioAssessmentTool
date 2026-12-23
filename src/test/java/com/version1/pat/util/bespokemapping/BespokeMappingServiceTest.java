package com.version1.pat.util.bespokemapping;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BespokeMappingServiceTest {

    @Mock
    private BespokeMappingHttpClient httpClient;

    @InjectMocks
    private BespokeMappingService bespokeMappingService;

    @Test
    public void testGetBespokeMappingSchema() throws Exception {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiaWF0IjoxNTE2MjM5MDIyfQ.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        when(httpClient.getToken()).thenReturn(token);
        when(httpClient.getSchemaDetails(token)).thenReturn("[{\"property\":\"name\",\"object\":\"infrastructure\",\"datatype\":\"string\",\"unit\":\"\"},{\"property\":\"environment\",\"object\":\"infrastructure\",\"datatype\":\"string\",\"unit\":\"\"}]");
        String response = bespokeMappingService.getBespokeMappingSchema();
        verify(httpClient, times(1)).getToken();
        verify(httpClient, times(1)).getSchemaDetails(token);
        assertNotNull(response);

    }
}
