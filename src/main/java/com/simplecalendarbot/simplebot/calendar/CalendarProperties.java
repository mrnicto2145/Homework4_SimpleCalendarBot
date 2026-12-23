package com.simplecalendarbot.simplebot.calendar;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Настройки календаря из секции calendar в application.yml.
 *
 * @param baseUrl адрес сервиса
 * @param country код страны
 * @param timeout таймаут подключения и чтения
 */
@ConfigurationProperties(prefix = "calendar")
public record CalendarProperties(String baseUrl, String country, Duration timeout) {
}
