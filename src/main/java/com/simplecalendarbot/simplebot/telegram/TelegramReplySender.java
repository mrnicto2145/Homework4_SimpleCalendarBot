package com.simplecalendarbot.simplebot.telegram;

import com.simplecalendarbot.simplebot.core.Button;
import com.simplecalendarbot.simplebot.core.MessageSender;
import com.simplecalendarbot.simplebot.core.Reply;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.io.ByteArrayInputStream;
import java.util.List;

/**
 * Переводит {@link Reply} в методы Telegram Bot API и отправляет их.
 */
@Component
public class TelegramReplySender implements MessageSender {

    private static final Logger LOG = LoggerFactory.getLogger(TelegramReplySender.class);

    private final TelegramClient telegramClient;

    public TelegramReplySender(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    /**
     * Отправляет ответ в чат. Ошибки отправки пишутся в лог и не пробрасываются.
     *
     * @param chatId идентификатор чата
     * @param reply  ответ
     */
    @Override
    public void send(long chatId, Reply reply) {
        if (reply.hasDocument()) {
            sendDocument(chatId, reply);
            return;
        }
        SendMessage.SendMessageBuilder<?, ?> builder = SendMessage.builder()
                .chatId(chatId)
                .text(reply.getText());
        if (reply.hasButtons()) {
            builder.replyMarkup(toKeyboard(reply.getButtons()));
        }
        try {
            telegramClient.execute(builder.build());
        } catch (TelegramApiException e) {
            LOG.error("Не удалось отправить сообщение в чат {}", chatId, e);
        }
    }

    private void sendDocument(long chatId, Reply reply) {
        SendDocument document = SendDocument.builder()
                .chatId(chatId)
                .document(new InputFile(new ByteArrayInputStream(reply.getDocument()),
                        reply.getDocumentName()))
                .caption(reply.getText())
                .build();
        try {
            telegramClient.execute(document);
        } catch (TelegramApiException e) {
            LOG.error("Не удалось отправить документ в чат {}", chatId, e);
        }
    }

    private static InlineKeyboardMarkup toKeyboard(List<Button> buttons) {
        List<InlineKeyboardRow> rows = buttons.stream()
                .map(button -> {
                    InlineKeyboardRow row = new InlineKeyboardRow();
                    row.add(InlineKeyboardButton.builder()
                            .text(button.text())
                            .callbackData(button.callbackData())
                            .build());
                    return row;
                })
                .toList();
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }
}
