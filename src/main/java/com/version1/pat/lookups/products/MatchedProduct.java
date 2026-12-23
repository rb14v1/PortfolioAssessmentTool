package com.version1.pat.lookups.products;

import lombok.*;

@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchedProduct {
    private String name;
    private String code;
    private Product.Version version;
}
