package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.reminder.ReminderService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * /cancel номер — удалить напоминание.
 */
@Component
@Order(6)
public class CancelCommand implements Command {

    private final ReminderService service;

    public CancelCommand(ReminderService service) {
        this.service = service;
    }

    @Override
    public String name() {
        return "cancel";
    }

    @Override
    public String description() {
        return "Удалить напоминание: /cancel номер";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        long id;
        try {
            id = Long.parseLong(args.strip());
        } catch (NumberFormatException e) {
            return List.of(Reply.text("Укажите номер из /list, например: /cancel 3"));
        }
        return List.of(Reply.text(service.cancel(message.chatId(), id)
                ? "Напоминание №" + id + " удалено"
                : "Напоминания №" + id + " нет"));
    }
}
