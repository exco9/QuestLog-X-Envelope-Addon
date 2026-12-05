package io.github.exco9.questlogenvelope.fabric;

import io.github.exco9.questlogenvelope.QuestlogEnvelope;
import io.github.exco9.questlogenvelope.compat.MailQuestEvents;
import net.fabricmc.loader.api.FabricLoader;
import io.github.exco9.questlogenvelope.network.fabric.FabricMagicCircleNetworking;
import net.fabricmc.api.ModInitializer;

public final class QuestlogEnvelopeFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        var mods = FabricLoader.getInstance();
        boolean questlog = mods.isModLoaded("questlog");
        if (questlog) QuestlogEnvelope.init();
        MailQuestEvents.register(questlog, mods.isModLoaded("ftbquests"), mods.isModLoaded("embersquesting"));
        FabricMagicCircleNetworking.register();
    }
}
