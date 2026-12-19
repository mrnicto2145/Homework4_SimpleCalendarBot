package com.simplecalendarbot.simplebot.game.riddle;

import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

/**
 * Загадка про секрет.
 */
@Component
public class SecretRiddle {

    static final String TEXT = """
            Если я у тебя есть, ты хочешь мной поделиться.
            Как только ты мной поделишься, меня не станет.
            Кто я?""";

    private static final Set<String> ANSWERS = Set.of("секрет", "тайна");

    public String text() {
        return TEXT;
    }

    /**
     * Принимает ответ в любом регистре, с «ё», знаками препинания и лишними словами
     * («Это секрет!»).
     */
    public boolean isAnswer(String input) {
        String normalized = input.toLowerCase(Locale.ROOT)
                .replace('ё', 'е')
                .replaceAll("[^а-яa-z]+", " ")
                .strip();
        return Arrays.stream(normalized.split(" ")).anyMatch(ANSWERS::contains);
    }
}
