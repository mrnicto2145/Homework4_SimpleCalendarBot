package com.simplecalendarbot.simplebot.reminder;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReminderServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Yekaterinburg");
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 18, 12, 0);

    private final Clock clock = Clock.fixed(NOW.atZone(ZONE).toInstant(), ZONE);
    private final ReminderService service = new ReminderService(new InMemoryReminderRepository(), clock);

    @Test
    void rejectsPastTime() {
        assertThrows(ReminderException.class,
                () -> service.create(1, NOW.minusMinutes(1), "поздно"));
    }

    @Test
    void rejectsBlankText() {
        assertThrows(ReminderException.class,
                () -> service.create(1, NOW.plusDays(1), "   "));
    }

    @Test
    void listsOnlyOwnRemindersSortedByTime() {
        service.create(1, NOW.plusDays(2), "второе");
        service.create(1, NOW.plusDays(1), "первое");
        service.create(2, NOW.plusDays(1), "чужое");

        assertEquals("первое", service.list(1).get(0).text());
        assertEquals(2, service.list(1).size());
    }

    @Test
    void cannotCancelSomeoneElsesReminder() {
        Reminder reminder = service.create(1, NOW.plusDays(1), "моё");

        assertFalse(service.cancel(2, reminder.id()));
        assertTrue(service.cancel(1, reminder.id()));
    }

    @Test
    void takesOnlyDueRemindersOnce() {
        InMemoryReminderRepository repository = new InMemoryReminderRepository();
        repository.add(1, NOW.minusMinutes(1), "пора");
        repository.add(1, NOW.plusHours(1), "рано");
        ReminderService fixed = new ReminderService(repository, clock);

        assertEquals(1, fixed.takeDue().size());
        assertEquals(0, fixed.takeDue().size());
        assertEquals(1, fixed.list(1).size());
    }
}
