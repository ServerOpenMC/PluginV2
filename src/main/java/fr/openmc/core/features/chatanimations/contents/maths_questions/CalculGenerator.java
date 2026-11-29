package fr.openmc.core.features.chatanimations.contents.maths_questions;

import fr.openmc.core.features.chatanimations.ChatAnimation;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import java.util.concurrent.ThreadLocalRandom;

public class CalculGenerator extends ChatAnimation {

    private final int number1;
    private final int number2;
    private final char operator;
    @Getter
    private final int result;

    public CalculGenerator() {
        this.number1 = ThreadLocalRandom.current().nextInt(1, 101);
        this.number2 = ThreadLocalRandom.current().nextInt(1, 101);

        char[] operators = {'+', '-', '*'};
        this.operator = operators[
                ThreadLocalRandom.current().nextInt(operators.length)
                ];

        this.result = calculate();
    }

    private int calculate() {
        return switch (operator) {
            case '+' -> number1 + number2;
            case '-' -> number1 - number2;
            case '*' -> number1 * number2;
            default -> throw new IllegalStateException("Unknown operator");
        };
    }

    public Component getQuestion() {
        return Component.text(number1 + " " + operator + " " + number2);
    }

    @Override
    public Component getName() {
        return Component.text("Calcul");
    }

    @Override
    public Component getAnnounceStart() {
        return Component.text("Soit le premier à résoudre le calcul !");
    }

    @Override
    public Component getDescriptionResult() {
        return Component.text("La réponse était " + result);
    }

    @Override
    public long getTimeBeforeEnd() {
        return 20 * 30;
    }

    @Override
    public double getChance() {
        return 1;
    }
}
