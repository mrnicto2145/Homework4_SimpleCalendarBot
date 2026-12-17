package com.simplecalendarbot.simplebot.core;

import java.util.List;
import java.util.Objects;

/**
 * Ответ бота: текст и, при необходимости, кнопки (каждая на своей строке).
 */
public final class Reply {
    private final String text;
    private final List<Button> buttons;

    private Reply(String text, List<Button> buttons) {
        this.text = Objects.requireNonNull(text);
        this.buttons = List.copyOf(buttons);
    }

    /**
     * Создаёт текстовый ответ.
     *
     * @param text текст
     * @return ответ
     */
    public static Reply text(String text) {
        return new Reply(text, List.of());
    }

    /**
     * Создаёт ответ с кнопками.
     *
     * @param text    текст
     * @param buttons кнопки
     * @return ответ
     */
    public static Reply withButtons(String text, List<Button> buttons) {
        return new Reply(text, buttons);
    }

    public String getText() {
        return text;
    }

    public List<Button> getButtons() {
        return buttons;
    }

    public boolean hasButtons() {
        return !buttons.isEmpty();
    }
}
