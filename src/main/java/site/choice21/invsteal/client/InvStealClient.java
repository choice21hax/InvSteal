package site.choice21.invsteal.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import site.choice21.invsteal.client.gui.SnapshotScreen;
import site.choice21.invsteal.util.SnapshotManager;

@Environment(EnvType.CLIENT)
public class InvStealClient implements ClientModInitializer {

    private static KeyBinding saveKey;
    private static KeyBinding loadKey;

    @Override
    public void onInitializeClient() {
        saveKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.invsteal.save",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.invsteal.title"
        ));

        loadKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.invsteal.load",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.invsteal.title"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (saveKey.wasPressed()) {
                if (client.player != null) {
                    SnapshotManager.saveSnapshot(client.player.getInventory());
                }
            }

            while (loadKey.wasPressed()) {
                client.setScreen(new SnapshotScreen());
            }
        });
    }
}
