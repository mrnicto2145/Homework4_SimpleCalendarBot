package com.simplecalendarbot.simplebot.complaint;

import com.simplecalendarbot.simplebot.calendar.WeekendWorkCalendar;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComplaintServiceTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Yekaterinburg");
    /** Пятница. */
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 18);

    private final Clock clock = Clock.fixed(TODAY.atStartOfDay(ZONE).toInstant(), ZONE);
    private final ComplaintService service = new ComplaintService(
            new InMemoryComplaintRepository(),
            new WeekendWorkCalendar(),
            new ComplaintProperties(10, 99_999),
            clock);

    @Test
    void showsFakeDeadlineUntilRevealed() {
        Complaint complaint = service.create(1, "Сосед сверлит");

        assertEquals(TODAY.plusDays(99_999), complaint.shownDeadline());
        assertEquals(99_999, service.daysLeft(complaint));
    }

    @Test
    void realDeadlineCountsWorkingDays() {
        Complaint complaint = service.create(1, "Сосед сверлит");

        // 10 рабочих дней от пятницы 18.12 без праздников — пятница 01.01
        assertEquals(LocalDate.of(2027, 1, 1), complaint.realDeadline());
    }

    @Test
    void revealShowsRealDeadline() {
        Complaint complaint = service.create(1, "Сосед сверлит");

        Complaint revealed = service.reveal(1, complaint.id()).orElseThrow();

        assertTrue(revealed.revealed());
        assertEquals(complaint.realDeadline(), service.list(1).get(0).shownDeadline());
    }

    @Test
    void cannotRevealSomeoneElsesComplaint() {
        Complaint complaint = service.create(1, "Сосед сверлит");

        assertTrue(service.reveal(2, complaint.id()).isEmpty());
        assertFalse(service.list(1).get(0).revealed());
    }

    @Test
    void rejectsBlankText() {
        assertThrows(ComplaintException.class, () -> service.create(1, "  "));
    }
}
