package com.simplecalendarbot.simplebot.game.question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;

/**
 * Вопрос с вариантами ответа.
 *
 * @param id           номер вопроса в банке
 * @param text         текст
 * @param options      варианты ответа
 * @param correctIndex индекс правильного варианта
 */
public record Question(int id, String text, List<String> options, int correctIndex) {

    public boolean isCorrect(int index) {
        return index == correctIndex;
    }

    /**
     * @return тот же вопрос с перемешанными вариантами
     */
    public Question shuffled(Random random) {
        List<Integer> order = new ArrayList<>(IntStream.range(0, options.size()).boxed().toList());
        Collections.shuffle(order, random);
        List<String> shuffledOptions = order.stream().map(options::get).toList();
        return new Question(id, text, shuffledOptions, order.indexOf(correctIndex));
    }
}
