package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Список доступных команд.
 */
@Component
@Order(2)
public class HelpCommand implements Command {

    private final CommandRouter router;

    /**
     * @param router маршрутизатор; {@code @Lazy} разрывает цикл
     *               «маршрутизатор знает команды — команда знает маршрутизатор»
     */
    public HelpCommand(@Lazy CommandRouter router) {
        this.router = router;
    }

    @Override
    public String name() {
        return "help";
    }

    @Override
    public String description() {
        return "Список команд";
    }

    @Override
    public List<Reply> execute(IncomingMessage message, String args) {
        String list = router.visibleCommands().stream()
                .map(command -> "/" + command.name() + " — " + command.description())
                .collect(Collectors.joining("\n"));
        return List.of(Reply.text("Доступные команды:\n" + list));
    }
}
