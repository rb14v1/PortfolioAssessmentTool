package com.version1.pat.customer.portfolio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonView;
import com.version1.pat.boot.config.JacksonConfig;
import com.version1.pat.util.StringUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DtoList<T extends Dto> {

    @JsonView(JacksonConfig.Views.DETAIL.class)
    private Set<T> records = new HashSet<>();

    @JsonView(JacksonConfig.Views.SUMMARY.class)
    public Integer getCount() {
        return records.size();
    }

    @JsonView(JacksonConfig.Views.SUMMARY.class)
    public Integer getCompleteness() {
        Set<T> inScopeRecords = this.getInScopeRecords();
        int totalCompleteness = inScopeRecords.stream().mapToInt(dto -> {
            return dto.getDataCompletenessDerived() == null ? 0 : Integer.valueOf(dto.getDataCompletenessDerived());
        }).sum();
        if (totalCompleteness == 0)
            return 0;

        return (int) Math.round((double) totalCompleteness / inScopeRecords.size());
    }

    public void add(T dto) {
        this.records.add(dto);
    }

    @JsonIgnore
    public Set<T> getInScopeRecords() {
        return records.stream().filter(record -> {
            Boolean inScope = StringUtils.toBoolean(record.getInScope());
            return inScope != null ? inScope.booleanValue() : false;
        }).collect(Collectors.toSet());
    }
}
