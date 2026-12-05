package io.github.exco9.questlogenvelope.quest;

import com.google.gson.JsonObject;
import io.github.exco9.questlogenvelope.mail.LetterMail;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.core.quests.rewards.Reward;

public final class LetterReward extends Reward {
    private final LetterMail mail;

    public LetterReward(JsonObject definition) {
        super(definition);
        mail = new LetterMail(definition);
    }

    @Override
    public void applyReward(ServerPlayer player) {
        try {
            mail.deliver(player);
        } finally {
            super.applyReward(player);
        }
    }
}
