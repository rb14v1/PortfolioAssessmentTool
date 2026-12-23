package com.version1.pat.customer.changelog;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.version1.pat.customer.portfolio.EntityType;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.io.Serializable;
import java.time.LocalDateTime;

import static com.version1.pat.util.DateUtils.DATE_TIME_FORMAT;

@Getter
@Setter
@Embeddable
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeLogId implements Serializable {

    @Column(name = "entity_id")
    private Long entityId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type")
    private EntityType entityType;

    @Column(name = "created_date")
    @JsonFormat(pattern = DATE_TIME_FORMAT)
    private LocalDateTime createdDate;
}
