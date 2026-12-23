package com.simplecalendarbot.simplebot.telegram;

import com.simplecalendarbot.simplebot.command.CommandRouter;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.game.GameService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.longpolling.BotSession;
import org.telegram.telegrambots.longpolling.interfaces.LongPollingUpdateConsumer;
import org.telegram.telegrambots.longpolling.starter.AfterBotRegistration;
import org.telegram.telegrambots.longpolling.starter.SpringLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.awt.image.BufferedImage;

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
    private final GameService game;
    private final ImageDownloader imageDownloader;

    public DateBot(@Value("${telegram.token}") String token,
                   TelegramClient telegramClient,
                   CommandRouter router,
                   TelegramReplySender sender,
                    GameService game,
                    ImageDownloader imageDownloader) {
        this.token = token;
        this.telegramClient = telegramClient;
        this.router = router;
        this.sender = sender;
        this.game = game;
        this.imageDownloader = imageDownloader;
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
            if (update.hasCallbackQuery()) {
                handleCallback(update.getCallbackQuery());
            } else if (update.hasMessage()) {
                handleMessage(update.getMessage());
            }
        } catch (RuntimeException e) {
            LOG.error("Ошибка при обработке обновления {}", update.getUpdateId(), e);
        }
    }

    private void handleMessage(Message message) {
        long chatId = message.getChatId();
        if (message.hasText()) {
            handleText(new IncomingMessage(chatId, message.getFrom().getId(), message.getText()));
        } else if (message.hasPhoto() || message.hasDocument()) {
            handleImage(chatId, message);
        } else {
            sender.send(chatId, Reply.text("Я понимаю только текст"));
        }
    }

    private void handleText(IncomingMessage incoming) {
        List<Reply> replies = incoming.text().startsWith("/")
                ? router.route(incoming)
                : game.onText(incoming.chatId(), incoming.text())
                        .orElseGet(() -> router.route(incoming));
        replies.forEach(reply -> sender.send(incoming.chatId(), reply));
    }

    private void handleImage(long chatId, Message message) {
        if (!game.isPlaying(chatId)) {
            sender.send(chatId, Reply.text("Я понимаю только текст"));
            return;
        }
        Optional<BufferedImage> image;
        try {
            image = imageDownloader.download(message);
        } catch (TelegramApiException | IOException e) {
            LOG.warn("Не удалось скачать картинку из чата {}", chatId, e);
            image = Optional.empty();
        }
        List<Reply> replies = image
                .flatMap(picture -> game.onImage(chatId, picture))
                .orElse(List.of(Reply.text("Не получилось открыть картинку. Пришлите JPG или PNG.")));
        replies.forEach(reply -> sender.send(chatId, reply));
    }

    private void handleCallback(CallbackQuery query) {
        try {
            // убирает «часики» на нажатой кнопке
            telegramClient.execute(AnswerCallbackQuery.builder()
                    .callbackQueryId(query.getId())
                    .build());
        } catch (TelegramApiException e) {
            LOG.warn("Не удалось ответить на нажатие кнопки", e);
        }
        // бот работает в личных чатах, где id чата совпадает с id пользователя
        long chatId = query.getFrom().getId();
        game.onButton(chatId, query.getData()).forEach(reply -> sender.send(chatId, reply));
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