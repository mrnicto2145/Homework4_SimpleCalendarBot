package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Приветствие.
 */
@Component
@Order(1)
public class StartCommand implements Command {

    @Override
    public String name() {
        return "start";
    }

    @Override
    public String description() {
        return "Начать работу с ботом";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        return List.of(Reply.text("""
                Привет! Я помогаю не забывать важные даты.
                Список команд: /help"""));
    }
}
