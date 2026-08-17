package sac.itsd.qpr.service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.Locale;

import org.springframework.stereotype.Service;

@Service
public class UtilityService {

    public String getPreviousQuarter() {

        LocalDate today = LocalDate.now();

        int currentMonth = today.getMonthValue();
        int currentYear = today.getYear();

        int currentQuarter = (currentMonth - 1) / 3 + 1;

        int prevQuarter = currentQuarter - 1;
        int yearOfPrevQuarter = currentYear;

        if (prevQuarter == 0) {
            prevQuarter = 4;
            yearOfPrevQuarter--;
        }

        int startMonthValue = (prevQuarter - 1) * 3 + 1;
        int endMonthValue = startMonthValue + 2;

        Month startMonth = Month.of(startMonthValue);
        Month endMonth = Month.of(endMonthValue);

        String start = startMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String end = endMonth.getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

        return (start + "-" + end + "-" + yearOfPrevQuarter).toUpperCase();
    }

    public LocalDate getPreviousQuarterStartDate() {

        LocalDate today = LocalDate.now();

        int month = today.getMonthValue();
        int year = today.getYear();

        int currentQuarter = (month - 1) / 3 + 1;

        int prevQuarter = currentQuarter - 1;
        int prevYear = year;

        if (prevQuarter == 0) {
            prevQuarter = 4;
            prevYear--;
        }

        int startMonth = (prevQuarter - 1) * 3 + 1;

        return LocalDate.of(prevYear, startMonth, 1);
    }

    public Long getPreviousQuarterNo() {

        LocalDate today = LocalDate.now();

        int currentQuarter = (today.getMonthValue() - 1) / 3 + 1;

        int previousQuarter = currentQuarter - 1;

        if (previousQuarter == 0) {
            previousQuarter = 4;
        }

        return Long.valueOf(previousQuarter);
    }

    public Long getPreviousQuarterYear() {

        LocalDate today = LocalDate.now();

        int month = today.getMonthValue();
        int year = today.getYear();

        int currentQuarter = (month - 1) / 3 + 1;

        return (currentQuarter == 1) ? Long.valueOf(year - 1) : Long.valueOf(year);
    }
}
