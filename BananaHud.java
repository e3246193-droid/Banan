package dev.banana;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.client.option.KeyBinding;

public class BananaHud {
    static final int YELLOW = 0xFFFFE135, BROWN = 0xE03B2A14, WHITE = 0xFFFFF8D6;

    public static void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;

        if (BananaClient.info) {
            panel(ctx, 6, 6, 130, 38);
            ctx.drawTextWithShadow(mc.textRenderer, "BANANA VISUALS", 14, 11, YELLOW);
            ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 14, 22, WHITE);
            String xyz = mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            ctx.drawTextWithShadow(mc.textRenderer, "XYZ: " + xyz, 14, 32, WHITE);
        }
        if (BananaClient.armor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            panel(ctx, 6, 50, 82, 22);
            for (int i = 0; i < slots.length; i++) {
                ctx.drawItem(mc.player.getEquippedStack(slots[i]), 11 + i * 19, 53);
            }
        }
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (BananaClient.cross) {
            int x = w / 2, y = h / 2;
            ctx.fill(x - 8, y, x - 3, y + 1, YELLOW);
            ctx.fill(x + 4, y, x + 9, y + 1, YELLOW);
            ctx.fill(x, y - 8, x + 1, y - 3, YELLOW);
            ctx.fill(x, y + 4, x + 1, y + 9, YELLOW);
        }
        if (BananaClient.target && mc.targetedEntity instanceof LivingEntity t) {
            int x = w / 2 + 16, y = h / 2 + 12;
            panel(ctx, x, y, 120, 32);
            ctx.drawTextWithShadow(mc.textRenderer, t.getName().getString(), x + 8, y + 5, WHITE);
            ctx.drawTextWithShadow(mc.textRenderer, "HP: " + Math.round(t.getHealth()), x + 8, y + 16, YELLOW);
            float part = Math.min(1f, t.getHealth() / t.getMaxHealth());
            ctx.fill(x + 8, y + 27, x + 8 + (int) (104 * part), y + 29, YELLOW);
        }
        if (BananaClient.keys) {
            int y = h - 70;
            key(ctx, mc, mc.options.forwardKey, "W", 28, y, 18);
            key(ctx, mc, mc.options.leftKey, "A", 8, y + 20, 18);
            key(ctx, mc, mc.options.backKey, "S", 28, y + 20, 18);
            key(ctx, mc, mc.options.rightKey, "D", 48, y + 20, 18);
            key(ctx, mc, mc.options.jumpKey, "___", 8, y + 40, 58);
        }
        if (BananaClient.potions) {
            int y = 6;
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int sec = e.getDuration() / 20;
                String time = e.isInfinite() ? "--:--" : String.format("%d:%02d", sec / 60, sec % 60);
                String text = e.getEffectType().value().getName().getString() + " " + time;
                panel(ctx, w - 136, y, 130, 14);
                ctx.drawTextWithShadow(mc.textRenderer, text, w - 128, y + 3, WHITE);
                y += 16;
            }
        }
        if (BananaClient.speed) {
            var v = mc.player.getVelocity();
            String text = String.format("%.1f bps", Math.sqrt(v.x * v.x + v.z * v.z) * 20);
            ctx.drawTextWithShadow(mc.textRenderer, text, 8, 78, YELLOW);
        }
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String name, int x, int y, int width) {
        ctx.fill(x, y, x + width, y + 18, k.isPressed() ? YELLOW : BROWN);
        ctx.drawCenteredTextWithShadow(mc.textRenderer, name, x + width / 2, y + 5, k.isPressed() ? 0xFF3B2A14 : WHITE);
    }

    static void panel(DrawContext ctx, int x, int y, int w, int h) {
        round(ctx, x - 1, y - 1, w + 2, h + 2, 0x66FFE135);
        round(ctx, x, y, w, h, 0xE6181410);
        ctx.fill(x + 2, y + 3, x + 4, y + h - 3, YELLOW);
    }

    // прямоугольник со скруглёнными углами
    static void round(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + 1, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        ctx.fill(x, y + 2, x + w, y + h - 2, color);
        ctx.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        ctx.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
