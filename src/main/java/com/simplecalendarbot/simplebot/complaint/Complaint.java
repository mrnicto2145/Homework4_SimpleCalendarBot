package com.simplecalendarbot.simplebot.complaint;

import java.time.LocalDate;

/**
 * Жалоба. Неизменяемая: изменения создают новый объект.
 *
 * @param id           номер
 * @param chatId       чат автора
 * @param text         текст жалобы
 * @param createdAt    дата подачи
 * @param fakeDeadline срок, который показывается до прохождения проверки
 * @param realDeadline настоящий срок
 * @param revealed     пройдена ли проверка
 */
public record Complaint(long id, long chatId, String text, LocalDate createdAt,
                        LocalDate fakeDeadline, LocalDate realDeadline, boolean revealed) {

    /**
     * @return срок, который видит пользователь
     */
    public LocalDate shownDeadline() {
        return revealed ? realDeadline : fakeDeadline;
    }

    /**
     * @return та же жалоба с открытым настоящим сроком
     */
    public Complaint reveal() {
        return new Complaint(id, chatId, text, createdAt, fakeDeadline, realDeadline, true);
    }
}
