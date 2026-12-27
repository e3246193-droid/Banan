package dev.banana;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;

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
    }

    static void panel(DrawContext ctx, int x, int y, int w, int h) {
        ctx.fill(x, y, x + w, y + h, BROWN);
        ctx.fill(x, y, x + 3, y + h, YELLOW);
    }
}
