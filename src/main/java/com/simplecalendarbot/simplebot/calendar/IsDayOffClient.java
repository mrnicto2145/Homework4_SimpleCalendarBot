package com.simplecalendarbot.simplebot.calendar;

import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

/**
 * Клиент сервиса isdayoff.ru.
 */
public class IsDayOffClient implements CalendarClient {

    private final RestClient restClient;
    private final String country;

    /**
     * @param restClient HTTP-клиент с базовым адресом сервиса
     * @param country    код страны (ru, by, kz, us, ...)
     */
    public IsDayOffClient(RestClient restClient, String country) {
        this.restClient = restClient;
        this.country = country;
    }

    @Override
    public List<DayType> fetchYear(int year) {
        String body;
        try {
            body = restClient.get()
                    .uri(builder -> builder.path("/api/getdata")
                            .queryParam("year", year)
                            .queryParam("cc", country)
                            .queryParam("pre", 1)
                            .build())
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException e) {
            throw new CalendarUnavailableException("Сервис календаря недоступен", e);
        }
        return parseYear(year, body);
    }

    /**
     * Разбирает ответ сервиса за год.
     * Коды ошибок сервиса (например, «100») отсекаются проверкой длины.
     */
    static List<DayType> parseYear(int year, String body) {
        if (body == null) {
            throw new CalendarUnavailableException("Пустой ответ календаря");
        }
        String data = body.strip();
        int expectedLength = Year.of(year).length();
        if (data.length() != expectedLength) {
            throw new CalendarUnavailableException("Неожиданный ответ календаря за " + year
                    + " год: длина " + data.length() + " вместо " + expectedLength);
        }
        List<DayType> days = new ArrayList<>(expectedLength);
        for (char code : data.toCharArray()) {
            try {
                days.add(DayType.fromCode(code));
            } catch (IllegalArgumentException e) {
                throw new CalendarUnavailableException("Некорректный ответ календаря", e);
            }
        }
        return List.copyOf(days);
    }
}
