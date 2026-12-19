package com.simplecalendarbot.simplebot.calendar;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApiWorkCalendarTest {

    /** Год 2026, где все дни рабочие, кроме 1 января. */
    private static List<DayType> yearWithNewYearOff() {
        List<DayType> days = new ArrayList<>(Collections.nCopies(365, DayType.WORKING));
        days.set(0, DayType.DAY_OFF);
        return days;
    }

    @Test
    void takesDataFromClientAndCachesYear() {
        AtomicInteger calls = new AtomicInteger();
        CalendarClient client = year -> {
            calls.incrementAndGet();
            return yearWithNewYearOff();
        };
        WorkCalendar calendar = new ApiWorkCalendar(client, new WeekendWorkCalendar());

        assertEquals(DayType.DAY_OFF, calendar.dayType(LocalDate.of(2026, 1, 1)));
        assertEquals(DayType.WORKING, calendar.dayType(LocalDate.of(2026, 1, 3)));
        assertEquals(1, calls.get());
    }

    @Test
    void fallsBackWhenServiceUnavailable() {
        CalendarClient broken = year -> {
            throw new CalendarUnavailableException("нет сети");
        };
        WorkCalendar calendar = new ApiWorkCalendar(broken, new WeekendWorkCalendar());

        // 3 января 2026 — суббота
        assertEquals(DayType.DAY_OFF, calendar.dayType(LocalDate.of(2026, 1, 3)));
    }

    @Test
    void addsWorkingDaysSkippingWeekend() {
        WorkCalendar calendar = new WeekendWorkCalendar();
        // пятница 2 января + 1 рабочий день = понедельник 5 января
        assertEquals(LocalDate.of(2026, 1, 5),
                calendar.plusWorkingDays(LocalDate.of(2026, 1, 2), 1));
    }

    @Test
    void rejectsErrorCodeInsteadOfYear() {
        assertThrows(CalendarUnavailableException.class,
                () -> IsDayOffClient.parseYear(2026, "100"));
    }
}
