package com.simplecalendarbot.simplebot.reminder;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Напоминания в памяти. Теряются при перезапуске бота.
 */
@Repository
public class InMemoryReminderRepository implements ReminderRepository {

    private final Map<Long, Reminder> reminders = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Reminder add(long chatId, LocalDateTime time, String text) {
        Reminder reminder = new Reminder(nextId.getAndIncrement(), chatId, time, text);
        reminders.put(reminder.id(), reminder);
        return reminder;
    }

    @Override
    public List<Reminder> findByChat(long chatId) {
        return reminders.values().stream()
                .filter(reminder -> reminder.chatId() == chatId)
                .sorted(Comparator.comparing(Reminder::time))
                .toList();
    }

    @Override
    public boolean remove(long chatId, long id) {
        Reminder reminder = reminders.get(id);
        return reminder != null
                && reminder.chatId() == chatId
                && reminders.remove(id, reminder);
    }

    @Override
    public List<Reminder> takeDue(LocalDateTime now) {
        return reminders.values().stream()
                .filter(reminder -> !reminder.time().isAfter(now))
                .filter(reminder -> reminders.remove(reminder.id(), reminder))
                .sorted(Comparator.comparing(Reminder::time))
                .toList();
    }
}