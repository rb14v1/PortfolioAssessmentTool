package com.version1.pat.customer.documents.validation;

import org.springframework.data.jpa.repository.JpaRepository;


public interface ValidationMessageRepository extends JpaRepository<ValidationMessage, Long> {
}