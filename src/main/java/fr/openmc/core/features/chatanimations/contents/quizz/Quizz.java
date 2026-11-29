package fr.openmc.core.features.chatanimations.contents.quizz;

import fr.openmc.core.OMCRegistry;
import fr.openmc.core.features.chatanimations.ChatAnimation;
import fr.openmc.core.registry.loottable.CustomLootTable;
import fr.openmc.core.utils.text.messages.TranslationManager;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Locale;

public class Quizz extends ChatAnimation {

    private final Component question;
    @Getter
    private final List<String> answers;
    private final long time;

    public Quizz(Component question, String... answers) {
        this(question,
                Arrays.asList(answers),
                OMCRegistry.CUSTOM_LOOT_TABLES.QUIZZ,
                30L);
    }

    public Quizz(Component question, List<String> answers, CustomLootTable reward, long time) {
        this.question = question;
        this.answers = answers.stream()
                .map(answer -> answer.toLowerCase(Locale.ROOT).trim())
                .collect(Collectors.toList());
        this.reward = reward;
        this.time = time;
    }

    @Override
    public double getChance() {
        return 2;
    }

    @Override
    public Component getName() {
        return TranslationManager.translation("feature.chatanimations.quizz.name");
    }

    @Override
    public Component getAnnounceStart() {
        return TranslationManager.translation("feature.chatanimations.quizz.announce",
                question.color(NamedTextColor.GRAY),
                Component.text(time, NamedTextColor.GOLD));
    }

    @Override
    public Component getDescriptionResult() {
        return TranslationManager.translation("feature.chatanimations.quizz.result",
                Component.text(answers.getFirst(), NamedTextColor.YELLOW));
    }

    @Override
    public long getTimeBeforeEnd() {
        return time;
    }
}

