package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.reminder.Reminder;
import com.simplecalendarbot.simplebot.reminder.ReminderException;
import com.simplecalendarbot.simplebot.reminder.ReminderService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * /remind дд.мм.гггг [чч:мм] текст
 */
@Component
@Order(4)
public class RemindCommand implements Command {

    static final LocalTime DEFAULT_TIME = LocalTime.of(9, 0);
    static final String USAGE = """
            Формат: /remind дд.мм.гггг [чч:мм] текст
            Например: /remind 25.12.2026 18:00 Купить подарки
            Без времени напомню в 9:00.""";

    /** Дата, необязательное время, затем текст (может быть многострочным). */
    private static final Pattern ARGS = Pattern.compile(
            "^(\\d{2}\\.\\d{2}\\.\\d{4})(?:\\s+(\\d{1,2}:\\d{2}))?\\s+(.+)$", Pattern.DOTALL);

    private final ReminderService service;

    public RemindCommand(ReminderService service) {
        this.service = service;
    }

    @Override
    public String name() {
        return "remind";
    }

    @Override
    public String description() {
        return "Создать напоминание";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        Matcher matcher = ARGS.matcher(args.strip());
        if (!matcher.matches()) {
            return List.of(Reply.text(USAGE));
        }
        LocalDateTime time;
        try {
            LocalDate date = LocalDate.parse(matcher.group(1), DateFormats.DATE);
            LocalTime clockTime = matcher.group(2) == null
                    ? DEFAULT_TIME
                    : LocalTime.parse(matcher.group(2), DateFormats.TIME);
            time = date.atTime(clockTime);
        } catch (DateTimeParseException e) {
            return List.of(Reply.text("Такой даты или времени не бывает.\n" + USAGE));
        }
        try {
            Reminder reminder = service.create(message.chatId(), time, matcher.group(3));
            return List.of(Reply.text("Напомню " + reminder.time().format(DateFormats.DATE_TIME)
                    + " (№" + reminder.id() + ")"));
        } catch (ReminderException e) {
            return List.of(Reply.text(e.getMessage()));
        }
    }
}