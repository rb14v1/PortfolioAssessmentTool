package com.version1.pat.customer.portfolio.entitycompleteness;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.portfolio.Entity;

import java.util.*;
import java.util.stream.Collectors;

public interface EntityCompleteness {
    default void calculateEntityCompleteness() {
        Entity entity = (Entity) this;
        if (entity.getInScope() != null && entity.getInScope()) {
            List<Integer> completenessList = getCompletenessList();
            int entityCompleteness = getAverageCompleteness(completenessList);
            entity.setDataCompletenessDerived(entityCompleteness);
        } else {
            entity.setDataCompletenessDerived(0);
        }
    }

    private List<Integer> getCompletenessList() {
        List<Integer> completenessList = Arrays.stream(getClass().getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(RequiredForCompleteness.class))
                .map(field -> {
                    field.setAccessible(true);
                    try {
                        Object value = field.get(this);
                        if (value == null) {
                            return 0;
                        } else if (value instanceof String) {
                            return ((String) value).isEmpty() ? 0 : 1;
                        } else {
                            return 1;
                        }
                    } catch (IllegalAccessException e) {
                        throw new ApiException(e.getLocalizedMessage());
                    }
                })
                .collect(Collectors.toList());
        return completenessList;
    }

    private int getAverageCompleteness(List<Integer> completenessList) {
        if (completenessList.isEmpty()) {
            return 100;
        } else {
            double completenessAvg =  completenessList.stream()
                    .mapToInt(Integer::intValue)
                    .average()
                    .orElse(Double.NaN);
            return  (completenessAvg == Double.NaN ? -1 : (int) (completenessAvg * 100));
        }
    }

}
