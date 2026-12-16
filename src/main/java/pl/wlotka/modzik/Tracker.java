package pl.wlotka.modzik;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Map;

public class Tracker {
    static final int ROW_WIDTH = 170;
    static final int ROW_HEIGHT = 24;

    static final Config config = Config.load();
    private static final Map<String, Vec3d> lastPos = new HashMap<>();
    private static Object lastWorld;

    static void add(String name) {
        if (name.isEmpty() || config.friends.size() >= Config.MAX_FRIENDS) return;
        for (String f : config.friends) {
            if (f.equalsIgnoreCase(name)) return;
        }
        config.friends.add(name);
        config.save();
    }

    static void remove(String name) {
        config.friends.remove(name);
        lastPos.remove(name);
        config.save();
    }

    static int panelX(int screenWidth) {
        return MathHelper.clamp((int) Math.round(config.x * screenWidth), 0, Math.max(0, screenWidth - ROW_WIDTH));
    }

    static int panelY(int screenHeight) {
        int height = Math.max(1, config.friends.size()) * ROW_HEIGHT;
        return MathHelper.clamp((int) Math.round(config.y * screenHeight), 0, Math.max(0, screenHeight - height));
    }

    private static AbstractClientPlayerEntity find(MinecraftClient client, String name) {
        for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
            if (p != client.player && p.getGameProfile().getName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    static void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            lastPos.clear();
        }
        if (client.world == null || client.player == null) return;
        for (String name : config.friends) {
            AbstractClientPlayerEntity target = find(client, name);
            if (target != null) lastPos.put(name, target.getPos());
        }
    }

    static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || client.options.hudHidden) return;
        if (client.currentScreen instanceof HudEditScreen) return;

        int x = panelX(context.getScaledWindowWidth());
        int y = panelY(context.getScaledWindowHeight());

        for (String name : config.friends) {
            drawRow(client, context, name, x, y, tickDelta);
            y += ROW_HEIGHT;
        }
    }

    private static void drawRow(MinecraftClient client, DrawContext context, String name, int x, int y, float tickDelta) {
        AbstractClientPlayerEntity target = find(client, name);
        Vec3d pos = target != null ? target.getLerpedPos(tickDelta) : lastPos.get(name);

        PlayerListEntry entry = null;
        if (client.getNetworkHandler() != null) {
            for (PlayerListEntry e : client.getNetworkHandler().getPlayerList()) {
                if (e.getProfile().getName().equalsIgnoreCase(name)) entry = e;
            }
        }

        String info;
        int color = 0xFFFFFF;

        if (pos != null) {
            Vec3d me = client.player.getLerpedPos(tickDelta);
            double dx = pos.x - me.x;
            double dy = pos.y - me.y;
            double dz = pos.z - me.z;
            float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
            float rel = MathHelper.wrapDegrees(targetYaw - client.player.getYaw(tickDelta));

            String arrow;
            if (Math.abs(rel) > 135) arrow = "\u2193";
            else if (rel > 15) arrow = "\u2192";
            else if (rel < -15) arrow = "\u2190";
            else arrow = "\u2191";

            String meters = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " m";
            info = config.compact ? meters + " " + arrow : arrow + " " + meters;
            if (!config.compact && Math.abs(dy) > 3) info += (dy > 0 ? " (wyzej " : " (nizej ") + Math.round(Math.abs(dy)) + ")";
            if (target == null) {
                info = "ostatnio: " + info;
                color = 0xAAAAAA;
            }
        } else {
            info = entry != null ? "poza zasiegiem" : "nie ma go na serwerze";
            color = 0xFF7777;
        }

        if (config.compact) {
            String line = name + " \u2022 " + info;
            int textX = entry != null ? x + 23 : x + 5;
            int right = textX + client.textRenderer.getWidth(line) + 5;
            context.fill(x, y, right, y + ROW_HEIGHT - 2, 0x90000000);
            if (entry != null) PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x + 3, y + 3, 16);
            context.drawTextWithShadow(client.textRenderer, line, textX, y + 7, color);
            return;
        }

        context.fill(x, y, x + ROW_WIDTH, y + ROW_HEIGHT - 2, 0x80000000);
        if (entry != null) PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x + 3, y + 3, 16);
        context.drawTextWithShadow(client.textRenderer, name, x + 23, y + 2, color);
        context.drawTextWithShadow(client.textRenderer, info, x + 23, y + 12, color);
    }
}
