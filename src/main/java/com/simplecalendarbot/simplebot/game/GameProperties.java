package com.simplecalendarbot.simplebot.game;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки игры.
 */
@ConfigurationProperties(prefix = "game")
public record GameProperties(int quizQuestions, int attemptsPerQuestion, int maxKeyAttempts,
                             int hintAfterWrongKeys, int keyLength, int colorDelta,
                             String keySecret) {

    public GameProperties {
        if (quizQuestions <= 0 || attemptsPerQuestion <= 0 || maxKeyAttempts <= 0
                || hintAfterWrongKeys <= 0 || keyLength <= 0 || colorDelta <= 0) {
            throw new IllegalStateException("Не заданы настройки game.* в application.yml");
        }
    }
}
