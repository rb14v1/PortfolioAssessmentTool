package com.version1.pat.customer.changelog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.portfolio.SchemaService;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.infrastructure.Infrastructure;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
public class ChangeLogServiceTest {

    @Mock
    private ChangeLogRepository changeLogRepository;
    @Mock
    private SchemaService schemaService;
    @Mock
    private ObjectMapper objectMapper;
    @InjectMocks
    private ChangeLogService changeLogService;

    @Test
    public void test_getListOfChanges_NoChanges() throws ParseException {
        ApplicationDto dto = new ApplicationDto();
        Application entity = new Application();
        entity.setAuditInfo(new AuditInfo());

        List<Change> changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setAlias("A");
        entity.setAlias("A");
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setEndOfLifeDate("31/12/2023");
        entity.setEndOfLifeDate(new SimpleDateFormat("dd/MM/yyyy").parse("31/12/2023"));
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setUserCount("1");
        entity.setUserCount(1);
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        entity.setPublicFacing(Boolean.TRUE);
        dto.setPublicFacing("true");
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());
    }

    @Test
    public void test_getListOfChanges_WithChanges() throws ParseException {
        ApplicationDto dto = new ApplicationDto();
        Application entity = new Application();
        entity.setAuditInfo(new AuditInfo());

        List<Change> changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setAlias("A");
        entity.setAlias("B");
        dto.setEndOfLifeDate("31/12/2023");
        entity.setEndOfLifeDate(new SimpleDateFormat("dd/MM/yyyy").parse("01/01/2023"));
        dto.setUserCount("1");
        entity.setUserCount(2);
        dto.setPublicFacing("false");
        entity.setPublicFacing(Boolean.TRUE);

        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(4, changes.size());
    }

    @Test
    public void test_getListOfChanges_ReplacingNulls() throws ParseException {
        ApplicationDto dto = new ApplicationDto();
        Application entity = new Application();
        entity.setAuditInfo(new AuditInfo());

        List<Change> changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setAlias("A");
        entity.setAlias(null);
        dto.setEndOfLifeDate("31/12/2023");
        entity.setEndOfLifeDate(null);
        dto.setUserCount("1");
        entity.setUserCount(null);
        dto.setPublicFacing("false");
        entity.setPublicFacing(null);

        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(4, changes.size());

    }

    @Test
    public void test_getListOfChanges_WhenTwoRecordsAreSame() throws ParseException {
        InfrastructureDto dto = new InfrastructureDto();
        Infrastructure entity = new Infrastructure();
        entity.setAuditInfo(new AuditInfo());

        List<Change> changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setStorage("80");
        entity.setStorage(BigDecimal.valueOf(80.0));
        dto.setName(null);
        entity.setName("NULL");
        dto.setRam("1");
        entity.setRam(Integer.valueOf("1"));
        dto.setInScope("false");
        entity.setInScope(Boolean.valueOf("false"));

        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setStorage("80.0");
        entity.setStorage(BigDecimal.valueOf(80));
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

        dto.setStorage("80.010");
        entity.setStorage(BigDecimal.valueOf(80.0100));
        changes = changeLogService.getListOfChanges(dto, entity);
        assertEquals(0, changes.size());

    }
}
