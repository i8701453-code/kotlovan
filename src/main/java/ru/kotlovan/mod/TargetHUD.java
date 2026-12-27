package ru.kotlovan.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.LiteralText;

public class TargetHUD {

    public static boolean enabled = true; // включён по умолчанию (можно выключить в меню)

    public static void render(MatrixStack matrices, float tickDelta) {
        if (!enabled) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;

        PlayerEntity target = null;
        double best = 8.0;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player || !p.isAlive()) continue;
            double d = mc.player.distanceTo(p);
            if (d < best) {
                best = d;
                target = p;
            }
        }
        if (target == null) return;

        int x = 10;
        int y = 10;
        String text = "Target: " + target.getEntityName() + "  HP: " + (int) target.getHealth();

        mc.textRenderer.drawWithShadow(matrices, text, x, y, 0xFFFFFFFF);

        // полоска HP
        int w = 80;
        int hp = (int) (target.getHealth() / target.getMaxHealth() * w);
        mc.textRenderer.drawWithShadow(matrices, "[" + "█".repeat(Math.max(0, hp / 8)) + "]", x, y + 12, 0xFFA855F7);
    }
}
