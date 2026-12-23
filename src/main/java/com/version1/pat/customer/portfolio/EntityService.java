package com.version1.pat.customer.portfolio;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.changelog.Change;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.util.AuthUtils;
import com.version1.pat.customer.CustomerService;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.CrudRepository;
import org.springframework.util.StringUtils;

@Slf4j
public abstract class EntityService<EntityType extends Entity, DtoType extends Dto> {

    @Autowired
    protected CustomerService customerService;
    @Autowired
    protected CustomerConfigService CustomerConfigService;
    @Autowired
    protected ModelMapper modelMapper;
    @Autowired
    protected ChangeLogService changeLogService;
    private Map<Class<? extends Dto>, List<Field>> idFieldsMap = new HashMap<>();
    private Map<Field, Field> matchingEntityFieldsMap = new HashMap<>();

    public void saveSingle(DtoType dto) {
        log.info("Entered save for record " + dto);
        this.saveList(Arrays.asList(dto));
    }

    public void saveList(List<DtoType> dtoList) {
        log.info("Entered save with list " + dtoList);
        Long customerId = dtoList.get(0).getCustomerId();
        Document associatedDocument = dtoList.get(0).getDocument();
        Customer customer = customerService.getCustomerByIdWithEagerLoad(customerId);
        String userId = associatedDocument != null ? associatedDocument.getAuditInfo().getCreatedBy() :
            AuthUtils.getLoggedInUserEmail();

        for (DtoType dto : dtoList) {
            try {
                if (!dto.isEmptyRecord()) {
                    Entity entity = this.findOrCreate(customer, dto, associatedDocument);
                    entity.touch(userId);
                    if(entity.getId() == null) {
                        saveEntity(dto, entity);
                        changeLogService.recordInsert(entity);
                    }
                    else {
                        List<Change> changes = changeLogService.getListOfChanges(dto, entity);
                        if(changes.size() > 0) {
                            saveEntity(dto, entity);
                            changeLogService.recordUpdate(entity, changes);
                        }
                    }
                }
            } catch (Exception e) {
                log.error("Error in save for " + dto, e);
                throw new ApiException(e.getLocalizedMessage());
            }
        }
        ;
    }

    private void saveEntity(DtoType dto, Entity entity) {
        this.modelMapper.map(dto, entity);
        entity.calculateEntityCompleteness();
        this.getRepo().save(entity);
    }

    private EntityType findOrCreate(Customer customer, DtoType dto, Document associatedDocument) {
        EntityType matchingEntity = this.findMatchingRecord(customer, dto);
        if (matchingEntity == null) {
            matchingEntity = createNewRecord(customer, associatedDocument);
        }
        return matchingEntity;
    }

    private EntityType findMatchingRecord(Customer customer, DtoType dto) {
        EntityType matchingEntity = null;
        try {
            Set<EntityType> entities = getEntities(customer);

            if (dto.getId() != null) {
                matchingEntity = entities.stream().filter(record -> record.getId().equals(dto.getId())).findFirst().get();
            }

            boolean naturalKeyMatched = false;
            if (matchingEntity == null) {
                List<Field> keyFields = getKeyFields(dto);

                Predicate<EntityType> predicate = (entity) -> {
                    for (Field idField : keyFields) {
                        try {
                            String dtoValue = (String) idField.get(dto);
                            String entityValue = getMatchingEntityValue(entity, idField);
                            return StringUtils.hasText(dtoValue) && StringUtils.hasText(entityValue) && dtoValue.equalsIgnoreCase(entityValue);
                        } catch (IllegalAccessException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    return false;
                };

                List<EntityType> matchingEntities = entities.stream().filter(predicate).collect(Collectors.toList());

                if (matchingEntities.size() == 1) {
                    naturalKeyMatched = true;
                    matchingEntity = matchingEntities.get(0);

                } else if (matchingEntities.size() > 1) {
                    naturalKeyMatched = true;
                }
            }

            if (matchingEntity == null && naturalKeyMatched) {
                log.warn("Found multiple records with duplicate natural key. Dto : " + dto);
            }

        } catch (Exception e) {
            log.error("Error in findMatchingRecord: " + dto + ". Error = " + e.getMessage(), e);
            throw new ApiException("Error in findMatchingRecord: " + dto + ". Error = " + e.getMessage());
        }
        return matchingEntity;
    }

    private EntityType createNewRecord(Customer customer, Document associatedDocument) {
        EntityType matchingEntity = newInstance();
        matchingEntity.setCustomer(customer);
        String userId = associatedDocument != null ? associatedDocument.getAuditInfo().getCreatedBy() :
            AuthUtils.getLoggedInUserEmail();
        matchingEntity.setAuditInfo(new AuditInfo(userId, LocalDateTime.now(ZoneOffset.UTC)));
        return matchingEntity;
    }

    private List<Field> getKeyFields(DtoType dto) {
        List<Field> keyFields = this.idFieldsMap.get(dto.getClass());
        if (keyFields == null) {
            keyFields = dto.getNaturalKeys();
            this.idFieldsMap.put(dto.getClass(), keyFields);
        }
        return keyFields;
    }

    private String getMatchingEntityValue(EntityType entity, Field dtoField) {
        String entityValue = null;
        Field entityField = matchingEntityFieldsMap.get(dtoField);
        try {
            if (entityField == null) {
                entityField = entity.getClass().getDeclaredField(dtoField.getName());
                entityField.setAccessible(true);
                matchingEntityFieldsMap.put(dtoField, entityField);
            }
            Object entityValueObj = entityField.get(entity);
            if (entityValueObj != null) {
                entityValue = entityValueObj.toString();
            }
        } catch (Exception e) {
            log.error("Exception getting matching entity field for dto field :" + dtoField + ", error = " + e.getMessage(), e);
            throw new ApiException("Exception getting matching entity field for dto field :" + dtoField + ", error = " + e.getMessage());
        }
        return entityValue;
    }

    protected abstract EntityType newInstance();

    protected abstract Set<EntityType> getEntities(Customer customer);

    protected abstract CrudRepository getRepo();
}
