package ru.kotlovan.mod;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

public class WelcomeScreen extends Screen {

    private static final long ANIM_MS = 300;
    private long openTime;

    public WelcomeScreen() {
        super(new LiteralText("Flogi"));
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();

        int bw = 200, bh = 20;
        int cx = this.width / 2 - bw / 2;
        int y = this.height / 2 + 10;

        addButton(new ButtonWidget(cx, y, bw, bh,
                new LiteralText("Singleplayer"),
                b -> this.client.openScreen(new SelectWorldScreen(this))));

        addButton(new ButtonWidget(cx, y + 24, bw, bh,
                new LiteralText("Multiplayer"),
                b -> this.client.openScreen(new MultiplayerScreen(this))));

        addButton(new ButtonWidget(cx, y + 48, bw, bh,
                new LiteralText("ClickGUI"),
                b -> this.client.openScreen(new ClickGuiScreen())));

        addButton(new ButtonWidget(cx, y + 72, bw, bh,
                new LiteralText("Quit Game"),
                b -> this.client.scheduleStop()));
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float progress = Math.min(1f, (now - openTime) / (float) ANIM_MS);
        float eased = 1f - (float) Math.pow(1f - progress, 3);
        float alpha = eased;

        fill(matrices, 0, 0, this.width, this.height,
                ((int) (0xE0 * alpha)) << 24);

        matrices.push();
        matrices.translate(this.width / 2f, this.height / 2f - 60, 0);
        float scale = 2.0f;
        matrices.scale(scale, scale, 1f);
        matrices.translate(-this.width / 2f, -this.height / 2f, 0);
        int titleColor = ((int) (0xFF * alpha) << 24) | 0xFFFFFF;
        textRenderer.drawWithShadow(matrices, "FLOGI",
                this.width / 2f - textRenderer.getWidth("FLOGI") / 2f,
                this.height / 2f - 60, titleColor);
        matrices.pop();

        String sub = "1.16.5 · Fabric";
        int subColor = ((int) (0xAA * alpha) << 24) | 0xAAAAAA;
        textRenderer.drawWithShadow(matrices, sub,
                this.width / 2f - textRenderer.getWidth(sub) / 2f,
                this.height / 2f - 28, subColor);

        super.render(matrices, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
