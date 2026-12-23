package com.simplecalendarbot.simplebot.calendar;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.ZoneId;

/**
 * Собирает календарь: isdayoff.ru с кэшем и запасным вариантом.
 */
@Configuration
@EnableConfigurationProperties(CalendarProperties.class)
public class CalendarConfig {

    @Bean
    public WorkCalendar workCalendar(CalendarProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.timeout());
        requestFactory.setReadTimeout(properties.timeout());

        RestClient restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();

        CalendarClient client = new IsDayOffClient(restClient, properties.country());
        return new ApiWorkCalendar(client, new WeekendWorkCalendar());
    }

    /** Часы приложения: в тестах их можно подменить фиксированными. */
    @Bean
    public Clock clock(@Value("${bot.zone}") String zone) {
        return Clock.system(ZoneId.of(zone));
    }
}
