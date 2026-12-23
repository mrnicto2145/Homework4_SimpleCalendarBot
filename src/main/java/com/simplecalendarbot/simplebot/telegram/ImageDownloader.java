package com.simplecalendarbot.simplebot.telegram;

import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.objects.Document;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.photo.PhotoSize;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.Optional;

/**
 * Скачивает картинку из сообщения: фото или документ-изображение.
 */
@Component
public class ImageDownloader {

    static final long MAX_DOCUMENT_SIZE = 10L * 1024 * 1024;

    private final TelegramClient telegramClient;

    public ImageDownloader(TelegramClient telegramClient) {
        this.telegramClient = telegramClient;
    }

    /**
     * @return картинка или пусто, если в сообщении нет подходящего изображения
     *         или формат не поддерживается
     */
    public Optional<BufferedImage> download(Message message) throws TelegramApiException, IOException {
        Optional<String> fileId = imageFileId(message);
        if (fileId.isEmpty()) {
            return Optional.empty();
        }
        GetFile request = GetFile.builder().fileId(fileId.get()).build();
        File file = telegramClient.execute(request);
        try (InputStream in = telegramClient.downloadFileAsStream(file)) {
            return Optional.ofNullable(ImageIO.read(in));
        }
    }

    private static Optional<String> imageFileId(Message message) {
        if (message.hasPhoto()) {
            // Telegram присылает несколько размеров одного фото — берём самый большой
            return message.getPhoto().stream()
                    .max(Comparator.comparingInt(photo -> photo.getWidth() * photo.getHeight()))
                    .map(PhotoSize::getFileId);
        }
        if (message.hasDocument()) {
            Document document = message.getDocument();
            boolean isImage = document.getMimeType() != null
                    && document.getMimeType().startsWith("image/");
            boolean isSmall = document.getFileSize() == null
                    || document.getFileSize() <= MAX_DOCUMENT_SIZE;
            if (isImage && isSmall) {
                return Optional.of(document.getFileId());
            }
        }
        return Optional.empty();
    }
}
