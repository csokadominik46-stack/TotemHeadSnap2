package com.example.totemheadsnap;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.minecraft.network.chat.Component;

public final class TotemHeadSnapClient implements ClientModInitializer {
    private static int popsRequired = 1;
    private static int popCount = 0;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommandManager.literal("totem")
                .then(ClientCommandManager.argument("count", IntegerArgumentType.integer(1, 100000))
                    .executes(context -> {
                        popsRequired = IntegerArgumentType.getInteger(context, "count");
                        popCount = 0;
                        if (context.getSource().getClient().player != null) {
                            context.getSource().getClient().player.displayClientMessage(
                                Component.literal("[TotemHeadSnap] Camera snap set to every " + popsRequired + " totem pop(s)."), false);
                        }
                        return 1;
                    }))
                .executes(context -> {
                    if (context.getSource().getClient().player != null) {
                        context.getSource().getClient().player.displayClientMessage(
                            Component.literal("[TotemHeadSnap] Current setting: every " + popsRequired + " pop(s). Usage: /totem <number>"), false);
                    }
                    return 1;
                }))
        );
    }

    public static void onTotemPop(net.minecraft.client.Minecraft client) {
        if (client.player == null) return;

        popCount++;
        if (popCount >= popsRequired) {
            // Minecraft pitch -90 means looking straight up.
            client.player.setXRot(-90.0F);
            popCount = 0;
        }
    }
}
