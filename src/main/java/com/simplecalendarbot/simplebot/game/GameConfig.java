package com.simplecalendarbot.simplebot.game;

import com.simplecalendarbot.simplebot.complaint.ComplaintService;
import com.simplecalendarbot.simplebot.game.question.QuestionBank;
import com.simplecalendarbot.simplebot.game.riddle.SecretRiddle;
import com.simplecalendarbot.simplebot.game.secret.HiddenTextPainter;
import com.simplecalendarbot.simplebot.game.secret.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Собирает компоненты игры.
 */
@Configuration
public class GameConfig {

    @Bean
    public GameService gameService(QuestionBank questions, SecretRiddle riddle,
                                   ComplaintService complaints, GameProperties properties,
                                   Clock clock) {
        return new GameService(questions, riddle,
                new KeyGenerator(properties.keySecret(), properties.keyLength()),
                new HiddenTextPainter(properties.colorDelta()),
                complaints, properties, clock);
    }
}
