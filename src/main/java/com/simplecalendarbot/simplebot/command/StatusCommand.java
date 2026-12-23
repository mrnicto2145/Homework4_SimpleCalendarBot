package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.complaint.Complaint;
import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.core.DateFormats;
import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * /status — мои жалобы и сроки.
 */
@Component
@Order(8)
public class StatusCommand implements Command {

    static final int PREVIEW_LENGTH = 40;

    private final ComplaintService service;

    public StatusCommand(ComplaintService service) {
        this.service = service;
    }

    @Override
    public String name() {
        return "status";
    }

    @Override
    public String description() {
        return "Статус моих жалоб";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        List<Complaint> complaints = service.list(message.chatId());
        if (complaints.isEmpty()) {
            return List.of(Reply.text("Жалоб нет. Подать: /complaint текст"));
        }
        String text = complaints.stream()
                .map(this::describe)
                .collect(Collectors.joining("\n\n"));
        return List.of(Reply.text(text));
    }

    private String describe(Complaint complaint) {
        String days = String.format(DateFormats.RU, "%,d", service.daysLeft(complaint));
        String mark = complaint.revealed() ? "✅" : "⏳";
        return "%s №%d от %s — «%s»%nСрок рассмотрения: %s (через %s дн.)".formatted(
                mark, complaint.id(), complaint.createdAt().format(DateFormats.DATE),
                preview(complaint.text()),
                complaint.shownDeadline().format(DateFormats.DATE), days);
    }

    private static String preview(String text) {
        String oneLine = text.replaceAll("\\s+", " ");
        return oneLine.length() <= PREVIEW_LENGTH
                ? oneLine
                : oneLine.substring(0, PREVIEW_LENGTH) + "…";
    }
}
