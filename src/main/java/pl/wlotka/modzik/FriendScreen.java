package pl.wlotka.modzik;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class FriendScreen extends Screen {
    private TextFieldWidget field;

    public FriendScreen() {
        super(Text.literal("Wlotka modzik"));
    }

    @Override
    protected void init() {
        field = new TextFieldWidget(textRenderer, width / 2 - 100, 30, 140, 20, Text.literal("Nick"));
        field.setMaxLength(16);
        addDrawableChild(field);
        setInitialFocus(field);

        addDrawableChild(ButtonWidget.builder(Text.literal("Dodaj"), b -> addFriend())
                .dimensions(width / 2 + 45, 30, 55, 20).build());

        int y = 58;
        for (String name : Tracker.config.friends) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Usun: " + name), b -> {
                Tracker.remove(name);
                clearAndInit();
            }).dimensions(width / 2 - 100, y, 200, 20).build());
            y += 22;
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Widok: " + (Tracker.config.compact ? "maly" : "pelny")), b -> {
            Tracker.config.compact = !Tracker.config.compact;
            Tracker.config.save();
            clearAndInit();
        }).dimensions(width / 2 - 100, height - 52, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Ustaw pozycje"), b -> client.setScreen(new HudEditScreen()))
                .dimensions(width / 2 - 100, height - 30, 98, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(width / 2 + 2, height - 30, 98, 20).build());
    }

    private void addFriend() {
        Tracker.add(field.getText().trim());
        clearAndInit();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            addFriend();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer,
                "Znajomi: " + Tracker.config.friends.size() + "/" + Config.MAX_FRIENDS, width / 2, 14, 0xFFFFFF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
