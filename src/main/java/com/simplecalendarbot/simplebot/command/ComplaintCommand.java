package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintException;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * /complaint текст — подать жалобу.
 */
@Component
@Order(7)
public class ComplaintCommand implements Command {

    private final ComplaintService service;

    public ComplaintCommand(ComplaintService service) {
        this.service = service;
    }

    @Override
    public String name() {
        return "complaint";
    }

    @Override
    public String description() {
        return "Подать жалобу";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        try {
            Complaint complaint = service.create(message.chatId(), args);
            String days = String.format(DateFormats.RU, "%,d", service.daysLeft(complaint));
            return List.of(Reply.text("""
                    Жалоба №%d зарегистрирована.
                    Ожидаемый срок рассмотрения: %s (%s дн.)
                    Следить за статусом: /status"""
                    .formatted(complaint.id(),
                            complaint.shownDeadline().format(DateFormats.DATE), days)));
        } catch (ComplaintException e) {
            return List.of(Reply.text(e.getMessage()));
        }
    }
}
