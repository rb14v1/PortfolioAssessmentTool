package com.version1.pat.customer.changelog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ChangeLogRepository extends JpaRepository<ChangeLog, ChangeLogId> {

    @Query("From ChangeLog c where c.customerId=:customerId and c.documentId=:documentId")
    List<ChangeLog> getDocumentChangeLog(Long customerId, Long documentId);
}
