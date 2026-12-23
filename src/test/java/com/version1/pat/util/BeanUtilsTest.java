package com.version1.pat.util;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BeanUtilsTest {

    @Test
    public void test_property() {
        InfrastructureDto dto = new InfrastructureDto();
        dto.setOperatingSystem("Windows");
        dto.setOperatingSystemVersion("10");
        assertEquals(dto.getOperatingSystem(), BeanUtils.property(dto, "operatingSystem"));
        assertEquals(dto.getOperatingSystemVersion(), BeanUtils.property(dto, "operatingSystemVersion"));

        assertThrows(ApiException.class, () -> {
            BeanUtils.property(dto, "invalidProperty");
        });

        assertThrows(ApiException.class, () -> {
            BeanUtils.property(dto, null);
        });

        assertThrows(ApiException.class, () -> {
            BeanUtils.property(dto, " ");
        });
    }

    @Test
    public void test_getNonNullFields(){
        InfrastructureDto dto = new InfrastructureDto();
        dto.setName("Infra1");
        dto.setComments("Infra test");
        dto.setOperatingSystem("Windows");
        dto.setOperatingSystemVersion("10");
        assertEquals(5, BeanUtils.getNonNullFields(dto).size());

        dto.setInScope("true");
        assertEquals(6, BeanUtils.getNonNullFields(dto).size());
    }

}
