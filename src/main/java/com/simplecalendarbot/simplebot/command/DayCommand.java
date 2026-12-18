package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.calendar.DayType;
import com.simplecalendarbot.simplebot.calendar.WorkCalendar;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

/**
 * /day [дд.мм.гггг] — рабочий ли день.
 */
@Component
@Order(3)
public class DayCommand implements Command {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Locale RU = Locale.forLanguageTag("ru");

    private final WorkCalendar calendar;
    private final Clock clock;

    public DayCommand(WorkCalendar calendar, Clock clock) {
        this.calendar = calendar;
        this.clock = clock;
    }

    @Override
    public String name() {
        return "day";
    }

    @Override
    public String description() {
        return "Рабочий ли день: /day или /day 31.12.2026";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        LocalDate date;
        try {
            date = args.isBlank() ? LocalDate.now(clock) : LocalDate.parse(args.strip(), FORMAT);
        } catch (DateTimeParseException e) {
            return List.of(Reply.text("Не понял дату. Формат: /day 31.12.2026"));
        }
        DayType type = calendar.dayType(date);
        String weekday = date.getDayOfWeek().getDisplayName(TextStyle.FULL, RU);
        return List.of(Reply.text(date.format(FORMAT) + " (" + weekday + ") — " + type.getTitle()));
    }
}
