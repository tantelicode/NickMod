package dev.nick;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class NickMod implements ModInitializer {
    @Override
    public void onInitialize() {
        NickManager.load();
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> NickCommand.register(dispatcher));
    }
}
