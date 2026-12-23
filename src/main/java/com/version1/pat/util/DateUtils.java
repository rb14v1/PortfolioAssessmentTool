package com.version1.pat.util;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import com.version1.pat.validation.ValidationConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

@Slf4j
public abstract class DateUtils {

    public static final String DATE_FORMAT = "dd/MM/yyyy";
    public static final String DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm:ss";

    private static SimpleDateFormat sdf = new SimpleDateFormat(DATE_FORMAT);

    public static String dateToString(Date date) {
        String dateString = null;
        if (date != null) {
            try {
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                dateString = sdf.format(date);
            } catch (Exception e) {
                //ignore
            }
        }
        return dateString;
    }

    public static Date stringToDate(String dateString) {
        Date date = null;
        if (dateString != null) {
            try {
                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                date = sdf.parse(dateString);
            } catch (Exception e) {
                //ignore
            }
        }
        return date;
    }

    public static String getNormalisedDateString(String input) {
        String dateString = input;
        if (StringUtils.hasText(input) && !input.matches(ValidationConstants.DATE_PATTERN)) {
            for (DateTimeFormatter f : getSupportedDateTimeFormats()) {
                try {
                    LocalDate datetime = LocalDate.parse(input, f);
                    dateString = datetime.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    break;
                } catch (DateTimeParseException e) {
                    continue;
                }
            }
        }
        return dateString;
    }

    private static List<DateTimeFormatter> getSupportedDateTimeFormats() {
        List<DateTimeFormatter> formatterList = new ArrayList<>();
        // Date month year patterns
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("dd/MM/yyyy")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("dd-MM-yyyy")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("dd/MMM/yyyy")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("dd-MMM-yyyy")).toFormatter());

        // Year month date patterns
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("yyyy-MMM-dd")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("yyyy/MMM/dd")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("yyyy-MM-dd")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss")).toFormatter());
        formatterList.add(new DateTimeFormatterBuilder().parseLenient().parseCaseInsensitive()
            .append(DateTimeFormatter.ofPattern("yyyy/MM/dd")).toFormatter());

        return formatterList;
    }

    public static long calculateAgeInMonths(Date startDate, Date endDate) {
        return ChronoUnit.MONTHS.between(
            YearMonth.from(startDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate()),
            YearMonth.from(endDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate())
        );
    }

    public static long calculateAgeInMonths(Date endOfSupport) {
        return calculateAgeInMonths(new Date(), endOfSupport);
    }

}
