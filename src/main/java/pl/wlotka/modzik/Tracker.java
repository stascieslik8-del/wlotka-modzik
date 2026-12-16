package pl.wlotka.modzik;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Tracker {
    static String name = "";
    private static Vec3d lastPos;
    private static Object lastWorld;

    static void setName(String newName) {
        name = newName;
        lastPos = null;
    }

    private static AbstractClientPlayerEntity find(MinecraftClient client) {
        for (AbstractClientPlayerEntity p : client.world.getPlayers()) {
            if (p != client.player && p.getGameProfile().getName().equalsIgnoreCase(name)) return p;
        }
        return null;
    }

    static void tick(MinecraftClient client) {
        if (client.world != lastWorld) {
            lastWorld = client.world;
            lastPos = null;
        }
        if (client.world == null || client.player == null || name.isEmpty()) return;
        AbstractClientPlayerEntity target = find(client);
        if (target != null) lastPos = target.getPos();
    }

    static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null || name.isEmpty() || client.options.hudHidden) return;

        AbstractClientPlayerEntity target = find(client);
        Vec3d pos = target != null ? target.getLerpedPos(tickDelta) : lastPos;
        int width = context.getScaledWindowWidth();

        PlayerListEntry entry = null;
        if (client.getNetworkHandler() != null) {
            for (PlayerListEntry e : client.getNetworkHandler().getPlayerList()) {
                if (e.getProfile().getName().equalsIgnoreCase(name)) entry = e;
            }
        }

        int x = width / 2;
        String info;
        String arrow = "";
        int color = 0xFFFFFF;

        if (pos != null) {
            Vec3d me = client.player.getLerpedPos(tickDelta);
            double dx = pos.x - me.x;
            double dy = pos.y - me.y;
            double dz = pos.z - me.z;
            float targetYaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
            float rel = MathHelper.wrapDegrees(targetYaw - client.player.getYaw(tickDelta));

            x = width / 2 + (int) (MathHelper.clamp(rel / 90f, -1f, 1f) * (width / 2 - 60));
            if (Math.abs(rel) > 135) arrow = " \u2193 za toba";
            else if (rel > 15) arrow = " \u2192";
            else if (rel < -15) arrow = " \u2190";
            else arrow = " \u2191";

            info = Math.round(Math.sqrt(dx * dx + dy * dy + dz * dz)) + " m" + arrow;
            if (Math.abs(dy) > 3) info += (dy > 0 ? " (wyzej " : " (nizej ") + Math.round(Math.abs(dy)) + " m)";
            if (target == null) {
                info = "ostatnio: " + info;
                color = 0xAAAAAA;
            }
        } else {
            info = entry != null ? "poza zasiegiem" : "nie ma go na serwerze";
            color = 0xFF7777;
        }

        if (entry != null) PlayerSkinDrawer.draw(context, entry.getSkinTextures(), x - 12, 8, 24);
        context.drawCenteredTextWithShadow(client.textRenderer, name, x, 36, color);
        context.drawCenteredTextWithShadow(client.textRenderer, info, x, 46, color);
    }
}
