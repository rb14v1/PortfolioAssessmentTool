package com.version1.pat.validation.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.constraints.Pattern;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static com.version1.pat.validation.ValidationConstants.INVALID_WHOLE_NUMBER_MESSAGE;
import static com.version1.pat.validation.ValidationConstants.WHOLE_NUMBER_PATTERN;
import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Pattern(regexp = WHOLE_NUMBER_PATTERN, message = INVALID_WHOLE_NUMBER_MESSAGE)
@Target({METHOD, FIELD, ANNOTATION_TYPE})
@Retention(RUNTIME)
@Constraint(validatedBy = {})
@Documented
public @interface WholeNumber {
    String message() default "" ;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
