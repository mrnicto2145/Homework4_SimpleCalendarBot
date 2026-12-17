package com.simplecalendarbot.simplebot.command;

import com.simplecalendarbot.simplebot.core.IncomingMessage;
import com.simplecalendarbot.simplebot.core.Reply;

import java.util.List;

/**
 * Команда бота вида /name аргументы.
 */
public interface Command {

    /**
     * @return имя команды без косой черты, в нижнем регистре
     */
    String name();

    /**
     * @return краткое описание для /help и меню Telegram
     */
    String description();

    /**
     * Выполняет команду.
     *
     * @param message исходное сообщение
     * @param args    текст после имени команды (может быть пустым)
     * @return ответы пользователю
     */
    List<Reply> execute(IncomingMessage message, String args);

    /**
     * @return true, если команду не нужно показывать в /help и меню
     */
    default boolean isHidden() {
        return false;
    }
}
