package com.simplecalendarbot.simplebot.game.secret;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;

/**
 * Генерирует ключ из id чата и времени, подписанных секретной солью (HMAC-SHA256).
 * Алфавит без похожих символов: нет 0/O, 1/I/L, 5/S.
 */
public class KeyGenerator {

    static final String ALPHABET = "ABCDEFGHJKMNPQRTUVWXYZ2346789";
    private static final String ALGORITHM = "HmacSHA256";

    private final byte[] secret;
    private final int length;

    public KeyGenerator(String secret, int length) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("Не задан game.key-secret (переменная KEY_SECRET)");
        }
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.length = length;
    }

    /**
     * @param chatId чат игрока
     * @param time   момент генерации
     * @return ключ из {@code length} символов
     */
    public String generate(long chatId, Instant time) {
        byte[] hash;
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(new SecretKeySpec(secret, ALGORITHM));
            hash = mac.doFinal((chatId + ":" + time.toEpochMilli()).getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC недоступен", e);
        }
        StringBuilder key = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            key.append(ALPHABET.charAt((hash[i] & 0xFF) % ALPHABET.length()));
        }
        return key.toString();
    }
}
