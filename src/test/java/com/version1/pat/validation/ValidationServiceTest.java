package com.version1.pat.validation;

import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import java.util.ArrayList;
import java.util.List;

import static com.version1.pat.validation.ValidationConstants.INVALID_APP_V1_REF_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_DATE_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_DECIMAL_NUMBER_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.INVALID_WHOLE_NUMBER_MESSAGE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.annotation.DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD;

import com.version1.pat.customer.config.CustomerConfig;
import com.version1.pat.customer.config.CustomerConfigService;
import com.version1.pat.customer.documents.validation.ValidationMessage;
import com.version1.pat.customer.documents.validation.ValidationMessageRepository;
import com.version1.pat.customer.documents.validation.ValidationMessageService;
import com.version1.pat.customer.portfolio.SchemaService;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import com.version1.pat.customer.portfolio.component.ComponentDto;
import com.version1.pat.customer.portfolio.dependency.DependencyDto;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentService;
import com.version1.pat.customer.portfolio.infrastructure.InfrastructureDto;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(SpringExtension.class)
public class ValidationServiceTest {
    private static CustomerConfigService configService;
    private static ValidationMessageService validationMessageService;
    private static ValidationMessageRepository validationMessageRepository;
    private static ValidatorFactory factory;
    private static ValidationService validationService;

