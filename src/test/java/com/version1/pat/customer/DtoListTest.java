package com.version1.pat.customer;

import com.version1.pat.customer.portfolio.DtoList;
import com.version1.pat.customer.portfolio.application.ApplicationDto;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DtoListTest {

    @Test
    public void test_DataCompletenessCalculation() {
        assertCompleteness(0);
        assertCompleteness(0, new Object[]{null, true}); // treat nulls as zero
        assertCompleteness(8, null, true, 10, true, null, true, 20, true); // treat nulls as zero
        assertCompleteness(0, 0, true);
        assertCompleteness(0, 0, true, 0, true, 0, true);
        assertCompleteness(10, 10, true, 10, true);
        assertCompleteness(15, 20, true, 10, true);
        assertCompleteness(43, 20, true, 10, true, 100, true); // test round down
        assertCompleteness(36, 20, true, 10, true, 81, true, 73, true, 13, true, 17, true); // test round up

        assertCompleteness(100, 100, true, 0, false); // test out of scope records ignored
        assertCompleteness(50, 100, true, 0, true); // test same values but in scope
    }

    private void assertCompleteness(Integer expected, Object... dataCompletenessVals) {
        DtoList<ApplicationDto> list = new DtoList<>();
        for (var i = 0; i < dataCompletenessVals.length; i = i +2) {
            ApplicationDto dto = new ApplicationDto();
            Integer dataCompleteness = (Integer)dataCompletenessVals[i];
            Boolean inScope = (Boolean)dataCompletenessVals[i+1];
            dto.setInScope(inScope.toString());
            if(dataCompleteness != null)
                dto.setDataCompletenessDerived(dataCompleteness.toString());
            list.add(dto);
        }
        Integer averageCompleteness = list.getCompleteness();
        assertEquals(expected, averageCompleteness);
    }
}
