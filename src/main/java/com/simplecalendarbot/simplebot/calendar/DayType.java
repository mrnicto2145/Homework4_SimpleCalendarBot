package com.simplecalendarbot.simplebot.calendar;

/**
 * Тип дня в производственном календаре.
 */
public enum DayType {
    WORKING("рабочий день"),
    DAY_OFF("выходной"),
    SHORT("сокращённый рабочий день");

    private final String title;

    DayType(String title) {
        this.title = title;
    }

    /**
     * Разбирает код isdayoff.ru: 0 — рабочий, 1 — выходной, 2 — сокращённый,
     * 4 — рабочий (особый режим 2020 года).
     *
     * @param code символ из ответа сервиса
     * @return тип дня
     * @throws IllegalArgumentException если код неизвестен
     */
    public static DayType fromCode(char code) {
        return switch (code) {
            case '0', '4' -> WORKING;
            case '1' -> DAY_OFF;
            case '2' -> SHORT;
            default -> throw new IllegalArgumentException("Неизвестный код дня: " + code);
        };
    }

    public boolean isWorking() {
        return this != DAY_OFF;
    }

    public String getTitle() {
        return title;
    }
}
