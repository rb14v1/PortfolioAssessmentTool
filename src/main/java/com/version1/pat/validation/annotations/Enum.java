package com.version1.pat.validation.annotations;

import static java.lang.annotation.ElementType.ANNOTATION_TYPE;
import static java.lang.annotation.ElementType.CONSTRUCTOR;
import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.TYPE_USE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import com.version1.pat.validation.ValidationConstants;
import com.version1.pat.validation.annotations.impl.EnumValidator;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import javax.validation.Constraint;
import javax.validation.Payload;

@Target({METHOD, FIELD, ANNOTATION_TYPE})
@Retention(RUNTIME)
@Constraint(validatedBy = {EnumValidator.class})
@Documented
public @interface Enum {

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  public abstract Class<? extends java.lang.Enum<?>> enumClass();

  String message() default "Invalid Enum Value";

}
