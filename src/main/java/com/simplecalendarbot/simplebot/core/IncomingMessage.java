package com.simplecalendarbot.simplebot.core;

/**
 * Входящее текстовое сообщение, не зависящее от мессенджера.
 *
 * @param chatId идентификатор чата для ответа
 * @param userId идентификатор отправителя
 * @param text   текст сообщения
 */
public record IncomingMessage(long chatId, long userId, String text) {
}
