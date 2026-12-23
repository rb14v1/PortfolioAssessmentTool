package com.version1.pat.customer.documents;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.transaction.Transactional;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

@Repository
@Transactional
public interface DocumentRepository extends PagingAndSortingRepository<Document, Long> {
  @Query("select doc from Document doc join doc.customer cust where cust.id=:customerId")
  List<Document> getDocumentsForCustomer(Long customerId);
  
  @Query("from Document doc join doc.customer cust where cust.id=:customerId and doc.documentName=:documentName")
  Document getDocumentByDocumentNameForCustomer(Long customerId, String documentName);

  @Query("from Document doc join doc.customer cust where cust.id=:customerId and doc.id=:documentId")
  Optional<Document> getDocumentByIdForCustomer(Long customerId, Long documentId);

  @Query(value = "select doc.data_collection_date as dataCollectionDate " +
          "from documents doc where doc.customer_id=:customerId " +
          "and doc.data_collection_date is not null " +
          "order by doc.created_date desc limit 1", nativeQuery = true)
  Map<String, Date> getLatestDataCollectionDatesForCustomer(Long customerId);

  @Query(value = "select doc.server_utilization_start_date as serverUtilizationStartDate, " +
          "doc.server_utilization_end_date as serverUtilizationEndDate " +
          "from documents doc where doc.customer_id=:customerId " +
          "and doc.server_utilization_start_date is not null " +
          "and doc.server_utilization_end_date is not null " +
          "order by doc.created_date desc limit 1", nativeQuery = true)
  Map<String, Date> getLatestServerUtilizationDatesForCustomer(Long customerId);
}
