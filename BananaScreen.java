package dev.banana;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import java.util.function.BooleanSupplier;

public class BananaScreen extends Screen {
    public BananaScreen() { super(Text.literal("Banana Visuals")); }

    @Override
    protected void init() {
        toggle(0, "Инфо-панель", () -> BananaClient.info, () -> BananaClient.info = !BananaClient.info);
        toggle(1, "Броня", () -> BananaClient.armor, () -> BananaClient.armor = !BananaClient.armor);
        toggle(2, "Круг при прыжке", () -> BananaClient.circles, () -> BananaClient.circles = !BananaClient.circles);
        toggle(3, "Банановый след", () -> BananaClient.trail, () -> BananaClient.trail = !BananaClient.trail);
    }

    private void toggle(int row, String name, BooleanSupplier get, Runnable flip) {
        addDrawableChild(ButtonWidget.builder(label(name, get), b -> {
            flip.run();
            b.setMessage(label(name, get));
        }).dimensions(width / 2 - 80, height / 2 - 40 + row * 24, 160, 20).build());
    }

    private Text label(String name, BooleanSupplier get) {
        return Text.literal(name + ": " + (get.getAsBoolean() ? "§eВКЛ" : "§7ВЫКЛ"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        BananaHud.panel(ctx, width / 2 - 100, height / 2 - 70, 200, 140);
        ctx.drawCenteredTextWithShadow(textRenderer, "BANANA VISUALS", width / 2, height / 2 - 60, BananaHud.YELLOW);
        super.render(ctx, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() { return false; }
}
