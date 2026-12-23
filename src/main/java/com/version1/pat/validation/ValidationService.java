package com.version1.pat.validation;

import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.documents.validation.ValidationMessage;
import com.version1.pat.customer.documents.validation.ValidationMessageService;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.validation.annotations.ConfigValue;
import com.version1.pat.validation.annotations.ProductField;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;

import static com.version1.pat.util.BeanUtils.stringProperty;
import static com.version1.pat.util.StringUtils.join;
import static com.version1.pat.validation.ValidationConstants.INVALID_CONFIG_VALUE;

@Service
@Slf4j
public class ValidationService {

    private DocumentService documentService;
    private CustomerConfigService configService;
    private ValidationMessageService validationMessageService;
    private Validator validator;

    @Autowired
    public ValidationService(DocumentService documentService,
                             CustomerConfigService configService,
                             ValidationMessageService validationMessageService,
                             Validator validator) {
        this.documentService = documentService;
        this.configService = configService;
        this.validationMessageService = validationMessageService;
        this.validator = validator;
    }

    public List<ValidationMessage> validate(Dto dto) {
        List<ValidationMessage> errors = new ArrayList<>();
        Set<ConstraintViolation<Dto>> violations = validator.validate(dto);
        log.info("Found " + violations.size() + " validation errors");

        if(violations.size() > 0 ) {
            for (var violation : violations) {
                log.info("Record validation error for field " + violation.getExecutableParameters());
                String path = violation.getPropertyPath().toString();
                String value = violation.getInvalidValue() != null ? violation.getInvalidValue().toString() : null;

                if(violation.getInvalidValue() instanceof Dto) {
                    if (dto.getClass().isAnnotationPresent(ProductField.class)) {
                        ProductField productField = dto.getClass().getDeclaredAnnotation(ProductField.class);
                        if (violation.getMessage().equals(productField.message())) {
                            path = productField.name();
                            value = join(" ", stringProperty(dto, productField.name()), stringProperty(dto, productField.version()));
                        }
                    }
                }

                errors.add(validationMessageService.recordValidationError(dto, violation.getMessage(), path, value));
            }
        }

        validateConfigListValues(dto, errors);

        return errors;
    }

    private void validateConfigListValues(Dto dto, List<ValidationMessage> errors) {
        final List<CustomerConfig> configList = configService.getCustomerConfigsForCustomer(dto.getCustomerId());
        Arrays.stream(dto.getClass().getDeclaredFields()).filter(field -> {return field.isAnnotationPresent(ConfigValue.class);}).forEach(field -> {
            try {
                field.setAccessible(true);
                String value = (String)field.get(dto);
                if(StringUtils.hasText(value)) {
                    String configType = field.getDeclaredAnnotation(ConfigValue.class).value();
                    Optional<CustomerConfig> matchingConfig =
                        configList.stream().filter(config -> {
                            return config.getType().equals(configType) && config.getLabel().equals(value);
                        }).findFirst();
                    if (matchingConfig.isEmpty()) {
                        errors.add(validationMessageService.recordValidationError(
                                dto, String.format(INVALID_CONFIG_VALUE, configType),
                                field.getName(), value));
                    }
                }
            } catch (IllegalAccessException e) {
                log.error("Issue accessing DTO field for validation check. " + e.getMessage(), e);
            }
        });
    }

}
