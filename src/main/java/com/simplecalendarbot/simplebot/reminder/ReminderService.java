package com.simplecalendarbot.simplebot.reminder;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Правила работы с напоминаниями.
 */
@Service
public class ReminderService {

    static final int MAX_PER_CHAT = 50;
    static final int MAX_TEXT_LENGTH = 500;

    private final ReminderRepository repository;
    private final Clock clock;

    public ReminderService(ReminderRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    /**
     * Создаёт напоминание.
     *
     * @throws ReminderException если время в прошлом, текст пустой или превышен лимит
     */
    public Reminder create(long chatId, LocalDateTime time, String text) {
        String trimmed = text.strip();
        if (trimmed.isEmpty()) {
            throw new ReminderException("Текст напоминания не может быть пустым");
        }
        if (trimmed.length() > MAX_TEXT_LENGTH) {
            throw new ReminderException("Текст длиннее " + MAX_TEXT_LENGTH + " символов");
        }
        if (!time.isAfter(LocalDateTime.now(clock))) {
            throw new ReminderException("Это время уже прошло");
        }
        if (repository.findByChat(chatId).size() >= MAX_PER_CHAT) {
            throw new ReminderException("Слишком много напоминаний, удалите лишние через /cancel");
        }
        return repository.add(chatId, time, trimmed);
    }

    public List<Reminder> list(long chatId) {
        return repository.findByChat(chatId);
    }

    public boolean cancel(long chatId, long id) {
        return repository.remove(chatId, id);
    }

    /**
     * @return напоминания, которые пора отправить (они удаляются из хранилища)
     */
    public List<Reminder> takeDue() {
        return repository.takeDue(LocalDateTime.now(clock));
    }
}
