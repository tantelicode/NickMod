package dev.nick.mixin;

import dev.nick.NickManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Player#getName feeds Entity#getDisplayName, which is what vanilla uses for the
 * nametag above heads, chat messages, join/leave and death messages. Applies to
 * ServerPlayer (integrated server) and the client-side player classes alike.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {
    @Inject(method = "getName", at = @At("HEAD"), cancellable = true)
    private void nick$overrideName(CallbackInfoReturnable<Component> cir) {
        String nick = NickManager.get(((Player) (Object) this).getUUID());
        if (nick != null) {
            cir.setReturnValue(Component.literal(nick));
        }
    }
}
