package dev.banana;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class BananaClient implements ClientModInitializer {
    public static boolean info = true, armor = true, circles = true, trail = true;
    private boolean wasOnGround = true;

    @Override
    public void onInitializeClient() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("bananavisuals", "main"));
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bananavisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        HudElementRegistry.addLast(Identifier.of("bananavisuals", "hud"), BananaHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new BananaScreen());
            effects(client);
        });
    }

    private void effects(MinecraftClient client) {
        if (client.player == null || client.world == null || client.isPaused()) return;
        var p = client.player;
        var banana = new DustParticleEffect(0xFFE135, 1.0f);

        // круг при прыжке
        if (circles && wasOnGround && !p.isOnGround() && p.getVelocity().y > 0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2 * i / 40;
                client.world.addParticleClient(banana,
                        p.getX() + Math.cos(a) * 0.9, p.getY() + 0.05, p.getZ() + Math.sin(a) * 0.9, 0, 0, 0);
            }
        }
        // след за игроком
        if (trail && p.getVelocity().horizontalLengthSquared() > 0.005) {
            client.world.addParticleClient(banana, p.getX(), p.getY() + 0.15, p.getZ(), 0, 0, 0);
        }
        wasOnGround = p.isOnGround();
    }
}
