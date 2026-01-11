package ru.utmn.kopylov.sports.objects.dto;

import java.time.LocalDate;

public class DateStats {
    private LocalDate minDate;
    private LocalDate maxDate;
    private long nullDates;

    public DateStats() {}

    public DateStats(LocalDate minDate, LocalDate maxDate, long nullDates) {
        this.minDate = minDate;
        this.maxDate = maxDate;
        this.nullDates = nullDates;
    }

    public LocalDate getMinDate() {
        return minDate;
    }

    public void setMinDate(LocalDate minDate) {
        this.minDate = minDate;
    }

    public LocalDate getMaxDate() {
        return maxDate;
    }

    public void setMaxDate(LocalDate maxDate) {
        this.maxDate = maxDate;
    }

    public long getNullDates() {
        return nullDates;
    }

    public void setNullDates(long nullDates) {
        this.nullDates = nullDates;
    }
}
