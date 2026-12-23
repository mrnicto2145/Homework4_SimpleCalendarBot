package com.simplecalendarbot.simplebot.game.question;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

/**
 * Вопросы из game/questions.yml.
 *
 * @param questions список вопросов
 */
@ConfigurationProperties(prefix = "quiz")
public record QuizProperties(List<Item> questions) {

    public QuizProperties {
        if (questions == null || questions.size() < 3) {
            throw new IllegalStateException("В game/questions.yml должно быть хотя бы 3 вопроса");
        }
        questions = List.copyOf(questions);
    }

    /**
     * Вопрос в том виде, в каком он записан в файле.
     *
     * @param text    текст
     * @param options варианты
     * @param correct индекс правильного варианта
     */
    public record Item(String text, List<String> options, int correct) {

        public Item {
            if (text == null || options == null || options.size() < 2
                    || correct < 0 || correct >= options.size()) {
                throw new IllegalStateException("Некорректный вопрос в questions.yml: " + text);
            }
        }
    }
}
