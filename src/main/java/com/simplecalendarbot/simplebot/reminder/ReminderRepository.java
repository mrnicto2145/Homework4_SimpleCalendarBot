package com.simplecalendarbot.simplebot.reminder;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Хранилище напоминаний.
 */
public interface ReminderRepository {

    /**
     * Сохраняет новое напоминание и присваивает ему номер.
     *
     * @return сохранённое напоминание
     */
    Reminder add(long chatId, LocalDateTime time, String text);

    /**
     * @return напоминания чата, отсортированные по времени
     */
    List<Reminder> findByChat(long chatId);

    /**
     * Удаляет напоминание, если оно принадлежит чату.
     *
     * @return true, если удалено
     */
    boolean remove(long chatId, long id);

    /**
     * Забирает (удаляет и возвращает) напоминания, время которых наступило.
     *
     * @param now текущее время
     * @return созревшие напоминания
     */
    List<Reminder> takeDue(LocalDateTime now);
}
