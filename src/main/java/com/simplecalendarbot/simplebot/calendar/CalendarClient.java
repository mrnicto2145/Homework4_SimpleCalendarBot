package com.simplecalendarbot.simplebot.calendar;

import java.util.List;

/**
 * Источник данных производственного календаря.
 */
public interface CalendarClient {

    /**
     * @param year год
     * @return типы всех дней года по порядку (индекс 0 — 1 января)
     * @throws CalendarUnavailableException если данные получить не удалось
     */
    List<DayType> fetchYear(int year);
}
