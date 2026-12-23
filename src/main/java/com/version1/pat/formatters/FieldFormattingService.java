package com.version1.pat.formatters;

import com.version1.pat.customer.portfolio.Dto;
import com.version1.pat.formatters.impl.StringFieldFormatter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.List;

@Component
@Slf4j
public class FieldFormattingService {

    private List<? extends SingleFieldFormatter> singleFieldFormatters;
    private List<? extends MultiFieldFormatter> multiFieldFormatters;

    @Autowired
    public FieldFormattingService(List<? extends SingleFieldFormatter> singleFieldFormatters, List<? extends MultiFieldFormatter> multiFieldFormatters) {
        this.singleFieldFormatters = singleFieldFormatters;
        this.multiFieldFormatters = multiFieldFormatters;

        //String formatter should be first as it trims whitespace. This avoids needing to replicate or check for that in subsequent formatters
        this.singleFieldFormatters.sort(new Comparator<SingleFieldFormatter>() {
            @Override
            public int compare(SingleFieldFormatter f1, SingleFieldFormatter f2) {
                return f1 instanceof StringFieldFormatter ? -1 : 0;
            }
        });
    }

    public void format(Object dto) {
        long startTime = Calendar.getInstance().getTime().getTime();

        List<Field> fields = new ArrayList<>(List.of(dto.getClass().getDeclaredFields()));
        if (dto instanceof Dto)
            fields.addAll(List.of(Dto.class.getDeclaredFields()));

        fields.stream().forEach(field -> {
            singleFieldFormatters.stream().forEach(formatter -> formatter.format(field, dto));
        });
        multiFieldFormatters.stream().forEach(formatter -> formatter.format(dto));

        long endTime = Calendar.getInstance().getTime().getTime();
        log.info("Finished formatting in " + (endTime - startTime) + " milliseconds");
    }

}
