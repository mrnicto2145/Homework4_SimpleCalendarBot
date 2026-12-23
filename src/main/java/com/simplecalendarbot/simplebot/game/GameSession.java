package com.simplecalendarbot.simplebot.game;

import com.simplecalendarbot.simplebot.game.question.Question;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Прохождение игры одним игроком. Все переходы между этапами — только через методы.
 */
public class GameSession {

    /** Кириллические буквы, неотличимые от латинских: пользователь может ввести ключ в русской раскладке. */
    private static final Map<Character, Character> LOOKALIKES = Map.ofEntries(
            Map.entry('А', 'A'), Map.entry('В', 'B'), Map.entry('С', 'C'), Map.entry('Е', 'E'),
            Map.entry('Н', 'H'), Map.entry('К', 'K'), Map.entry('М', 'M'), Map.entry('Р', 'P'),
            Map.entry('Т', 'T'), Map.entry('Х', 'X'), Map.entry('У', 'Y'));

    private final long chatId;
    private final long complaintId;
    private final Set<Integer> askedQuestionIds = new HashSet<>();

    private GameStage stage = GameStage.QUIZ;
    private int attemptsLeft;
    private int solvedQuestions;
    private Question currentQuestion;
    private int questionNumber;
    private String key;
    private int wrongKeys;

    public GameSession(long chatId, long complaintId, int attempts) {
        this.chatId = chatId;
        this.complaintId = complaintId;
        this.attemptsLeft = attempts;
    }

    /** Задаёт новый вопрос; старые кнопки становятся неактуальными. */
    void ask(Question question) {
        currentQuestion = question;
        questionNumber++;
        askedQuestionIds.add(question.id());
    }

    /** @return true, если ответ пришёл на текущий вопрос, а не на старую кнопку */
    boolean isAwaitingAnswer(int number) {
        return stage == GameStage.QUIZ && currentQuestion != null && number == questionNumber;
    }

    /**
     * Засчитывает верный ответ. После последнего вопроса переходит к загадке.
     */
    void passQuestion(int totalQuestions, int attempts) {
        solvedQuestions++;
        attemptsLeft = attempts;
        currentQuestion = null;
        if (solvedQuestions >= totalQuestions) {
            stage = GameStage.RIDDLE;
        }
    }

    /** @return true, если попытки ещё остались */
    boolean failAttempt() {
        attemptsLeft--;
        return attemptsLeft > 0;
    }

    void passRiddle() {
        stage = GameStage.AWAIT_IMAGE;
    }

    void giveKey(String newKey) {
        key = newKey;
        stage = GameStage.AWAIT_KEY;
    }

    boolean keyMatches(String input) {
        StringBuilder normalized = new StringBuilder();
        for (char c : input.strip().toUpperCase(Locale.ROOT).toCharArray()) {
            if (!Character.isWhitespace(c)) {
                normalized.append(LOOKALIKES.getOrDefault(c, c));
            }
        }
        return key != null && key.contentEquals(normalized);
    }

    /** @return сколько всего неверных ключей введено */
    int registerWrongKey() {
        return ++wrongKeys;
    }

    public long chatId() {
        return chatId;
    }

    public long complaintId() {
        return complaintId;
    }

    public GameStage stage() {
        return stage;
    }

    public int attemptsLeft() {
        return attemptsLeft;
    }

    public int solvedQuestions() {
        return solvedQuestions;
    }

    public int questionNumber() {
        return questionNumber;
    }

    public Question currentQuestion() {
        return currentQuestion;
    }

    public Set<Integer> askedQuestionIds() {
        return Collections.unmodifiableSet(askedQuestionIds);
    }
}
