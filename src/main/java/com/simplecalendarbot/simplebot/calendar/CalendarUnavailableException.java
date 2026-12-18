package com.simplecalendarbot.simplebot.calendar;

/**
 * Данные календаря недоступны или некорректны.
 */
public class CalendarUnavailableException extends RuntimeException {

    public CalendarUnavailableException(String message) {
        super(message);
    }

    public CalendarUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
