package com.simplecalendarbot.simplebot.game;

import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.core.Button;
import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.game.question.Question;
import com.simplecalendarbot.simplebot.game.question.QuestionBank;
import com.simplecalendarbot.simplebot.game.riddle.SecretRiddle;
import com.simplecalendarbot.simplebot.game.secret.HiddenTextPainter;
import com.simplecalendarbot.simplebot.game.secret.KeyGenerator;

import java.awt.image.BufferedImage;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

/**
 * Машина состояний игры: вопросы → загадка → картинка → ключ.
 */
public class GameService {

    static final String CALLBACK_PREFIX = "g:";
    static final String HINT = "Не то. Подсказка: иногда, чтобы увидеть секрет, нужно добавить яркости.";

    private final Map<Long, GameSession> sessions = new ConcurrentHashMap<>();

    private final QuestionBank questions;
    private final SecretRiddle riddle;
    private final KeyGenerator keyGenerator;
    private final HiddenTextPainter painter;
    private final ComplaintService complaints;
    private final GameProperties properties;
    private final Clock clock;

    public GameService(QuestionBank questions, SecretRiddle riddle, KeyGenerator keyGenerator,
                       HiddenTextPainter painter, ComplaintService complaints,
                       GameProperties properties, Clock clock) {
        this.questions = questions;
        this.riddle = riddle;
        this.keyGenerator = keyGenerator;
        this.painter = painter;
        this.complaints = complaints;
        this.properties = properties;
        this.clock = clock;
    }

    /**
     * Начинает игру заново (предыдущая игра в этом чате сбрасывается).
     */
    public List<Reply> start(long chatId, long complaintId) {
        GameSession session = new GameSession(chatId, complaintId, properties.attemptsPerQuestion());
        sessions.put(chatId, session);
        return List.of(
                Reply.text("Для подтверждения жалобы №%d проверим вашу сообразительность."
                        .formatted(complaintId)),
                ask(session));
    }

    public boolean isPlaying(long chatId) {
        return sessions.containsKey(chatId);
    }

    /**
     * Обрабатывает нажатие кнопки с ответом.
     */
    public List<Reply> onButton(long chatId, String data) {
        GameSession session = sessions.get(chatId);
        int[] answer = parseAnswer(data);
        if (session == null || answer == null || !session.isAwaitingAnswer(answer[0])) {
            return List.of(Reply.text("Этот вопрос уже неактуален."));
        }
        if (session.currentQuestion().isCorrect(answer[1])) {
            session.passQuestion(properties.quizQuestions(), properties.attemptsPerQuestion());
            if (session.stage() == GameStage.RIDDLE) {
                return List.of(Reply.text("Верно! А теперь вопрос посложнее."),
                        Reply.text(riddle.text()));
            }
            return List.of(Reply.text("Верно!"), ask(session));
        }
        if (!session.failAttempt()) {
            return fail(session);
        }
        return List.of(
                Reply.text("Неверно. Осталось попыток: " + session.attemptsLeft() + ". Другой вопрос:"),
                ask(session));
    }

    /**
     * Обрабатывает текст, если игрок сейчас в игре.
     *
     * @return ответы или пусто, если игры нет и текст должен обработать кто-то другой
     */
    public Optional<List<Reply>> onText(long chatId, String text) {
        GameSession session = sessions.get(chatId);
        if (session == null) {
            return Optional.empty();
        }
        return Optional.of(switch (session.stage()) {
            case QUIZ -> List.of(Reply.text("Выберите ответ кнопкой под вопросом."));
            case RIDDLE -> checkRiddle(session, text);
            case AWAIT_IMAGE -> List.of(Reply.text("Жду картинку."));
            case AWAIT_KEY -> checkKey(session, text);
        });
    }

    /**
     * Обрабатывает картинку, если игрок сейчас в игре.
     *
     * @return ответы или пусто, если игры нет
     */
    public Optional<List<Reply>> onImage(long chatId, BufferedImage image) {
        GameSession session = sessions.get(chatId);
        if (session == null) {
            return Optional.empty();
        }
        if (session.stage() != GameStage.AWAIT_IMAGE) {
            return Optional.of(List.of(Reply.text("Картинка сейчас не нужна.")));
        }
        String key = keyGenerator.generate(chatId, clock.instant());
        byte[] png = painter.paint(image, key);
        session.giveKey(key);
        return Optional.of(List.of(
                Reply.document("Я увидел твой секрет, а ты мой видишь?", png, "secret.png")));
    }

    private List<Reply> checkRiddle(GameSession session, String text) {
        if (riddle.isAnswer(text)) {
            session.passRiddle();
            return List.of(Reply.text("""
                    Верно. Секретом всегда хочется поделиться…
                    Поделитесь со мной: пришлите любую картинку."""));
        }
        if (!session.failAttempt()) {
            return fail(session);
        }
        return List.of(Reply.text("Не угадали. Осталось попыток: " + session.attemptsLeft()));
    }

    private List<Reply> checkKey(GameSession session, String text) {
        if (session.keyMatches(text)) {
            sessions.remove(session.chatId(), session);
            List<Reply> replies = new ArrayList<>();
            replies.add(Reply.text("Спасибо за игру! Было очень весело"));
            complaints.reveal(session.chatId(), session.complaintId())
                    .map(this::deadlineMessage)
                    .ifPresent(replies::add);
            return replies;
        }
        int wrong = session.registerWrongKey();
        if (wrong >= properties.maxKeyAttempts()) {
            return fail(session);
        }
        if (wrong == properties.hintAfterWrongKeys()) {
            return List.of(Reply.text(HINT));
        }
        return List.of(Reply.text("Не то."));
    }

    private Reply deadlineMessage(Complaint complaint) {
        return Reply.text("Жалоба №%d подтверждена. Срок рассмотрения: %s"
                .formatted(complaint.id(), complaint.shownDeadline().format(DateFormats.DATE)));
    }

    private List<Reply> fail(GameSession session) {
        sessions.remove(session.chatId(), session);
        return List.of(Reply.text("Пока вы не достойны, но можете попробовать ещё раз: /confirm "
                + session.complaintId()));
    }

    private Reply ask(GameSession session) {
        Question question = questions.next(session.askedQuestionIds());
        session.ask(question);
        List<Button> buttons = IntStream.range(0, question.options().size())
                .mapToObj(i -> new Button(question.options().get(i),
                        CALLBACK_PREFIX + session.questionNumber() + ":" + i))
                .toList();
        String text = "Вопрос %d из %d:%n%s".formatted(
                session.solvedQuestions() + 1, properties.quizQuestions(), question.text());
        return Reply.withButtons(text, buttons);
    }

    /** @return {номер вопроса, индекс ответа} или null, если данные не от наших кнопок */
    private static int[] parseAnswer(String data) {
        if (data == null || !data.startsWith(CALLBACK_PREFIX)) {
            return null;
        }
        String[] parts = data.substring(CALLBACK_PREFIX.length()).split(":");
        if (parts.length != 2) {
            return null;
        }
        try {
            return new int[] {Integer.parseInt(parts[0]), Integer.parseInt(parts[1])};
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
