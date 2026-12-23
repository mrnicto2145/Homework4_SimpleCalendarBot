package com.simplecalendarbot.simplebot.core;

import java.util.List;
import java.util.Objects;

/**
 * Ответ бота: текст и, при необходимости, кнопки (каждая на своей строке).
 */
public final class Reply {
    private final String text;
    private final List<Button> buttons;
    private final byte[] document;
    private final String documentName;

    private Reply(String text, List<Button> buttons, byte[] document, String documentName) {
        this.text = Objects.requireNonNull(text);
        this.buttons = List.copyOf(buttons);
        this.document = document == null ? null : document.clone();
        this.documentName = documentName;
    }

    /**
     * Создаёт текстовый ответ.
     *
     * @param text текст
     * @return ответ
     */
    public static Reply text(String text) {
        return new Reply(text, List.of(), null, null);
    }

    /**
     * Создаёт ответ с кнопками.
     *
     * @param text    текст
     * @param buttons кнопки
     * @return ответ
     */
    public static Reply withButtons(String text, List<Button> buttons) {
        return new Reply(text, buttons, null, null);
    }

    public static Reply document(String caption, byte[] content, String fileName) {
        return new Reply(caption, List.of(), Objects.requireNonNull(content),
                Objects.requireNonNull(fileName));
    }

    public boolean hasDocument() {
        return document != null;
    }

    public byte[] getDocument() {
        return document == null ? null : document.clone();
    }

    public String getDocumentName() {
        return documentName;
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
