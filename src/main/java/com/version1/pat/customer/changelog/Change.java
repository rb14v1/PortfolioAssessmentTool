package com.version1.pat.customer.changelog;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Change {

    private String fieldName;
    private String columnName;
    private Object oldValue;
    private Object newValue;
}
