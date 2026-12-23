
package com.version1.pat.validation.annotations;

import com.version1.pat.lookups.products.ProductCategory;
import com.version1.pat.validation.annotations.impl.ProductFieldValidator;

import javax.validation.Constraint;
import javax.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Constraint(validatedBy = ProductFieldValidator.class)
@Target({TYPE, ANNOTATION_TYPE})
@Retention(RUNTIME)
@Documented
public @interface ProductField {

    String message() default "Invalid Operating System and Version";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    String name();

    String version();

    ProductCategory category();

}
