package com.simplecalendarbot.simplebot.game;

import com.simplecalendarbot.simplebot.calendar.WeekendWorkCalendar;
import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintProperties;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.complaint.InMemoryComplaintRepository;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.game.question.Question;
import com.simplecalendarbot.simplebot.game.riddle.SecretRiddle;
import com.simplecalendarbot.simplebot.game.secret.HiddenTextPainter;
import com.simplecalendarbot.simplebot.game.secret.KeyGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameServiceTest {

    private static final long CHAT = 42;
    private static final ZoneId ZONE = ZoneId.of("Asia/Yekaterinburg");

    private final Clock clock = Clock.fixed(
            LocalDate.of(2026, 12, 18).atStartOfDay(ZONE).toInstant(), ZONE);
    private final ComplaintService complaints = new ComplaintService(
            new InMemoryComplaintRepository(), new WeekendWorkCalendar(),
            new ComplaintProperties(10, 99_999), clock);
    private final GameProperties properties =
            new GameProperties(2, 3, 50, 3, 8, 6, "test-secret");
    private final KeyGenerator keyGenerator = new KeyGenerator("test-secret", 8);

    /** Всегда один и тот же вопрос, правильный ответ — 0. */
    private final GameService game = new GameService(
            excluded -> new Question(0, "2 + 2?", List.of("4", "5"), 0),
            new SecretRiddle(), keyGenerator, new HiddenTextPainter(6),
            complaints, properties, clock);

    @BeforeAll
    static void headless() {
        System.setProperty("java.awt.headless", "true");
    }

    private static boolean anyContains(List<Reply> replies, String fragment) {
        return replies.stream().anyMatch(reply -> reply.getText().contains(fragment));
    }

    @Test
    void fullGameRevealsRealDeadline() {
        Complaint complaint = complaints.create(CHAT, "Сосед сверлит");
        game.start(CHAT, complaint.id());

        game.onButton(CHAT, "g:1:0");
        assertTrue(anyContains(game.onButton(CHAT, "g:2:0"), "Кто я?"));
        assertTrue(anyContains(game.onText(CHAT, "Это секрет!").orElseThrow(), "картинку"));

        List<Reply> picture = game.onImage(CHAT, new BufferedImage(300, 200, BufferedImage.TYPE_INT_RGB))
                .orElseThrow();
        assertTrue(picture.get(0).hasDocument());

        String key = keyGenerator.generate(CHAT, clock.instant());
        assertTrue(anyContains(game.onText(CHAT, key.toLowerCase()).orElseThrow(), "Спасибо за игру"));
        assertTrue(complaints.list(CHAT).get(0).revealed());
        assertFalse(game.isPlaying(CHAT));
    }

    @Test
    void threeWrongAnswersEndTheGame() {
        Complaint complaint = complaints.create(CHAT, "Сосед сверлит");
        game.start(CHAT, complaint.id());

        game.onButton(CHAT, "g:1:1");
        game.onButton(CHAT, "g:2:1");
        assertTrue(anyContains(game.onButton(CHAT, "g:3:1"), "не достойны"));
        assertFalse(game.isPlaying(CHAT));
    }

    @Test
    void oldButtonsAreIgnored() {
        Complaint complaint = complaints.create(CHAT, "Сосед сверлит");
        game.start(CHAT, complaint.id());

        game.onButton(CHAT, "g:1:0");
        assertTrue(anyContains(game.onButton(CHAT, "g:1:0"), "неактуален"));
    }

    @Test
    void hintAfterThreeWrongKeys() {
        Complaint complaint = complaints.create(CHAT, "Сосед сверлит");
        game.start(CHAT, complaint.id());
        game.onButton(CHAT, "g:1:0");
        game.onButton(CHAT, "g:2:0");
        game.onText(CHAT, "секрет");
        game.onImage(CHAT, new BufferedImage(300, 200, BufferedImage.TYPE_INT_RGB));

        game.onText(CHAT, "AAAA");
        game.onText(CHAT, "BBBB");
        assertTrue(anyContains(game.onText(CHAT, "CCCC").orElseThrow(), "яркости"));
    }
}
