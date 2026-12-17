package com.simplecalendarbot.simplebot.telegram;

import com.simplecalendarbot.simplebot.command.CommandRouter;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.BotSession;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.AfterBotRegistration;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.List;

/**
 * Точка входа обновлений Telegram: переводит их в наши типы и передаёт логике.
 */
@Component
public class DateBot implements SpringLongPollingBot, LongPollingUpdateConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(DateBot.class);

    private final String token;
    private final TelegramClient telegramClient;
    private final CommandRouter router;
    private final TelegramReplySender sender;

    public DateBot(@Value("${telegram.token}") String token,
                   TelegramClient telegramClient,
                   CommandRouter router,
                   TelegramReplySender sender) {
        this.token = token;
        this.telegramClient = telegramClient;
        this.router = router;
        this.sender = sender;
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
    public void consume(List<Update> updates) {
        for (Update update : updates) {
            handleUpdate(update);
        }
    }

    private void handleUpdate(Update update) {
        try {
            if (update.hasMessage()) {
                handleMessage(update.getMessage());
            }
        } catch (RuntimeException e) {
            LOG.error("Ошибка при обработке обновления {}", update.getUpdateId(), e);
        }
    }

    private void handleMessage(Message message) {
        long chatId = message.getChatId();
        if (!message.hasText()) {
            sender.send(chatId, Reply.text("Я понимаю только текст"));
            return;
        }
        IncomingMessage incoming = new IncomingMessage(
                chatId, message.getFrom().getId(), message.getText());
        for (Reply reply : router.route(incoming)) {
            sender.send(chatId, reply);
        }
    }

    /**
     * После регистрации заполняет меню команд Telegram (кнопка «/» у поля ввода).
     *
     * @param session сессия long polling
     */
    @AfterBotRegistration
    public void afterRegistration(BotSession session) {
        List<BotCommand> menu = router.visibleCommands().stream()
                .<BotCommand>map(command -> BotCommand.builder()
                        .command(command.name())
                        .description(command.description())
                        .build())
                .toList();
        try {
            telegramClient.execute(SetMyCommands.builder().commands(menu).build());
        } catch (TelegramApiException e) {
            LOG.warn("Не удалось обновить меню команд", e);
        }
        LOG.info("Бот запущен: {}", session.isRunning());
    }
}