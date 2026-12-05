package io.github.exco9.questlogenvelope.compat;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.tysontheember.embersquesting.quest.Task;
import dev.tysontheember.embersquesting.quest.tasks.ConditionedTask;
import dev.tysontheember.embersquesting.quest.Scope;
import dev.tysontheember.embersquesting.quest.Tasks;
import dev.tysontheember.embersquesting.quest.TaskType;
import dev.tysontheember.embersquesting.reward.Reward;
import dev.tysontheember.embersquesting.reward.RewardType;
import dev.tysontheember.embersquesting.reward.Rewards;
import dev.tysontheember.embersquesting.server.Owners;
import dev.tysontheember.embersquesting.server.QuestEvents;
import dev.tysontheember.embersquesting.server.ServerQuests;
import dev.tysontheember.embersquesting.server.TaskEdits;
import io.github.exco9.questlogenvelope.mail.LetterMail;
import io.github.exco9.questlogenvelope.mail.PackageMail;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

final class EmberMailIntegration {
    private static final Codec<JsonObject> MAIL_CODEC = Codec.PASSTHROUGH.comapFlatMap(
            input -> input.convert(JsonOps.INSTANCE).getValue() instanceof JsonObject object
                    ? DataResult.success(object) : DataResult.error(() -> "Expected a mail definition object"),
            object -> new Dynamic<>(JsonOps.INSTANCE, object));

    private static final Codec<Long> COUNT = Codec.LONG.validate(count -> count > 0
            ? DataResult.success(count) : DataResult.error(() -> "Count must be positive"));

    private EmberMailIntegration() {}

    static void register() {
        registerReward("letter", false);
        registerReward("package", true);
        Tasks.register("questlog_envelope:mail_sent",
                COUNT.optionalFieldOf("count", 1L).xmap(count -> new MailTask(null, count), MailTask::target));
        Tasks.register("questlog_envelope:mail_received",
                RecordCodecBuilder.<MailTask>mapCodec(instance -> instance.group(
                        ResourceLocation.CODEC.fieldOf("marker").forGetter(MailTask::marker),
                        COUNT.optionalFieldOf("count", 1L).forGetter(MailTask::target)
                ).apply(instance, MailTask::new)));
    }

    private static void registerReward(String name, boolean parcel) {
        Rewards.register("questlog_envelope:" + name, MAIL_CODEC.fieldOf("mail").xmap(
                json -> new MailReward(json, parcel), MailReward::definition));
    }

    private record MailReward(JsonObject definition, boolean parcel) implements Reward {
        @Override
        public RewardType<?> type() {
            return Rewards.type(parcel ? "questlog_envelope:package" : "questlog_envelope:letter");
        }

        @Override
        public void give(ServerPlayer player) {
            if (parcel) new PackageMail(definition).deliver(player);
            else new LetterMail(definition).deliver(player);
        }

        @Override
        public Component describe() {
            return Component.translatable(parcel ? "questlog_envelope.reward.package" : "questlog_envelope.reward.letter");
        }
    }

    private record MailTask(@Nullable ResourceLocation marker, long target) implements Task {
        @Override
        public TaskType<?> type() {
            return Tasks.type(marker == null ? "questlog_envelope:mail_sent" : "questlog_envelope:mail_received");
        }

        @Override
        public Set<Hook> hooks() {
            return Set.of();
        }

        @Override
        public Component describe() {
            return Component.translatable(marker == null ? "questlog_envelope.editor.type.mail_sent"
                    : "questlog_envelope.editor.type.mail_received");
        }
    }

    static void sent(ServerPlayer player) {
        progress(player, null);
    }

    static boolean received(ServerPlayer player, ResourceLocation marker) {
        return progress(player, marker);
    }

    private static boolean progress(ServerPlayer player, @Nullable ResourceLocation marker) {
        boolean advanced = false;
        var placer = new Owners.Placer(player.getUUID(), Owners.of(player, Scope.TEAM));
        for (var quest : ServerQuests.book().quests().values()) {
            for (int index = 0; index < quest.tasks().size(); index++) {
                Task task = quest.tasks().get(index);
                if (task instanceof ConditionedTask conditioned) {
                    if (!(conditioned.inner() instanceof MailTask) || !conditioned.test(player)) continue;
                    task = conditioned.inner();
                }
                if (task instanceof MailTask mail && Objects.equals(mail.marker(), marker)) {
                    var result = TaskEdits.write(player.server, placer, quest, index, TaskEdits.Op.ADD, 1, QuestEvents.Source.API);
                    advanced |= result.to() > result.from();
                }
            }
        }
        return advanced;
    }
}
