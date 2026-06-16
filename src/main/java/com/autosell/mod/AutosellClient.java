package com.autosell.mod;

import com.autosell.mod.config.AutosellConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class AutosellClient implements ClientModInitializer {

    public static KeyBinding toggleKey;
    private static boolean isRunning = false;
    private static State currentState = State.IDLE;
    private static int tickCounter = 0;
    private static int actionCooldown = 0;

    private enum State {
        IDLE, INTERACT_BLOCK, WAIT_GUI, FIND_RED_PANE, CLOSE_GUI, WAIT_BEFORE_SELL, EXECUTE_SELL
    }

    @Override
    public void onInitializeClient() {
        AutoConfig.register(AutosellConfig.class, JanksonConfigSerializer::new);

        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.autosell.toggle",
            InputUtil.Type.KEYSYM,
            GLFW.GLFW_KEY_K,
            "category.autosell"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(AutosellClient::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) return;

        if (toggleKey.wasPressed()) {
            isRunning = !isRunning;
            resetState();
            client.player.sendMessage(Text.literal("§6[AutoSell] " + 
                (isRunning ? "§aAKTIF" : "§cMATI")), false);
            return;
        }

        if (!isRunning) return;

        AutosellConfig config = AutosellConfig.get();

        if (actionCooldown > 0) {
            actionCooldown--;
            return;
        }

        tickCounter++;

        switch (currentState) {
            case INTERACT_BLOCK -> handleInteractBlock(client, config);
            case WAIT_GUI -> handleWaitGui(client, config);
            case FIND_RED_PANE -> handleFindRedPane(client, config);
            case CLOSE_GUI -> handleCloseGui(client, config);
            case WAIT_BEFORE_SELL -> handleWaitBeforeSell(client, config);
            case EXECUTE_SELL -> handleExecuteSell(client, config);
        }
    }

    private static void handleInteractBlock(MinecraftClient client, AutosellConfig config) {
        HitResult hit = client.crosshairTarget;
        if (hit == null || hit.getType() != HitResult.Type.BLOCK) {
            retryWithDelay(config.interactDelay);
            return;
        }

        BlockHitResult blockHit = (BlockHitResult) hit;
        client.interactionManager.interactBlock(client.player, Hand.MAIN_HAND, blockHit);

        currentState = State.WAIT_GUI;
        tickCounter = 0;
        actionCooldown = config.interactDelay;
    }

    private static void handleWaitGui(MinecraftClient client, AutosellConfig config) {
        if (client.currentScreen != null) {
            currentState = State.FIND_RED_PANE;
            tickCounter = 0;
        } else if (tickCounter > config.guiWaitTimeout) {
            retryWithDelay(10);
        }
    }

    private static void handleFindRedPane(MinecraftClient client, AutosellConfig config) {
        if (client.currentScreen == null) {
            retryWithDelay(5);
            return;
        }

        var handler = client.player.currentScreenHandler;
        for (int i = 0; i < handler.slots.size(); i++) {
            if (handler.slots.get(i).getStack().isOf(Items.RED_STAINED_GLASS_PANE)) {
                client.interactionManager.clickSlot(handler.syncId, i, 0, SlotActionType.PICKUP, client.player);
                client.player.sendMessage(Text.literal("§aRed Pane diambil!"), false);

                currentState = State.CLOSE_GUI;
                tickCounter = 0;
                actionCooldown = 3;
                return;
            }
        }

        if (tickCounter > 50) retryWithDelay(8);
    }

    private static void handleCloseGui(MinecraftClient client, AutosellConfig config) {
        if (config.autoCloseGui) client.player.closeHandledScreen();
        currentState = State.WAIT_BEFORE_SELL;
        tickCounter = 0;
        actionCooldown = 5;
    }

    private static void handleWaitBeforeSell(MinecraftClient client, AutosellConfig config) {
        if (tickCounter >= config.sellDelay) {
            currentState = State.EXECUTE_SELL;
            tickCounter = 0;
        }
    }

    private static void handleExecuteSell(MinecraftClient client, AutosellConfig config) {
        client.player.networkHandler.sendChatMessage("/sell all");
        currentState = State.INTERACT_BLOCK;
        tickCounter = 0;
        actionCooldown = config.interactDelay;
    }

    private static void retryWithDelay(int delay) {
        currentState = State.INTERACT_BLOCK;
        tickCounter = 0;
        actionCooldown = delay;
    }

    private static void resetState() {
        currentState = isRunning ? State.INTERACT_BLOCK : State.IDLE;
        tickCounter = 0;
        actionCooldown = 0;
    }
}