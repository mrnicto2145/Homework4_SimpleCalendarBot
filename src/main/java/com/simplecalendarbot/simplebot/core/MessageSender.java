package com.simplecalendarbot.simplebot.core;

/**
 * Отправка сообщений по инициативе бота (не в ответ на команду).
 */
public interface MessageSender {

    /**
     * @param chatId идентификатор чата
     * @param reply  сообщение
     */
    void send(long chatId, Reply reply);
}
