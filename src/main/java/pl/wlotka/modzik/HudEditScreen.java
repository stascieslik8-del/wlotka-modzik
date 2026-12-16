package pl.wlotka.modzik;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    public HudEditScreen() {
        super(Text.literal("Pozycja"));
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Zapisz"), b -> close())
                .dimensions(width / 2 - 50, height / 2 + 10, 100, 20).build());
    }

    private void move(double mouseX, double mouseY) {
        Tracker.config.x = mouseX / width;
        Tracker.config.y = mouseY / height;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        move(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        move(mouseX, mouseY);
        return true;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // bez rozmycia, zeby bylo widac gre
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Kliknij lub przeciagnij, gdzie ma byc panel", width / 2, height / 2 - 10, 0xFFFFFF);

        int x = Tracker.panelX(width);
        int y = Tracker.panelY(height);
        int rows = Math.max(1, Tracker.config.friends.size());
        context.fill(x, y, x + Tracker.ROW_WIDTH, y + rows * Tracker.ROW_HEIGHT, 0x8000AA00);
        context.drawTextWithShadow(textRenderer, "Tutaj beda glowki", x + 5, y + 8, 0xFFFFFF);
    }

    @Override
    public void close() {
        Tracker.config.save();
        client.setScreen(new FriendScreen());
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
