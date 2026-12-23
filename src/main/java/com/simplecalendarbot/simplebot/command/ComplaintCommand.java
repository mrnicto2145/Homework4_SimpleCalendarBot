package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintException;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.game.GameService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;


import java.util.ArrayList;
import java.util.List;

/**
 * /complaint текст — подать жалобу.
 */
@Component
@Order(7)
public class ComplaintCommand implements Command {

    private final ComplaintService service;
    private final GameService game;

    public ComplaintCommand(ComplaintService service, GameService game) {
        this.service = service;
        this.game = game;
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
            List<Reply> replies = new ArrayList<>();
            replies.add(Reply.text("""
                    Жалоба №%d зарегистрирована.
                    Ожидаемый срок рассмотрения: %s (%s дн.)"""
                    .formatted(complaint.id(),
                            complaint.shownDeadline().format(DateFormats.DATE), days)));
            replies.addAll(game.start(message.chatId(), complaint.id()));
            return replies;
        } catch (ComplaintException e) {
            return List.of(Reply.text(e.getMessage()));
        }
    }
}
