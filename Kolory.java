package pl.kolory;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public class Kolory implements ClientModInitializer {
    private boolean wasDown;

    @Override
    public void onInitializeClient() {
        Config.load();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean down = InputConstants.isKeyDown(mc.getWindow().getWindow(), GLFW.GLFW_KEY_7);
            if (down && !wasDown && mc.screen == null && mc.level != null) mc.setScreen(new MenuScreen());
            wasDown = down;
        });
    }
}
