package com.simplecalendarbot.simplebot.game.question;

import java.util.Set;

/**
 * Источник вопросов для игры.
 */
@FunctionalInterface
public interface QuestionBank {

    /**
     * @param excludedIds вопросы, которые этому игроку уже задавали
     * @return очередной вопрос; если новые закончились — любой
     */
    Question next(Set<Integer> excludedIds);
}
