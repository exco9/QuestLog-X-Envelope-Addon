package io.github.exco9.questlogenvelope.quest;

import com.google.gson.JsonObject;
import io.github.exco9.questlogenvelope.mail.PackageMail;
import net.minecraft.server.level.ServerPlayer;
import org.infernalstudios.questlog.core.quests.rewards.Reward;

public final class PackageReward extends Reward {
    private final PackageMail mail;

    public PackageReward(JsonObject definition) {
        super(definition);
        mail = new PackageMail(definition);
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
