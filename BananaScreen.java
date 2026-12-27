package dev.banana;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import java.util.function.BooleanSupplier;

public class BananaScreen extends Screen {
    private static int tab = 0;
    private final long openTime = Util.getMeasuringTimeMs();
    private long tabTime = openTime;

    public BananaScreen() { super(Text.literal("Banana Visuals")); }

    @Override
    protected void init() {
        String[] names = {"Визуал", "HUD", "Косметика"};
        for (int i = 0; i < names.length; i++) {
            addDrawableChild(new Tab(width / 2 - 60 + i * 72, height / 2 - 87, names[i], i));
        }
        if (tab == 0) {
            card(0, "Круг при прыжке", () -> BananaClient.circles, () -> BananaClient.circles = !BananaClient.circles);
            card(1, "След", () -> BananaClient.trail, () -> BananaClient.trail = !BananaClient.trail);
            card(2, "Аура", () -> BananaClient.aura, () -> BananaClient.aura = !BananaClient.aura);
            card(3, "Прицел", () -> BananaClient.cross, () -> BananaClient.cross = !BananaClient.cross);
        } else if (tab == 1) {
            card(0, "Инфо-панель", () -> BananaClient.info, () -> BananaClient.info = !BananaClient.info);
            card(1, "Броня", () -> BananaClient.armor, () -> BananaClient.armor = !BananaClient.armor);
            card(2, "Панель цели", () -> BananaClient.target, () -> BananaClient.target = !BananaClient.target);
            card(3, "Клавиши", () -> BananaClient.keys, () -> BananaClient.keys = !BananaClient.keys);
            card(4, "Эффекты зелий", () -> BananaClient.potions, () -> BananaClient.potions = !BananaClient.potions);
            card(5, "Скорость", () -> BananaClient.speed, () -> BananaClient.speed = !BananaClient.speed);
        } else {
            card(0, "Крылья", () -> BananaClient.wings, () -> BananaClient.wings = !BananaClient.wings);
            card(1, "Корона", () -> BananaClient.crown, () -> BananaClient.crown = !BananaClient.crown);
            card(2, "Нимб", () -> BananaClient.halo, () -> BananaClient.halo = !BananaClient.halo);
            card(3, "Шляпа", () -> BananaClient.hat, () -> BananaClient.hat = !BananaClient.hat);
        }
    }

    private void card(int i, String name, BooleanSupplier get, Runnable flip) {
        addDrawableChild(new Card(width / 2 - 162 + (i % 2) * 165, height / 2 - 55 + (i / 2) * 30, i, name, get, flip));
    }

    // плавность: быстро в начале, мягко в конце
    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    private static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = (a >>> s) & 255, y = (b >>> s) & 255;
            r |= (int) (x + (y - x) * t) << s;
        }
        return r;
    }

    private abstract class Smooth extends ClickableWidget {
        protected float hover, state;
        private long last = Util.getMeasuringTimeMs();

        Smooth(int x, int y, int w, int h, String name) { super(x, y, w, h, Text.literal(name)); }

        protected void animate(boolean on) {
            long now = Util.getMeasuringTimeMs();
            float step = Math.min(1f, (now - last) / 80f);
            last = now;
            hover += ((isHovered() ? 1f : 0f) - hover) * step;
            state += ((on ? 1f : 0f) - state) * step;
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {
            appendDefaultNarrations(builder);
        }
    }

    private class Tab extends Smooth {
        private final int id;

        Tab(int x, int y, String name, int id) {
            super(x, y, 68, 16, name);
            this.id = id;
            state = tab == id ? 1f : 0f;
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            animate(tab == id);
            int color = mix(0xFF9A9280, BananaHud.YELLOW, Math.max(state, hover * 0.5f));
            ctx.drawCenteredTextWithShadow(textRenderer, getMessage(), getX() + width / 2, getY() + 4, color);
            int line = (int) (state * 40);
            ctx.fill(getX() + width / 2 - line / 2, getY() + 15, getX() + width / 2 + line / 2, getY() + 16, BananaHud.YELLOW);
        }

        @Override
        public void onClick(Click click, boolean doubled) {
            if (tab == id) return;
            tab = id;
            tabTime = Util.getMeasuringTimeMs();
            clearAndInit();
        }
    }

    private class Card extends Smooth {
        private final int index;
        private final BooleanSupplier get;
        private final Runnable flip;

        Card(int x, int y, int index, String name, BooleanSupplier get, Runnable flip) {
            super(x, y, 159, 26, name);
            this.index = index;
            this.get = get;
            this.flip = flip;
            state = get.getAsBoolean() ? 1f : 0f;
        }

        @Override
        protected void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            animate(get.getAsBoolean());
            float in = ease((Util.getMeasuringTimeMs() - tabTime - index * 40) / 250f);
            if (in <= 0f) return;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate((1f - in) * 30f, 0f);
            int x = getX(), y = getY();
            BananaHud.round(ctx, x, y, width, height, mix(mix(0xFF1E1A14, 0xFF2C261A, state), 0xFF3A3220, hover));
            ctx.drawTextWithShadow(textRenderer, getMessage(), x + 10, y + 9, mix(0xFF807868, BananaHud.WHITE, state));
            BananaHud.round(ctx, x + width - 32, y + 8, 22, 10, mix(0xFF4A4536, BananaHud.YELLOW, state));
            BananaHud.round(ctx, x + width - 31 + Math.round(state * 12), y + 9, 8, 8, mix(0xFFB0A890, 0xFF3B2A14, state));
            ctx.getMatrices().popMatrix();
        }

        @Override
        public void onClick(Click click, boolean doubled) {
            flip.run();
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float open = ease((Util.getMeasuringTimeMs() - openTime) / 220f);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(0f, (1f - open) * 40f);
        BananaHud.panel(ctx, width / 2 - 172, height / 2 - 96, 344, 190);
        ctx.drawTextWithShadow(textRenderer, "§lBANANA", width / 2 - 160, height / 2 - 83, BananaHud.YELLOW);
        ctx.fill(width / 2 - 162, height / 2 - 66, width / 2 + 162, height / 2 - 65, 0x40FFE135);
        super.render(ctx, mouseX, mouseY, delta);
        ctx.getMatrices().popMatrix();
    }

    @Override
    public boolean shouldPause() { return false; }
}
