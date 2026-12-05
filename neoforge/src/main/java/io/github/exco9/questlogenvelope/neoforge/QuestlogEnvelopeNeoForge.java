package io.github.exco9.questlogenvelope.neoforge;

import io.github.exco9.questlogenvelope.QuestlogEnvelope;
import io.github.exco9.questlogenvelope.compat.MailQuestEvents;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

@Mod(QuestlogEnvelope.MOD_ID)
public final class QuestlogEnvelopeNeoForge {
    public QuestlogEnvelopeNeoForge() {
        var mods = ModList.get();
        boolean questlog = mods.isLoaded("questlog");
        if (questlog) QuestlogEnvelope.init();
        MailQuestEvents.register(questlog, mods.isLoaded("ftbquests"), mods.isLoaded("embersquesting"));
    }
}
