package com.simplecalendarbot.simplebot.core;

/**
 * Inline-кнопка под сообщением.
 *
 * @param text         подпись кнопки
 * @param callbackData данные, которые придут боту при нажатии (не длиннее 64 байт)
 */
public record Button(String text, String callbackData) {
}
