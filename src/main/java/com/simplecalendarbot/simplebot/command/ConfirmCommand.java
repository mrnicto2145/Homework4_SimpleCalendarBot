package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import com.simplecalendarbot.simplebot.game.GameService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * /confirm номер — пройти проверку жалобы заново. Не показывается в /help.
 */
@Component
public class ConfirmCommand implements Command {

    private final ComplaintService complaints;
    private final GameService game;

    public ConfirmCommand(ComplaintService complaints, GameService game) {
        this.complaints = complaints;
        this.game = game;
    }

    @Override
    public String name() {
        return "confirm";
    }

    @Override
    public String description() {
        return "Подтвердить жалобу";
    }

    @Override
    public boolean isHidden() {
        return true;
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        long id;
        try {
            id = Long.parseLong(args.strip());
        } catch (NumberFormatException e) {
            return List.of(Reply.text("Укажите номер жалобы: /confirm 1"));
        }
        Optional<Complaint> complaint = complaints.find(message.chatId(), id);
        if (complaint.isEmpty()) {
            return List.of(Reply.text("Жалобы №" + id + " нет"));
        }
        if (complaint.get().revealed()) {
            return List.of(Reply.text("Жалоба №" + id + " уже подтверждена"));
        }
        return game.start(message.chatId(), id);
    }
}
