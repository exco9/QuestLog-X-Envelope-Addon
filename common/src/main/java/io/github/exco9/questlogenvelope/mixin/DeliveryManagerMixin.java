package io.github.exco9.questlogenvelope.mixin;

import io.github.exco9.questlogenvelope.compat.MailQuestEvents;
import io.github.mortuusars.envelope.world.mail.delivery.PhysicalCourier;
import io.github.mortuusars.envelope.world.mail.delivery.DeliveryDraft;
import io.github.mortuusars.envelope.world.mail.delivery.DeliveryManager;
import io.github.mortuusars.envelope.world.mail.address.type.BlockAddress;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records only physical mailbox dispatches started with a pigeon. */
@Mixin(value = DeliveryManager.class, remap = false)
public abstract class DeliveryManagerMixin {
    @Inject(
            method = "start(Lio/github/mortuusars/envelope/world/mail/delivery/PhysicalCourier;Lio/github/mortuusars/envelope/world/mail/delivery/DeliveryDraft;)V",
            at = @At("RETURN"),
            remap = false
    )
    private void questlogEnvelope$recordPlayerMail(
            PhysicalCourier courier,
            DeliveryDraft draft,
            CallbackInfo ci
    ) {
        if (courier.getCourierOrigin().isService() || !(draft.getSender() instanceof BlockAddress)) {
            return;
        }

        draft.getOwner().ifPresent(owner -> {
            DeliveryManager manager = (DeliveryManager) (Object) this;
            ServerPlayer player = manager.getMailService()
                    .getLevel()
                    .getServer()
                    .getPlayerList()
                    .getPlayer(owner);
            if (player != null) {
                MailQuestEvents.sent(player, draft.getRecipient(), draft.getMail().copy());
            }
        });
    }
}
