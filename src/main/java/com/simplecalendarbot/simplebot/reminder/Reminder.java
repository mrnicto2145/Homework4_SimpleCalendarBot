package com.simplecalendarbot.simplebot.reminder;

import java.time.LocalDateTime;

/**
 * Напоминание.
 *
 * @param id     номер напоминания
 * @param chatId чат, куда напомнить
 * @param time   когда напомнить (в часовом поясе бота)
 * @param text   текст
 */
public record Reminder(long id, long chatId, LocalDateTime time, String text) {
}
