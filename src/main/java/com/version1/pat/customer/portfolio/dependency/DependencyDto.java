package com.version1.pat.customer.portfolio.dependency;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.documents.DocumentType;
import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.validation.annotations.ConfigValue;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(onlyExplicitlyIncluded = true, callSuper = true)
public class DependencyDto extends Dto {

    private String comments;
    private String dependencyTechnology;
    @ConfigValue("dependency_type")
    private String dependencyType;
    @ToString.Include
    private String dependentOn;
    @ConfigValue("dependency_direction")
    private String direction;
    private String frequency;
    private String via;
    private String volume;

    public void normaliseUnits(DocumentType documentType) {
        switch (documentType) {
            case OFFLINE_TEMPLATE:
            case AZURE_MIGRATE:
            case MOVERE:
                //nothing to do here as we don't yet map Dependency data from 3rd parties
                break;
            default:
                throw new ApiException("Unsupported document type");
        }
    }
}
