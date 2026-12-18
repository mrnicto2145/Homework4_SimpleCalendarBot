package com.simplecalendarbot.simplebot.reminder;

/**
 * Напоминание нельзя создать; сообщение показывается пользователю.
 */
public class ReminderException extends RuntimeException {

    public ReminderException(String message) {
        super(message);
    }
}
