package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Находит команду по тексту сообщения и передаёт ей управление.
 */
@Component
public class CommandRouter {

    static final String UNKNOWN_COMMAND = "Неизвестная команда. Список команд: /help";
    static final String NOT_A_COMMAND = "Я понимаю только команды. Список команд: /help";

    private final Map<String, Command> commands = new LinkedHashMap<>();

    /**
     * Создаёт маршрутизатор. Spring передаёт сюда все бины, реализующие {@link Command}.
     *
     * @param commandList доступные команды
     */
    public CommandRouter(List<Command> commandList) {
        for (Command command : commandList) {
            if (commands.putIfAbsent(command.name(), command) != null) {
                throw new IllegalStateException("Команда /" + command.name() + " объявлена дважды");
            }
        }
    }

    /**
     * Обрабатывает сообщение.
     *
     * @param message входящее сообщение
     * @return ответы пользователю
     */
    public List<Reply> route(IncomingMessage message) {
        String text = message.text().strip();
        if (!text.startsWith("/")) {
            return List.of(Reply.text(NOT_A_COMMAND));
        }
        String[] parts = text.substring(1).split("\\s+", 2);
        String name = stripBotName(parts[0]).toLowerCase(Locale.ROOT);
        String args = parts.length > 1 ? parts[1] : "";

        Command command = commands.get(name);
        if (command == null) {
            return List.of(Reply.text(UNKNOWN_COMMAND));
        }
        return command.execute(message, args);
    }

    /**
     * @return команды, которые можно показывать пользователю
     */
    public List<Command> visibleCommands() {
        return commands.values().stream()
                .filter(command -> !command.isHidden())
                .toList();
    }

    /** В группах Telegram присылает команды вида /start@my_bot. */
    private static String stripBotName(String rawName) {
        int at = rawName.indexOf('@');
        return at >= 0 ? rawName.substring(0, at) : rawName;
    }
}
