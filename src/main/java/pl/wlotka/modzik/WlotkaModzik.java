package pl.wlotka.modzik;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class WlotkaModzik implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.wlotkamodzik.find", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_L, "category.wlotkamodzik"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new FriendScreen());
            }
            Tracker.tick(client);
        });

        HudRenderCallback.EVENT.register((context, counter) ->
                Tracker.render(context, counter.getTickDelta(false)));
    }
}
