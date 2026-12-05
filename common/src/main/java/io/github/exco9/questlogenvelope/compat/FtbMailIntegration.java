package io.github.exco9.questlogenvelope.compat;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.reward.RewardType;
import dev.ftb.mods.ftbquests.quest.reward.RewardTypes;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.quest.task.TaskType;
import dev.ftb.mods.ftbquests.quest.task.TaskTypes;
import io.github.exco9.questlogenvelope.QuestlogEnvelope;
import io.github.exco9.questlogenvelope.mail.LetterMail;
import io.github.exco9.questlogenvelope.mail.PackageMail;
import io.github.mortuusars.envelope.Envelope;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

final class FtbMailIntegration {
    private static RewardType letter;
    private static RewardType parcel;
    private static TaskType sent;
    private static TaskType received;

    private FtbMailIntegration() {}

    static void register() {
        letter = RewardTypes.register(QuestlogEnvelope.id("letter"), (id, quest) -> new MailReward(id, quest, false),
                () -> Icon.getIcon("minecraft:item/paper"));
        parcel = RewardTypes.register(QuestlogEnvelope.id("package"), (id, quest) -> new MailReward(id, quest, true),
                () -> Icon.getIcon("minecraft:item/bundle"));
        sent = TaskTypes.register(QuestlogEnvelope.id("mail_sent"), (id, quest) -> new MailTask(id, quest, false),
                () -> Icon.getIcon("minecraft:item/feather"));
        received = TaskTypes.register(QuestlogEnvelope.id("mail_received"), (id, quest) -> new MailTask(id, quest, true),
                () -> Icon.getIcon("minecraft:item/paper"));
    }

    static void sent(ServerPlayer player) {
        var file = ServerQuestFile.INSTANCE;
        if (file == null) return;
        file.getTeamData(player).ifPresent(team -> {
            for (Task task : file.getAllTasks()) {
                if (task instanceof MailTask mail && !mail.receivedTask) mail.progress(team);
            }
        });
    }

    static boolean received(ServerPlayer player, String target) {
        var file = ServerQuestFile.INSTANCE;
        if (file == null) return false;
        long id;
        try {
            id = Long.parseUnsignedLong(target, 16);
        } catch (NumberFormatException ignored) {
            return false;
        }
        if (!(file.getTask(id) instanceof MailTask mail) || !mail.receivedTask) return false;
        return file.getTeamData(player).map(mail::progress).orElse(false);
    }

    private static final class MailTask extends Task {
        private final boolean receivedTask;
        private long count = 1;

        MailTask(long id, Quest quest, boolean receivedTask) {
            super(id, quest);
            this.receivedTask = receivedTask;
        }

        boolean progress(TeamData team) {
            if (team.isCompleted(this) || !team.canStartTasks(getQuest()) || !checkTaskSequence(team)) {
                return false;
            }
            long before = team.getProgress(this);
            team.addProgress(this, 1);
            return team.getProgress(this) > before;
        }

        @Override public TaskType getType() { return receivedTask ? received : sent; }
        @Override public long getMaxProgress() { return count; }
        @Override public boolean checkOnLogin() { return false; }

        @Override
        public void fillConfigGroup(ConfigGroup config) {
            super.fillConfigGroup(config);
            config.addLong("count", count, value -> count = value, 1, 1, Long.MAX_VALUE);
        }

        @Override
        public void writeData(CompoundTag tag, HolderLookup.Provider registries) {
            super.writeData(tag, registries);
            tag.putLong("count", count);
        }

        @Override
        public void readData(CompoundTag tag, HolderLookup.Provider registries) {
            super.readData(tag, registries);
            count = Math.max(1, tag.getLong("count"));
        }

        @Override
        public void writeNetData(RegistryFriendlyByteBuf buffer) {
            super.writeNetData(buffer);
            buffer.writeVarLong(count);
        }

        @Override
        public void readNetData(RegistryFriendlyByteBuf buffer) {
            super.readNetData(buffer);
            count = buffer.readVarLong();
        }
    }

    private static final class MailReward extends Reward {
        private final boolean packageReward;
        private String definition = "{}";

        MailReward(long id, Quest quest, boolean packageReward) {
            super(id, quest);
            this.packageReward = packageReward;
        }

        @Override public RewardType getType() { return packageReward ? parcel : letter; }

        @Override
        public boolean claim(ServerPlayer player, boolean notify) {
            try {
                JsonObject json = JsonParser.parseString(definition).getAsJsonObject();
                if (packageReward) new PackageMail(json).deliver(player);
                else new LetterMail(json).deliver(player);
                return true;
            } catch (RuntimeException exception) {
                Envelope.LOGGER.error("Invalid FTB Quests mail reward {}", getCodeString(), exception);
                return false;
            }
        }

        @Override
        public void fillConfigGroup(ConfigGroup config) {
            super.fillConfigGroup(config);
            config.addString("mail", definition, value -> definition = value, "{}")
                    .setNameKey("questlog_envelope.ftb.mail_definition");
        }

        @Override
        public void writeData(CompoundTag tag, HolderLookup.Provider registries) {
            super.writeData(tag, registries);
            tag.putString("mail", definition);
        }

        @Override
        public void readData(CompoundTag tag, HolderLookup.Provider registries) {
            super.readData(tag, registries);
            definition = tag.contains("mail") ? tag.getString("mail") : "{}";
        }

        @Override
        public void writeNetData(RegistryFriendlyByteBuf buffer) {
            super.writeNetData(buffer);
            buffer.writeUtf(definition, 262144);
        }

        @Override
        public void readNetData(RegistryFriendlyByteBuf buffer) {
            super.readNetData(buffer);
            definition = buffer.readUtf(262144);
        }
    }
}
