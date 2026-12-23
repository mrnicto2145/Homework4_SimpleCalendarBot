package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.reminder.Reminder;
import com.simplecalendarbot.simplebot.reminder.ReminderService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * /list — мои напоминания.
 */
@Component
@Order(5)
public class ListCommand implements Command {

    private final ReminderService service;

    public ListCommand(ReminderService service) {
        this.service = service;
    }

    @Override
    public String name() {
        return "list";
    }

    @Override
    public String description() {
        return "Мои напоминания";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        List<Reminder> reminders = service.list(message.chatId());
        if (reminders.isEmpty()) {
            return List.of(Reply.text("Напоминаний нет. Создать: /remind"));
        }
        String text = reminders.stream()
                .map(r -> "№" + r.id() + "  " + r.time().format(DateFormats.DATE_TIME) + " — " + r.text())
                .collect(Collectors.joining("\n"));
        return List.of(Reply.text("Ваши напоминания:\n" + text + "\n\nУдалить: /cancel номер"));
    }
}
