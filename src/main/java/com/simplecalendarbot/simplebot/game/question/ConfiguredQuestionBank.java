package com.simplecalendarbot.simplebot.game.question;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

/**
 * Банк вопросов из настроек приложения.
 */
@Component
public class ConfiguredQuestionBank implements QuestionBank {

    private final List<Question> questions;
    private final Random random;

    @Autowired
    public ConfiguredQuestionBank(QuizProperties properties) {
        this(toQuestions(properties.questions()), new Random());
    }

    ConfiguredQuestionBank(List<Question> questions, Random random) {
        this.questions = List.copyOf(questions);
        this.random = random;
    }

    @Override
    public Question next(Set<Integer> excludedIds) {
        List<Question> fresh = questions.stream()
                .filter(question -> !excludedIds.contains(question.id()))
                .toList();
        List<Question> pool = fresh.isEmpty() ? questions : fresh;
        return pool.get(random.nextInt(pool.size())).shuffled(random);
    }

    private static List<Question> toQuestions(List<QuizProperties.Item> items) {
        return IntStream.range(0, items.size())
                .mapToObj(i -> new Question(i, items.get(i).text(),
                        items.get(i).options(), items.get(i).correct()))
                .toList();
    }
}
