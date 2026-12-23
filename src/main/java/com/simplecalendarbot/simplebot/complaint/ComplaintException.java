package com.simplecalendarbot.simplebot.complaint;

/**
 * Жалобу нельзя принять; сообщение показывается пользователю.
 */
public class ComplaintException extends RuntimeException {

    public ComplaintException(String message) {
        super(message);
    }
}
