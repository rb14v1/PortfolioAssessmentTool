package com.version1.pat.customer.portfolio;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.documents.validation.ValidationMessage;
import com.version1.pat.formatters.FieldFormattingService;
import com.version1.pat.validation.ValidationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public abstract class EntityController<EntityType extends Entity, DtoType extends Dto> {

    @Autowired
    private ValidationService validationService;
    @Autowired
    private DocumentService documentService;
    @Autowired
    private FieldFormattingService fieldFormattingService;

    @PostMapping
    public ResponseEntity<Object> save(@PathVariable @NotNull Long customerId,
                                       @RequestBody @NotNull List<DtoType> dtoList) {
        try {
            log.info("Saving list of records related to customer " + customerId);

            List<DtoType> validDtos = new ArrayList<>();
            Document associatedDocument = null;
            List<ValidationMessage> errors = new ArrayList<>();
            dtoList = dtoList.stream().distinct().collect(Collectors.toList());
            for (var dto : dtoList) {
                dto.setCustomerId(customerId);
                if (associatedDocument == null && dto.getDocumentId() != null) {
                    associatedDocument = documentService.findById(dto.getDocumentId()).get();
                }

                dto.setDocument(associatedDocument);
                fieldFormattingService.format(dto);

                if (!dto.isEmptyRecord()) {
                    if (associatedDocument != null) {
                        dto.normaliseUnits(DocumentType.ofType(associatedDocument.getDocumentType()));
                    }
                    errors.addAll(validationService.validate(dto));
                }
            }

            if (!errors.isEmpty()) {
                List<String> invalidDtoRefs = errors.stream().distinct().map(ValidationMessage::getRecordRef).collect(Collectors.toList());
                validDtos = dtoList.stream().filter(dtoType -> invalidDtoRefs.stream().noneMatch(s -> dtoType.toString().equals(s))).collect(Collectors.toList());
                if (validDtos.size() == 0) {
                    log.info("No records out of " + dtoList.size() +" persisted due to validation errors");
                    return ResponseEntity.status(HttpStatus.MULTI_STATUS).body("{\"message\":\"No records out of " + dtoList.size() + " persisted due to validation errors"+ "\"}");
                }
                getService().saveList(validDtos);
                return ResponseEntity.status(HttpStatus.MULTI_STATUS).body("{\"message\":\"Total " + validDtos.size() + " records out of " + dtoList.size() + " persisted"+ "\"}");
            }
            getService().saveList(dtoList);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error(
                    "Exception occurred while saving list of application records related to customer "
                            + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PatchMapping(value = "/{entityId}")
    protected ResponseEntity<Object> save(@PathVariable @NotNull Long customerId,
                                          @PathVariable @NotNull Long entityId,
                                          @RequestBody @NotNull DtoType dto) {
        try {
            log.info("Updating record " + entityId + " related to customer " + customerId + ": " + dto);

            Document associatedDocument = dto.getDocumentId() != null ?
                    documentService.findById(dto.getDocumentId()).get() : null;

            dto.setId(entityId);
            dto.setCustomerId(customerId);
            dto.setDocument(associatedDocument);

            fieldFormattingService.format(dto);

            if (dto.isEmptyRecord()) {
                return new ResponseEntity<Object>("No data present", HttpStatus.BAD_REQUEST);
            }

            List<ValidationMessage> errors = validationService.validate(dto);
            if (!errors.isEmpty()) {
                return new ResponseEntity<Object>(errors, HttpStatus.BAD_REQUEST);
            }

            getService().saveSingle(dto);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred saving record " + entityId + " related to customer " + customerId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    protected abstract EntityService<EntityType, DtoType> getService();
}
