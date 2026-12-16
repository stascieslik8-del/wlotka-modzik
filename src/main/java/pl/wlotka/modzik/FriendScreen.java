package pl.wlotka.modzik;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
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
        field = new TextFieldWidget(textRenderer, width / 2 - 100, height / 2 - 10, 200, 20, Text.literal("Nick"));
        field.setMaxLength(16);
        field.setText(Tracker.name);
        addDrawableChild(field);
        setInitialFocus(field);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            Tracker.setName(field.getText().trim());
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "Wpisz nick znajomego i kliknij Enter", width / 2, height / 2 - 30, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, "Puste pole + Enter = wylacz", width / 2, height / 2 + 18, 0xAAAAAA);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
