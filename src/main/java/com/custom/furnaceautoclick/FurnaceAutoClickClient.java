package com.custom.furnaceautoclick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FurnaceAutoClickClient implements ClientModInitializer {
    private final FurnaceAutoManager furnaceManager = new FurnaceAutoManager();
    private final AutoClickManager autoClickManager = new AutoClickManager();

    private boolean prevOpenGuiDown = false;
    private boolean prevToggleFurnaceDown = false;
    private boolean prevToggleAutoClickDown = false;

    @Override
    public void onInitializeClient() {
        ModConfig.get();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }

            handleHotkeys(client);
            furnaceManager.tick(client);
            autoClickManager.tick(client);
        });
    }

    private void handleHotkeys(MinecraftClient client) {
        ModConfig cfg = ModConfig.get();

        if (client.currentScreen instanceof ChatScreen || client.currentScreen instanceof ModConfigScreen) {
            prevOpenGuiDown = false;
            prevToggleFurnaceDown = false;
            prevToggleAutoClickDown = false;
            return;
        }

        boolean openGuiDown = isKeyDown(client, cfg.openGuiKey);
        if (openGuiDown && !prevOpenGuiDown && client.currentScreen == null) {
            client.setScreen(new ModConfigScreen());
        }
        prevOpenGuiDown = openGuiDown;

        boolean furnaceDown = isKeyDown(client, cfg.toggleFurnaceKey);
        if (furnaceDown && !prevToggleFurnaceDown) {
            cfg.furnaceEnabled = !cfg.furnaceEnabled;
            cfg.save();
            String msg = "§6[Lò Nung] " + (cfg.furnaceEnabled
                    ? "§aBẬT §7(" + cfg.furnaceMode.displayName + ")"
                    : "§cTẮT");
            client.player.sendMessage(Text.literal(msg), true);
        }
        prevToggleFurnaceDown = furnaceDown;

        boolean autoClickDown = isKeyDown(client, cfg.toggleAutoClickKey);
        if (autoClickDown && !prevToggleAutoClickDown) {
            cfg.autoClickEnabled = !cfg.autoClickEnabled;
            cfg.save();
            String msg = "§b[Auto Click] " + (cfg.autoClickEnabled ? "§aBẬT" : "§cTẮT");
            client.player.sendMessage(Text.literal(msg), true);
        }
        prevToggleAutoClickDown = autoClickDown;
    }

    private boolean isKeyDown(MinecraftClient client, int keyCode) {
        if (keyCode == GLFW.GLFW_KEY_UNKNOWN || keyCode < 0) {
            return false;
        }
        return InputUtil.isKeyPressed(client.getWindow(), keyCode);
    }
}
