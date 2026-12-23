package com.version1.pat.customer.documents.validation;

import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.customer.portfolio.SchemaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ValidationMessageService {

    private ValidationMessageRepository repository;
    private SchemaService schemaService;

    @Autowired
    public ValidationMessageService(ValidationMessageRepository repository, SchemaService schemaService) {
        this.repository = repository;
        this.schemaService = schemaService;
    }

    public ValidationMessage recordValidationError(Dto dto, String message, String fieldName, String value) {
        ValidationMessage error = ValidationMessage.builder()
                .customerId(dto.getCustomerId())
                .document(dto.getDocument())
                .recordId(dto.getId())
                .recordRef(dto.toString())
                .v1Ref(dto.getV1Ref())
                .sheetName(this.schemaService.getSheetNames().get(dto.getClass()))
                .columnName(this.schemaService.getColumnNames().get(dto.getClass()).get(fieldName))
                .fieldName(fieldName)
                .message(message)
                .value(value)
                .type(MessageType.VALIDATION_ERROR)
                .build();
        if(error.getDocument() != null) {
            log.info("Recording validation error for record " + dto +" - " + message);
            this.repository.save(error);
        }
        return error;
    }

    public ValidationMessage recordAutoCorrection(Dto dto, String fieldName, String oldValue, String newValue) {

        ValidationMessage autoCorrection = ValidationMessage.builder()
                .customerId(dto.getCustomerId())
                .document(dto.getDocument())
                .recordId(dto.getId())
                .v1Ref(dto.getV1Ref())
                .sheetName(this.schemaService.getSheetNames().get(dto.getClass()))
                .columnName(this.schemaService.getColumnNames().get(dto.getClass()).get(fieldName))
                .fieldName(fieldName)
                .value(oldValue)
                .newValue(newValue)
                .type(MessageType.AUTO_CORRECTION)
                .build();
        if(autoCorrection.getDocument() != null) {
            log.info("Recording auto correction for record " + dto +" - " + oldValue + ":" + newValue);
            this.repository.save(autoCorrection);
        }
        return autoCorrection;
    }
}
