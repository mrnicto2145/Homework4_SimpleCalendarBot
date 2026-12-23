package com.simplecalendarbot.simplebot.reminder;

import com.simplecalendarbot.simplebot.core.MessageSender;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Периодически отправляет созревшие напоминания.
 */
@Component
public class ReminderScheduler {

    private final ReminderService service;
    private final MessageSender sender;

    public ReminderScheduler(ReminderService service, MessageSender sender) {
        this.service = service;
        this.sender = sender;
    }

    /**
     * Раз в 30 секунд проверяет напоминания.
     */
    @Scheduled(fixedDelay = 30_000)
    public void sendDue() {
        for (Reminder reminder : service.takeDue()) {
            sender.send(reminder.chatId(), Reply.text("⏰ Напоминание: " + reminder.text()));
        }
    }
}
