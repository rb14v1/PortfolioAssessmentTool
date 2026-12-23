package com.version1.pat.validation.annotations;

import javax.validation.Constraint;
import javax.validation.Payload;
import javax.validation.constraints.Pattern;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static com.version1.pat.validation.ValidationConstants.DATE_PATTERN;
import static com.version1.pat.validation.ValidationConstants.INVALID_DATE_MESSAGE;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Pattern(regexp = DATE_PATTERN, message = INVALID_DATE_MESSAGE)
@Target( { METHOD, FIELD})
@Retention(RUNTIME)
@Constraint(validatedBy = {})
@Documented
public @interface Date {
    String message() default "" ;
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
