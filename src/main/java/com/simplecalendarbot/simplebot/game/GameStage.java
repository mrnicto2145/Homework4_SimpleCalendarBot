package com.simplecalendarbot.simplebot.game;

/**
 * Этапы игры.
 */
public enum GameStage {
    /** Вопросы с кнопками. */
    QUIZ,
    /** Загадка про секрет. */
    RIDDLE,
    /** Ждём картинку. */
    AWAIT_IMAGE,
    /** Ждём ключ с картинки. */
    AWAIT_KEY
}
