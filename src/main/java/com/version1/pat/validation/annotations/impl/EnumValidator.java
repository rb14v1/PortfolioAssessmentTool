package com.version1.pat.validation.annotations.impl;

import com.version1.pat.validation.annotations.Enum;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.validation.ConstraintValidator;
import javax.validation.ConstraintValidatorContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class EnumValidator implements ConstraintValidator<Enum, CharSequence> {

  private List<String> acceptedValues;

  @Override
  public void initialize(final Enum constraintAnnotation) {
    acceptedValues = Stream.of(constraintAnnotation.enumClass().getEnumConstants())
        .map(anEnum -> anEnum.name())
        .collect(Collectors.toList());
  }

  @Override
  public boolean isValid(CharSequence charSequence,
      ConstraintValidatorContext constraintValidatorContext) {
    if (charSequence == null) {
      return true;
    }
    return acceptedValues.contains(charSequence.toString());
  }
}
