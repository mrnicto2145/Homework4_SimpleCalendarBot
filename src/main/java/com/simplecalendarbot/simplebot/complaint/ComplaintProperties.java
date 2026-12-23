package com.simplecalendarbot.simplebot.complaint;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки жалоб.
 *
 * @param reviewWorkingDays настоящий срок рассмотрения в рабочих днях
 * @param fakeDays          «официальный» срок в календарных днях до прохождения проверки
 */
@ConfigurationProperties(prefix = "complaint")
public record ComplaintProperties(int reviewWorkingDays, int fakeDays) {
}
