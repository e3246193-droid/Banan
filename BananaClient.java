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
    public static boolean info = true, armor = true, circles = true, trail = true,
            target = true, keys = true, potions = true, cross = true, speed = true,
            hat = true, aura = false,
            wings = false, crown = false, halo = false;
    private int ticks = 0;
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
        ticks++;
        // шляпа (видно от третьего лица, F5)
        if (hat && !client.options.getPerspective().isFirstPerson() && ticks % 2 == 0) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                client.world.addParticleClient(banana, p.getX() + Math.cos(a) * 0.5,
                        p.getY() + p.getHeight() + 0.15, p.getZ() + Math.sin(a) * 0.5, 0, 0, 0);
            }
        }
        // косметика из частиц (видно от третьего лица)
        if (!client.options.getPerspective().isFirstPerson() && ticks % 3 == 0) {
            double yaw = Math.toRadians(p.bodyYaw);
            double bx = Math.sin(yaw), bz = -Math.cos(yaw);   // назад
            double rx = -Math.cos(yaw), rz = -Math.sin(yaw);  // вправо
            if (wings) {
                var gold = new DustParticleEffect(0xFFB300, 0.6f);
                double flap = Math.sin(ticks * 0.2) * 0.15;
                for (int side = -1; side <= 1; side += 2) {
                    for (int i = 1; i <= 6; i++) {
                        double out = i * 0.17;
                        double top = 1.25 + Math.sin(i * 0.5) * 0.45;
                        for (double y = top; y > top - 0.7 + i * 0.07; y -= 0.14) {
                            double back = 0.25 + out * (0.2 + flap);
                            client.world.addParticleClient(gold, p.getX() + bx * back + rx * out * side,
                                    p.getY() + y, p.getZ() + bz * back + rz * out * side, 0, 0, 0);
                        }
                    }
                }
            }
            double head = p.getY() + p.getHeight();
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2 * i / 12;
                double cos = Math.cos(a), sin = Math.sin(a);
                if (crown) {
                    client.world.addParticleClient(banana, p.getX() + cos * 0.28, head + 0.05 + (i % 2) * 0.18,
                            p.getZ() + sin * 0.28, 0, 0, 0);
                }
                if (halo) {
                    client.world.addParticleClient(new DustParticleEffect(0xFFFFF0, 0.6f),
                            p.getX() + cos * 0.35, head + 0.45, p.getZ() + sin * 0.35, 0, 0, 0);
                }
            }
        }
        // аура вокруг игрока
        if (aura) {
            double a = ticks * 0.3;
            client.world.addParticleClient(banana, p.getX() + Math.cos(a), p.getY() + 1 + Math.sin(a * 0.5) * 0.6,
                    p.getZ() + Math.sin(a), 0, 0, 0);
        }
        wasOnGround = p.isOnGround();
    }
}
