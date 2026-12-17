package com.simplecalendarbot.simplebot.telegram;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.BotSession;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.AfterBotRegistration;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Telegram-бот: получает обновления через long polling и отвечает на них.
 */
@Component
public class DateBot implements SpringLongPollingBot, LongPollingSingleThreadUpdateConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(DateBot.class);

    private final String token;
    private final TelegramClient telegramClient;

    /**
     * Создаёт бота.
     *
     * @param token          токен бота
     * @param telegramClient клиент для отправки сообщений
     */
    public DateBot(@Value("${telegram.token}") String token, TelegramClient telegramClient) {
        this.token = token;
        this.telegramClient = telegramClient;
    }

    @Override
    public String getBotToken() {
        return token;
    }

    @Override
    public LongPollingUpdateConsumer getUpdatesConsumer() {
        return this;
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage()) {
            return;
        }
        Message message = update.getMessage();
        String answer = message.hasText()
                ? message.getText()
                : "Я понимаю только текст";
        send(message.getChatId(), answer);
    }

    private void send(long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(chatId)
                .text(text)
                .build();
        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            LOG.error("Не удалось отправить сообщение в чат {}", chatId, e);
        }
    }

    /**
     * Вызывается после успешной регистрации бота.
     *
     * @param session сессия long polling
     */
    @AfterBotRegistration
    public void afterRegistration(BotSession session) {
        LOG.info("Бот запущен: {}", session.isRunning());
    }
}
