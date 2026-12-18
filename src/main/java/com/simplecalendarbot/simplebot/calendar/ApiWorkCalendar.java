package com.simplecalendarbot.simplebot.calendar;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Календарь на данных внешнего сервиса: кэширует год целиком,
 * при недоступности сервиса отвечает по запасному календарю.
 */
public class ApiWorkCalendar implements WorkCalendar {

    private static final Logger LOG = LoggerFactory.getLogger(ApiWorkCalendar.class);

    private final CalendarClient client;
    private final WorkCalendar fallback;
    private final Map<Integer, List<DayType>> cache = new ConcurrentHashMap<>();

    /**
     * @param client   источник данных
     * @param fallback календарь на случай ошибки источника
     */
    public ApiWorkCalendar(CalendarClient client, WorkCalendar fallback) {
        this.client = client;
        this.fallback = fallback;
    }

    @Override
    public DayType dayType(LocalDate date) {
        try {
            List<DayType> year = cache.computeIfAbsent(date.getYear(), client::fetchYear);
            return year.get(date.getDayOfYear() - 1);
        } catch (CalendarUnavailableException e) {
            LOG.warn("{} — используется запасной календарь", e.getMessage());
            return fallback.dayType(date);
        }
    }
}
