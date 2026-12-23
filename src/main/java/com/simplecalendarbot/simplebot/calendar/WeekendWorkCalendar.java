package com.simplecalendarbot.simplebot.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Простой календарь: выходные — суббота и воскресенье, праздники не учитываются.
 */
public class WeekendWorkCalendar implements WorkCalendar {

    @Override
    public DayType dayType(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY
                ? DayType.DAY_OFF
                : DayType.WORKING;
    }
}
