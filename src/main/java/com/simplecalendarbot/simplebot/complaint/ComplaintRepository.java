package com.simplecalendarbot.simplebot.complaint;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Хранилище жалоб.
 */
public interface ComplaintRepository {

    /**
     * Сохраняет новую жалобу и присваивает ей номер.
     */
    Complaint add(long chatId, String text, LocalDate createdAt,
                  LocalDate fakeDeadline, LocalDate realDeadline);

    /**
     * @return жалобы чата по возрастанию номера
     */
    List<Complaint> findByChat(long chatId);

    /**
     * @return жалоба, если она есть и принадлежит чату
     */
    Optional<Complaint> findById(long chatId, long id);

    /**
     * Заменяет сохранённую жалобу с тем же номером.
     */
    void update(Complaint complaint);
}
