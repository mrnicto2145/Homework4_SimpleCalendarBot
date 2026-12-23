package com.simplecalendarbot.simplebot.calendar;

import java.time.LocalDate;

/**
 * Производственный календарь.
 */
public interface WorkCalendar {

    /**
     * @param date дата
     * @return тип дня
     */
    DayType dayType(LocalDate date);

    /**
     * Прибавляет к дате заданное число рабочих дней (сама дата не считается).
     *
     * @param start       начальная дата
     * @param workingDays сколько рабочих дней прибавить, не меньше 0
     * @return дата, на которую приходится последний из этих рабочих дней
     */
    default LocalDate plusWorkingDays(LocalDate start, int workingDays) {
        if (workingDays < 0) {
            throw new IllegalArgumentException("Число дней не может быть отрицательным");
        }
        LocalDate date = start;
        int counted = 0;
        while (counted < workingDays) {
            date = date.plusDays(1);
            if (dayType(date).isWorking()) {
                counted++;
            }
        }
        return date;
    }
}
