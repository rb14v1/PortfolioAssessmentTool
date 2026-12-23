package com.version1.pat.customer.documents;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {

    private String bespokeMappingOutput;
    private String bespokeEtlOutput;
    private String userRecommendedMapping;
    private DocumentStatus documentStatus;
    private String adfOutput;
}
