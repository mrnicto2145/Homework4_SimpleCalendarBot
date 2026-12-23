package com.simplecalendarbot.simplebot.telegram;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Конфигурация клиента Telegram Bot API.
 */
@Configuration
public class TelegramConfig {

    /**
     * Создаёт клиент, через который бот отправляет сообщения.
     *
     * @param token токен бота
     * @return клиент Telegram
     */
    @Bean
    public TelegramClient telegramClient(@Value("${telegram.token}") String token) {
        return new OkHttpTelegramClient(token);
    }
}
