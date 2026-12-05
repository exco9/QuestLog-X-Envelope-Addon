package io.github.exco9.questlogenvelope.compat;

import io.github.exco9.questlogenvelope.mail.PendingQuestMailSavedData;
import io.github.exco9.questlogenvelope.quest.MailSentTracker;
import io.github.exco9.questlogenvelope.quest.QuestMailUnlocker;
import io.github.mortuusars.envelope.world.mail.address.Address;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class MailQuestEvents {
    // A mail task can auto-claim a reward while the same marker is being processed.
    private static final Set<PendingKey> APPLYING = new HashSet<>();

    private record PendingKey(UUID player, ResourceLocation marker) {}

    private static boolean questlog;
    private static boolean ftb;
    private static boolean ember;

    private MailQuestEvents() {}

    public static void register(boolean hasQuestlog, boolean hasFtb, boolean hasEmber) {
        questlog = hasQuestlog;
        ftb = hasFtb;
        ember = hasEmber;
        if (ftb) FtbMailIntegration.register();
        if (ember) EmberMailIntegration.register();
    }

    public static void sent(ServerPlayer player, Address recipient, ItemStack mail) {
        if (mail.isEmpty()) return;
        if (questlog) MailSentTracker.record(player, recipient, mail);
        if (ftb) FtbMailIntegration.sent(player);
        if (ember) EmberMailIntegration.sent(player);
    }

    public static boolean externalMarker(ResourceLocation marker) {
        return marker.getNamespace().equals("ftbquests") || marker.getNamespace().equals("embersquesting");
    }

    public static void applyPending(ServerPlayer player, ResourceLocation marker) {
        if (!externalMarker(marker)) {
            if (questlog) QuestMailUnlocker.applyPending(player, marker);
            return;
        }
        var key = new PendingKey(player.getUUID(), marker);
        if (!APPLYING.add(key)) return;
        try {
            var pending = PendingQuestMailSavedData.get(player.server.overworld());
            String name = player.getScoreboardName();
            while (pending.getCount(name, marker) > 0) {
                boolean progressed = switch (marker.getNamespace()) {
                    case "ftbquests" -> ftb && FtbMailIntegration.received(player, marker.getPath());
                    case "embersquesting" -> ember && EmberMailIntegration.received(player, marker);
                    default -> false;
                };
                if (!progressed) return;
                pending.consumeOne(name, marker);
            }
        } finally {
            APPLYING.remove(key);
        }
    }

    public static void tick(MinecraftServer server) {
        if ((!ftb && !ember) || server.getTickCount() % 20 != 0) return;
        var pending = PendingQuestMailSavedData.get(server.overworld());
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            for (ResourceLocation marker : pending.getQuestIds(player.getScoreboardName())) {
                if (externalMarker(marker)) applyPending(player, marker);
            }
        }
    }
}
