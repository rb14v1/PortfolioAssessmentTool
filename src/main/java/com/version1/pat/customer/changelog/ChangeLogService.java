package com.version1.pat.customer.changelog;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.Entity;
import com.version1.pat.customer.portfolio.SchemaService;
import com.version1.pat.util.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@Slf4j
public class ChangeLogService {

    private ChangeLogRepository changeLogRepository;
    private ObjectMapper objectMapper;
    private SchemaService schemaService;

    @Autowired
    public ChangeLogService(ChangeLogRepository changeLogRepository, ObjectMapper objectMapper, SchemaService schemaService) {
        this.changeLogRepository = changeLogRepository;
        this.objectMapper = objectMapper;
        this.schemaService = schemaService;
    }

    public List<Change> getListOfChanges(Dto dto, Entity entity) {
        List<Change> changes = new ArrayList<>();
        List<Field> populatedFields = BeanUtils.getNonNullFields(dto);
        populatedFields.stream().forEach(dtoField -> {
            try {
                Object newDtoValue = BeanUtils.property(dto, dtoField.getName());
                Object oldEntityValue = BeanUtils.property(entity, dtoField.getName());
                if(isChanged(oldEntityValue, newDtoValue))
                    changes.add(Change.builder()
                                    .fieldName(dtoField.getName())
                                    .columnName(schemaService.getColumnName(entity.getClass(), dtoField.getName()))
                                    .oldValue(oldEntityValue)
                                    .newValue(newDtoValue).build());
            } catch (Exception e) {
                log.error(e.getLocalizedMessage());
            }
        });
        log.info("There were " + changes.size() + " changes for " + entity);
        return changes;
    }

    private boolean isChanged(Object oldEntityValue, Object newDtoValue) {
        if(oldEntityValue == null)
            return true;

        if (oldEntityValue instanceof Date) {
            String oldValue = new SimpleDateFormat("dd/MM/yyyy").format(oldEntityValue);
            return !newDtoValue.equals(oldValue);
        }

        if (oldEntityValue instanceof BigDecimal) {
            return !((BigDecimal) oldEntityValue).stripTrailingZeros().toPlainString().equals((new BigDecimal(newDtoValue.toString())).stripTrailingZeros().toPlainString());
        }

        return !oldEntityValue.toString().equals(newDtoValue.toString());
    }

    public void recordInsert(Entity entity) {
        try {
            changeLogRepository.save(build(entity, ChangeType.INSERT, objectMapper.writeValueAsString(entity)));
        }
        catch (Exception e) {
            log.error("Exception recording changelog insertion for entity " + entity +". Error: " + e.getMessage(), e);
            throw new ApiException("Exception recording changelog insertion for entity " + entity +". Error: " + e.getMessage());
        }
    }

    public void recordUpdate(Entity entity, List<Change> changes) {
        try {
            changeLogRepository.save(build(entity, ChangeType.UPDATE, objectMapper.writeValueAsString(changes)));
        }
        catch (Exception e) {
            log.error("Exception recording changelog update for entity " + entity +". Error: " + e.getMessage(), e);
            throw new ApiException("Exception recording changelog update for entity " + entity +". Error: " + e.getMessage());
        }
    }

    public void recordDelete(Entity entity) {
        try {
            changeLogRepository.save(build(entity, ChangeType.DELETE, ""));
        }
        catch (Exception e) {
            log.error("Exception recording changelog deletion for entity " + entity +". Error: " + e.getMessage(), e);
            throw new ApiException("Exception recording changelog deletion for entity " + entity +". Error: " + e.getMessage());
        }
    }

    private ChangeLog build(Entity entity, ChangeType changeType, String changeContents) {
        return ChangeLog.builder()
                .id(ChangeLogId.builder()
                        .entityId(entity.getId())
                        .createdDate(LocalDateTime.now(ZoneOffset.UTC))
                        .entityType(entity.getEntityType())
                        .build())
                .changeType(changeType)
                .changeContents(changeContents)
                .entityReference(entity.getEntityReference())
                .createdBy(entity.getAuditInfo().getCreatedBy())
                .documentId(entity.getDocumentId())
                .customerId(entity.getCustomer().getId())
                .build();
    }

    public List<ChangeLog> getDocumentChangeLog(Long customerId, Long documentId) {
        log.info("Inside getDocumentChangeLog method for getting list of changelog records associated with customer " + customerId + " for document " + documentId);
        return changeLogRepository.getDocumentChangeLog(customerId, documentId);
    }
}
