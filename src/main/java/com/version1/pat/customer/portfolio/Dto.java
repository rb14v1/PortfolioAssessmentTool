package com.version1.pat.customer.portfolio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.documents.Document;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import com.version1.pat.validation.ValidationConstants;
import com.version1.pat.validation.annotations.Boolean;
import com.version1.pat.validation.annotations.Derived;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import javax.validation.constraints.Pattern;
import java.lang.reflect.Field;
import java.util.*;

@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true)
@Slf4j
public abstract class Dto {

    @ToString.Include
    private Long id;
    @ToString.Include
    private Long customerId;
    @ToString.Include
    private Long documentId;
    @JsonIgnore
    private Document document;
    @ToString.Include
    @Pattern(regexp = ValidationConstants.V1_REF_PATTERN, message = ValidationConstants.INVALID_APP_V1_REF_MESSAGE)
    private String v1Ref;
    private String externalRef;
    private String comments;
    @Derived
    private String dataCompletenessDerived;
    @Boolean
    private String inScope;
    @Derived
    private String waveName;
    @Derived
    private MigrationStatus migrationStatus;

    public void setV1Ref(String v1Ref) {
        if (v1Ref != null)
            v1Ref = v1Ref.trim().toUpperCase();
        this.v1Ref = v1Ref;
    }

    @JsonIgnore
    public boolean isEmptyRecord() {
        boolean empty = true;

        List<Field> fields = new ArrayList<>(List.of(this.getClass().getDeclaredFields()));
        fields.addAll(List.of(Dto.class.getDeclaredFields()));

        for (Field field : fields) {
            try {
                field.setAccessible(true);
                Object value = field.get(this);
                if (value instanceof String) {
                    String strValue = (String) field.get(this);
                    if (strValue != null && strValue.length() > 0) {
                        empty = false;
                    }
                }
            } catch (IllegalAccessException e) {
                log.error("isEmptyRecord(): Access error for field " + field, e);
            }
        }
        return empty;
    }

    public abstract void normaliseUnits(DocumentType documentType);

    @JsonIgnore
    public List<Field> getNaturalKeys() {
        List<Field> keys = new ArrayList<>();
        for (Field field : this.getClass().getDeclaredFields()) {
            if (field.isAnnotationPresent(Identifier.class)) {
                field.setAccessible(true);
                keys.add(field);
            }
        }

        keys.sort(new Comparator<Field>() {
            @Override
            public int compare(Field o1, Field o2) {
                Integer p1 = o1.getDeclaredAnnotation(Identifier.class).priority();
                Integer p2 = o2.getDeclaredAnnotation(Identifier.class).priority();
                return p1.compareTo(p2);
            }
        });

        return keys;
    }

    @JsonIgnore
    public String getNaturalKeyValue()  {
        List<Field> keyFields = getNaturalKeys();
        String keyValue = "";

        for (Field keyField : keyFields) {
            keyField.setAccessible(true);
            try {
                Object value = keyField.get(this);
                if(value != null && StringUtils.hasText(value.toString()))
                    keyValue += value + "-";
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }

        if(StringUtils.hasText(keyValue)) return keyValue.substring(0, keyValue.length() - 1);

        return "";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Dto dto = (Dto) o;

        if (id !=null && dto.getId() != null) return id.equals(dto.getId());

        String thisNaturalKeyValue = getNaturalKeyValue();
        String dtoNaturalKeyValue = dto.getNaturalKeyValue();

        if (thisNaturalKeyValue.isEmpty() || dtoNaturalKeyValue.isEmpty()) return false;

        return thisNaturalKeyValue.equalsIgnoreCase(dtoNaturalKeyValue);
    }

    @Override
    public int hashCode() {
        return getNaturalKeyValue().hashCode();
    }
}
