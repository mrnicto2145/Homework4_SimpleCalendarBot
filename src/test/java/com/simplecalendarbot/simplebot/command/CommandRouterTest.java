package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommandRouterTest {

    /** Команда-заглушка: отвечает своими аргументами. */
    private record EchoArgsCommand(String name) implements Command {
        @Override
        public String description() {
            return "тест";
        }

        @Override
        public List<Reply> execute(IncomingMessage message, String args) {
            return List.of(Reply.text("args=" + args));
        }
    }

    private final CommandRouter router = new CommandRouter(List.of(new EchoArgsCommand("ping")));

    private String answer(String text) {
        return router.route(new IncomingMessage(1, 1, text)).get(0).getText();
    }

    @Test
    void passesArgumentsToCommand() {
        assertEquals("args=a b", answer("/ping a b"));
    }

    @Test
    void ignoresCaseAndBotName() {
        assertEquals("args=", answer("/PING@my_bot"));
    }

    @Test
    void reportsUnknownCommand() {
        assertEquals(CommandRouter.UNKNOWN_COMMAND, answer("/nope"));
    }

    @Test
    void reportsPlainText() {
        assertEquals(CommandRouter.NOT_A_COMMAND, answer("привет"));
    }

    @Test
    void rejectsDuplicateNames() {
        assertThrows(IllegalStateException.class, () -> new CommandRouter(
                List.of(new EchoArgsCommand("x"), new EchoArgsCommand("x"))));
    }
}