    @BeforeAll
    public static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();
        DocumentService doc = mock(DocumentService.class);
        configService = mock(CustomerConfigService.class);
        validationMessageRepository = mock(ValidationMessageRepository.class);
        validationMessageService = new ValidationMessageService(validationMessageRepository, new SchemaService());
        validationService = new ValidationService(doc, configService, validationMessageService, validator);
    }

    @BeforeEach
    public void reset() {
        //Mockito.reset(validationMessageRepository);
    }


    @AfterAll
    public static void close() {
        factory.close();
    }

    @Test
    public void testValidationForApplication() {
        ApplicationDto applicationDto = new ApplicationDto();
        applicationDto.setV1Ref("a");
        applicationDto.setEndOfLifeDate("a");
        applicationDto.setAverageSupportCallsPerMonth("Five");

        Document doc = new Document();
        doc.setId(1l);
        doc.setDocumentName("Test Document");
        applicationDto.setDocument(doc);
        List<ValidationMessage> errors = validationService.validate(applicationDto);

        assertEquals("Applications", errors.get(0).getSheetName());
        assertEquals(applicationDto.toString(), errors.get(0).getRecordRef());
        assertEquals(3, errors.size());

        // Confirm Error Messages correct
        errors.forEach(validationMessage -> {
            switch (validationMessage.getColumnName()) {
                case "Associated Server or VM Count":
                case "Associated Dependency Count":
                case "Associated Component Count":
                case "Associated Db Count":
                case "Complexity":
                    assertEquals(INVALID_WHOLE_NUMBER_MESSAGE, validationMessage.getMessage());
                    break;
                case "V1 Reference":
                    assertEquals(INVALID_APP_V1_REF_MESSAGE, validationMessage.getMessage());
                    break;
                case "End of Life Date":
                    assertEquals(INVALID_DATE_MESSAGE, validationMessage.getMessage());
                    break;
            }
            assertEquals(validationMessage.getDocument(), doc);
        });
    }

    @Test
    public void testValidationServiceCompDto() {
        ComponentDto componentDto = new ComponentDto();
        componentDto.setV1Ref("c");
        componentDto.setDatabaseSize("5.5");
        componentDto.setEndOfSupportDate("32-02-2022");

        Document doc = new Document();
        doc.setDocumentName("Test Document");
        componentDto.setDocument(doc);

        List<ValidationMessage> errors = validationService.validate(componentDto);

        assertEquals("Components", errors.get(0).getSheetName());
        assertEquals(componentDto.toString(), errors.get(0).getRecordRef());
        assertEquals(2, errors.size());

        // Confirm Error Messages correct
        errors.forEach(validationMessage -> {
            switch (validationMessage.getColumnName()) {
                case "Database Size Gb":
                    assertEquals(INVALID_DECIMAL_NUMBER_MESSAGE, validationMessage.getMessage());
                    break;
                case "V1 Reference":
                    assertEquals(INVALID_APP_V1_REF_MESSAGE, validationMessage.getMessage());
                    break;
                case "End Of Support Date":
                    assertEquals(INVALID_DATE_MESSAGE, validationMessage.getMessage());
                    break;
            }
            assertEquals(doc, validationMessage.getDocument());
        });

    }

    @Test
    public void testValidationServiceInfraDto(){
        InfrastructureDto infrastructureDto = new InfrastructureDto();
        infrastructureDto.setV1Ref("i");
        infrastructureDto.setCores("5.5");
        infrastructureDto.setEndOfSupportDate("32-02-2022");
        infrastructureDto.setNicCount("6.5");
        infrastructureDto.setRam("7.5");
        infrastructureDto.setStorage("A");
        infrastructureDto.setTier1StorageCount("B");
        infrastructureDto.setTier2StorageCount("C");
        infrastructureDto.setTier3StorageCount("D");
        infrastructureDto.setTier4StorageCount("E");

        Document doc = new Document();
        doc.setDocumentName("Test Document");
        infrastructureDto.setDocument(doc);

        List<ValidationMessage> errors = validationService.validate(infrastructureDto);

        assertEquals("Infrastructures", errors.get(0).getSheetName());
        assertEquals(infrastructureDto.toString(), errors.get(0).getRecordRef());
        assertEquals(10, errors.size());

        // Confirm Error Messages correct
        errors.forEach(validationMessage -> {
            switch (validationMessage.getColumnName()) {
                case "NIC Count":
                case "RAM":
                case "vCPU / CPU / Cores":
                case "Tier 1 Storage":
                case "Tier 2 Storage":
                case "Tier 3 Storage":
                case "Tier 4 Storage":
                    assertEquals(INVALID_WHOLE_NUMBER_MESSAGE, validationMessage.getMessage());
                    break;
                case "Storage(Gb)":
                    assertEquals(INVALID_DECIMAL_NUMBER_MESSAGE, validationMessage.getMessage());
                    break;
                case "V1 Reference":
                    assertEquals(INVALID_APP_V1_REF_MESSAGE, validationMessage.getMessage());
                    break;
                case "End of Extended Support Date":
                    assertEquals(INVALID_DATE_MESSAGE, validationMessage.getMessage());
                    break;
            }
            assertEquals(validationMessage.getDocument(), doc);
        });
    }

    @Test
    public void testValidationServiceDependencyDto(){
        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setV1Ref("d");
        dependencyDto.setCustomerId(1L);
        dependencyDto.setId(5L);

        Document doc = new Document();
        doc.setDocumentName("Test Document");
        dependencyDto.setDocument(doc);

        List<ValidationMessage> errors = validationService.validate(dependencyDto);

        assertEquals("Dependencies", errors.get(0).getSheetName());
        assertEquals("V1 Reference", errors.get(0).getColumnName());
        assertEquals(dependencyDto.toString(), errors.get(0).getRecordRef());
        assertEquals("v1Ref", errors.get(0).getFieldName());
        assertEquals("D", errors.get(0).getV1Ref());
        assertEquals(1L, errors.get(0).getCustomerId());
        assertEquals(5L, errors.get(0).getRecordId());
        assertEquals(INVALID_APP_V1_REF_MESSAGE, errors.get(0).getMessage());
        assertNull(errors.get(0).getId());
        assertEquals(1, errors.size());
        assertEquals(doc, errors.get(0).getDocument());
    }

    @Test
    @DirtiesContext(classMode = BEFORE_EACH_TEST_METHOD)
    public void testValidationMessageSaves(){
        setUp();

        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setV1Ref("d");

        Document doc = new Document();
        doc.setDocumentName("Test Document");
        dependencyDto.setDocument(doc);

        List<ValidationMessage> errors = validationService.validate(dependencyDto);

        assertEquals(1, errors.size());
        verify(validationMessageRepository, (times(1))).save(any());
    }

    @Test
    @DirtiesContext(classMode = BEFORE_EACH_TEST_METHOD)
    public void testValidationMessageDoesntSaveEmptyDocument(){
        setUp();

        DependencyDto dependencyDto = new DependencyDto();
        dependencyDto.setV1Ref("d");

        List<ValidationMessage> errors = validationService.validate(dependencyDto);

        verify(validationMessageRepository, never()).save(any());
    }

    @Test
    public void testConfigListValidation() {

        CustomerConfig healthRagRed = new CustomerConfig();
        CustomerConfig healthRagAmber = new CustomerConfig();
        CustomerConfig healthRagGreen = new CustomerConfig();
        CustomerConfig yesNoConfigYes = new CustomerConfig();
        CustomerConfig yesNoConfigNo = new CustomerConfig();
        healthRagRed.setType("health_rag");
        healthRagRed.setLabel("Red");
        healthRagAmber.setType("health_rag");
        healthRagAmber.setLabel("Amber");
        healthRagGreen.setType("health_rag");
        healthRagGreen.setLabel("Green");
        yesNoConfigYes.setType("yes_no");
        yesNoConfigYes.setLabel("Yes");
        yesNoConfigNo.setType("yes_no");
        yesNoConfigNo.setLabel("No");
        List<CustomerConfig> configList = new ArrayList<>(List.of(healthRagRed, healthRagAmber, healthRagGreen,
            yesNoConfigYes, yesNoConfigNo));

        when(configService.getCustomerConfigsForCustomer(1l)).thenReturn(configList);

        ApplicationDto dto = new ApplicationDto();
        dto.setCustomerId(1l);

        dto.setHealthRAGDerived(null);
        List<ValidationMessage> errors = validationService.validate(dto);
        assertEquals(0, errors.size());

        dto.setHealthRAGDerived("");
        errors = validationService.validate(dto);
        assertEquals(0, errors.size());

        dto.setHealthRAGDerived("Red");
        errors = validationService.validate(dto);
        assertEquals(0, errors.size());

        dto.setHealthRAGDerived("Ready");
        errors = validationService.validate(dto);
        assertEquals(1, errors.size());
        assertEquals("Unrecognised value entered for config list field 'health_rag'", errors.get(0).getMessage());
        assertEquals("healthRAGDerived", errors.get(0).getFieldName());
        assertEquals("Ready", errors.get(0).getValue());


    }

}
