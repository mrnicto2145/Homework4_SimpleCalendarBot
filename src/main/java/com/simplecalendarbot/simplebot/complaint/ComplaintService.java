package com.simplecalendarbot.simplebot.complaint;

import com.simplecalendarbot.simplebot.calendar.WorkCalendar;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Правила работы с жалобами.
 */
@Service
public class ComplaintService {

    static final int MAX_TEXT_LENGTH = 1000;
    static final int MAX_PER_CHAT = 20;

    private final ComplaintRepository repository;
    private final WorkCalendar calendar;
    private final ComplaintProperties properties;
    private final Clock clock;

    public ComplaintService(ComplaintRepository repository, WorkCalendar calendar,
                            ComplaintProperties properties, Clock clock) {
        this.repository = repository;
        this.calendar = calendar;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Регистрирует жалобу.
     *
     * @throws ComplaintException если текст пустой, слишком длинный или превышен лимит
     */
    public Complaint create(long chatId, String text) {
        String trimmed = text.strip();
        if (trimmed.isEmpty()) {
            throw new ComplaintException("Опишите, на что жалуетесь: /complaint текст");
        }
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new ComplaintException("Жалоба длиннее " + MAX_TEXT_LENGTH + " символов");
        }
        if (repository.findByChat(chatId).size() >= MAX_PER_CHAT) {
            throw new ComplaintException("Слишком много жалоб. Дождитесь рассмотрения предыдущих");
        }
        LocalDate today = LocalDate.now(clock);
        LocalDate fake = today.plusDays(properties.fakeDays());
        LocalDate real = calendar.plusWorkingDays(today, properties.reviewWorkingDays());
        return repository.add(chatId, trimmed, today, fake, real);
    }

    public List<Complaint> list(long chatId) {
        return repository.findByChat(chatId);
    }

    public Optional<Complaint> find(long chatId, long id) {
        return repository.findById(chatId, id);
    }

    /**
     * Открывает настоящий срок жалобы.
     *
     * @return обновлённая жалоба или пусто, если у чата такой жалобы нет
     */
    public Optional<Complaint> reveal(long chatId, long id) {
        return repository.findById(chatId, id).map(complaint -> {
            Complaint revealed = complaint.reveal();
            repository.update(revealed);
            return revealed;
        });
    }

    /**
     * @return сколько календарных дней осталось до показываемого срока
     */
    public long daysLeft(Complaint complaint) {
        return ChronoUnit.DAYS.between(LocalDate.now(clock), complaint.shownDeadline());
    }
}
