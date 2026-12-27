package ru.kotlovan.mod;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

public class ClickGuiScreen extends Screen {

    private static final String[] CATS = {"Movement", "Combat", "Player", "Render", "Misc"};
    private static final int[] CAT_COLOR = {0xFF3B82F6, 0xFFEF4444, 0xFF10B981, 0xFFA855F7, 0xFFF59E0B};

    private final KotlovanClient k = KotlovanMod.client();

    private static final int COL_W = 136;
    private static final int ROW_H = 15;
    private static final int GAP = 6;
    private static final int HEADER_H = 22;
    private static final int BG_COLOR = 0xCC101014;
    private static final int PANEL_COLOR = 0xDD1A1B22;
    private static final int PANEL_OFF = 0xAA1A1B22;
    private static final int PANEL_ON = 0xDD252732;
    private static final int TEXT_ON = 0xFFFFFFFF;
    private static final int TEXT_OFF = 0xFF8A8F9C;
    private static final int STRETCH_COLOR = 0xDD1E293B;

    // анимация
    private static final long ANIM_MS = 180;
    private long openTime;
    private long closeTime = -1;
    private boolean closing = false;

    private int panelX, panelY;
    private int selectedCat = 0;
    private List<Module> modules;
    private TextFieldWidget searchField;
    private String query = "";

    private TextFieldWidget nameField;
    private TextFieldWidget fieldRadius;
    private TextFieldWidget fieldSpeed;
    private TextFieldWidget fieldRange;
    private TextFieldWidget fieldTimer;
    private TextFieldWidget fieldVelocity;
    private int fieldsOffsetY;

    private static class Module {
        final String name;
        final int cat;
        final BooleanSupplier isOn;
        final Runnable toggle;
        Module(String name, int cat, BooleanSupplier isOn, Runnable toggle) {
            this.name = name; this.cat = cat; this.isOn = isOn; this.toggle = toggle;
        }
    }

    public ClickGuiScreen() {
        super(new LiteralText("Flogi"));
    }

    private void buildModules() {
        modules = new ArrayList<>();
        modules.add(new Module("Speed", 0, k::isSpeed, k::toggleSpeed));
        modules.add(new Module("Sprint", 0, k::isSprint, k::toggleSprint));
        modules.add(new Module("Step", 0, k::isStep, k::toggleStep));
        modules.add(new Module("Glide", 0, k::isGlide, k::toggleGlide));
        modules.add(new Module("Timer", 0, k::isTimer, k::toggleTimer));
        modules.add(new Module("AirJump", 0, k::isAirJump, k::toggleAirJump));
        modules.add(new Module("Spider", 0, k::isSpider, k::toggleSpider));
        modules.add(new Module("LongJump", 0, k::isLongJump, k::toggleLongJump));
        modules.add(new Module("FastLadder", 0, k::isFastLadder, k::toggleFastLadder));
        modules.add(new Module("SafeWalk", 0, k::isSafeWalk, k::toggleSafeWalk));
        modules.add(new Module("NoWeb", 0, k::isNoWeb, k::toggleNoWeb));
        modules.add(new Module("Velocity", 0, k::isVelocity, k::toggleVelocity));
        modules.add(new Module("Freecam", 0, k::isFreecam, k::toggleFreecam));

        modules.add(new Module("KillAura", 1, k::isKillAura, k::toggleKillAura));
        modules.add(new Module("Criticals", 1, k::isCriticals, k::toggleCriticals));
        modules.add(new Module("AutoSword", 1, k::isAutoSword, k::toggleAutoSword));
        modules.add(new Module("InstantAttack", 1, k::isInstantAttack, k::toggleInstantAttack));
        modules.add(new Module("AutoTool", 1, k::isAutoTool, k::toggleAutoTool));

        modules.add(new Module("NoFall", 2, k::isNoFall, k::toggleNoFall));
        modules.add(new Module("Nuker", 2, k::isNuker, k::toggleNuker));
        modules.add(new Module("ChestStealer", 2, k::isChestStealer, k::toggleChestStealer));

        modules.add(new Module("FullBright", 3, k::isFullBright, k::toggleFullBright));
        modules.add(new Module("ESP", 3, k::isEsp, k::toggleEsp));
        modules.add(new Module("Tracers", 3, k::isTracers, k::toggleTracers));
        modules.add(new Module("X-Ray", 3, k::isXray, k::toggleXray));
        modules.add(new Module("NoRender", 3, k::isNoRender, k::toggleNoRender));

        modules.add(new Module("HideHud", 4, k::isHideHud, k::toggleHideHud));
    }

    @Override
    protected void init() {
        buildModules();
        panelX = 20;
        panelY = 40;
        openTime = System.currentTimeMillis();
        closing = false;
        closeTime = -1;

        nameField = null; fieldRadius = null; fieldSpeed = null;
        fieldRange = null; fieldTimer = null; fieldVelocity = null;

        int sx = panelX + CATS.length * (COL_W + GAP) + 16;
        if (sx + 180 < this.width) {
            addSettingsPanel(sx, panelY);
        }
        searchField = new TextFieldWidget(textRenderer, panelX, this.height - 26, 140, 16, new LiteralText("Search..."));
        searchField.setMaxLength(32);
        searchField.setChangedListener(s -> query = s.toLowerCase());
        addChild(searchField);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float progress;
        if (closing) {
            progress = 1f - Math.min(1f, (now - closeTime) / (float) ANIM_MS);
            if (now - closeTime >= ANIM_MS) {
                this.client.openScreen(null);
                return;
            }
        } else {
            progress = Math.min(1f, (now - openTime) / (float) ANIM_MS);
        }
        float eased = 1f - (float) Math.pow(1f - progress, 3);
        float scale = 0.85f + 0.15f * eased;
        float alpha = eased;

        fill(matrices, 0, 0, this.width, this.height, ((int) (0xCC * alpha)) << 24);

        matrices.push();
        matrices.translate(this.width / 2f, this.height / 2f, 0);
        matrices.scale(scale, scale, 1f);
        matrices.translate(-this.width / 2f, -this.height / 2f, 0);

        int startX = panelX;
        int startY = panelY;
        for (int c = 0; c < CATS.length; c++) {
            int x = startX + c * (COL_W + GAP);
            int y = startY;

            fill(matrices, x, y, x + COL_W, y + HEADER_H, PANEL_COLOR);
            fill(matrices, x, y + HEADER_H - 2, x + COL_W, y + HEADER_H, CAT_COLOR[c]);
            textRenderer.drawWithShadow(matrices, CATS[c], x + 8, y + 7, TEXT_ON);
            y += HEADER_H + 2;

            for (Module m : modules) {
                if (m.cat != c) continue;
                if (!query.isEmpty() && !m.name.toLowerCase().contains(query)) continue;
                boolean on = m.isOn.getAsBoolean();
                fill(matrices, x, y, x + COL_W, y + ROW_H, on ? PANEL_ON : PANEL_OFF);
                if (on) fill(matrices, x, y, x + 3, y + ROW_H, CAT_COLOR[c]);
                textRenderer.drawWithShadow(matrices, m.name, x + 8, y + 4, on ? TEXT_ON : TEXT_OFF);
                y += ROW_H + 1;
            }
        }

        renderSettings(matrices);
        renderStretchButtons(matrices, mouseX, mouseY);

        matrices.pop();

        super.render(matrices, mouseX, mouseY, delta);
        if (searchField != null) searchField.render(matrices, mouseX, mouseY, delta);
    }

    // ===== Stretch buttons =====
    private static final int BW = 92, BH = 16;
    private int getStretchX() { return this.width - BW - 10; }
    private int getStretchY(int index) { return this.height - 10 - BH - index * 20; }

    private void renderStretchButtons(MatrixStack matrices, int mouseX, int mouseY) {
        String[] labels = {"Stretch 4:3", "Stretch 16:10", "Stretch 16:9"};
        for (int i = 0; i < labels.length; i++) {
            int x = getStretchX();
            int y = getStretchY(i);
            boolean hover = mouseX >= x && mouseX <= x + BW && mouseY >= y && mouseY <= y + BH;
            fill(matrices, x, y, x + BW, y + BH, hover ? PANEL_ON : STRETCH_COLOR);
            textRenderer.drawWithShadow(matrices, labels[i], x + 6, y + 4, TEXT_ON);
        }
    }

    private boolean handleStretchClick(double mouseX, double mouseY) {
        int x = getStretchX();
        for (int i = 0; i < 3; i++) {
            int y = getStretchY(i);
            if (mouseX >= x && mouseX <= x + BW && mouseY >= y && mouseY <= y + BH) {
                if (i == 0) setStretch(1024, 768);
                if (i == 1) setStretch(1280, 800);
                if (i == 2) setStretch(1280, 720);
                return true;
            }
        }
        return false;
    }

    private void setStretch(int w, int h) {
        try {
            Window win = this.client.getWindow();
            win.setFramebufferWidth(w);
            win.setFramebufferHeight(h);
        } catch (Exception ignored) {}
    }

    private void addSettingsPanel(int sx, int sy) {
        int sw = 180;
        int yy = sy + 4;
        fieldsOffsetY = yy + 28;

        nameField = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        nameField.setMaxLength(16);
        nameField.setText(k.getName());
        nameField.setChangedListener(k::setName);
        addChild(nameField);
        yy += 26;

        fieldRadius = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        fieldRadius.setMaxLength(4);
        fieldRadius.setText(String.valueOf(k.getNukerRadius()));
        fieldRadius.setChangedListener(s -> { try { k.setNukerRadius(Integer.parseInt(s.trim())); } catch (Exception ignored) {} });
        addChild(fieldRadius);
        yy += 26;

        fieldSpeed = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        fieldSpeed.setMaxLength(6);
        fieldSpeed.setText(String.valueOf(k.getSpeedMul()));
        fieldSpeed.setChangedListener(s -> { try { k.setSpeedMul(Double.parseDouble(s.trim())); } catch (Exception ignored) {} });
        addChild(fieldSpeed);
        yy += 26;

        fieldRange = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        fieldRange.setMaxLength(6);
        fieldRange.setText(String.valueOf(k.getKillAuraRange()));
        fieldRange.setChangedListener(s -> { try { k.setKillAuraRange(Double.parseDouble(s.trim())); } catch (Exception ignored) {} });
        addChild(fieldRange);
        yy += 26;

        fieldTimer = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        fieldTimer.setMaxLength(4);
        fieldTimer.setText(String.valueOf(k.getTimerMul()));
        fieldTimer.setChangedListener(s -> { try { k.setTimerMul(Integer.parseInt(s.trim())); } catch (Exception ignored) {} });
        addChild(fieldTimer);
        yy += 26;

        fieldVelocity = new TextFieldWidget(textRenderer, sx, yy, sw, 16, new LiteralText(""));
        fieldVelocity.setMaxLength(4);
        fieldVelocity.setText(String.valueOf(k.getVelocityReduce()));
        fieldVelocity.setChangedListener(s -> { try { k.setVelocityReduce(Double.parseDouble(s.trim())); } catch (Exception ignored) {} });
        addChild(fieldVelocity);
    }

    private void renderSettings(MatrixStack matrices) {
        if (nameField == null) return;
        int sx = nameField.x;
        int sy = nameField.y - 4;
        fill(matrices, sx - 6, sy - 4, sx + 186, sy + 160, PANEL_COLOR);
        textRenderer.drawWithShadow(matrices, "Settings", sx, sy + 2, TEXT_ON);
        textRenderer.drawWithShadow(matrices, "Name", sx, nameField.y - 8, TEXT_OFF);
        textRenderer.drawWithShadow(matrices, "Nuker radius", sx, fieldRadius.y - 8, TEXT_OFF);
        textRenderer.drawWithShadow(matrices, "Speed mul", sx, fieldSpeed.y - 8, TEXT_OFF);
        textRenderer.drawWithShadow(matrices, "KillAura range", sx, fieldRange.y - 8, TEXT_OFF);
        textRenderer.drawWithShadow(matrices, "Timer mul", sx, fieldTimer.y - 8, TEXT_OFF);
        textRenderer.drawWithShadow(matrices, "Velocity reduce", sx, fieldVelocity.y - 8, TEXT_OFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (handleStretchClick(mouseX, mouseY)) return true;
            int startX = panelX;
            int startY = panelY;
            for (int c = 0; c < CATS.length; c++) {
                int x = startX + c * (COL_W + GAP);
                int y = startY + HEADER_H + 2;
                for (Module m : modules) {
                    if (m.cat != c) continue;
                    if (!query.isEmpty() && !m.name.toLowerCase().contains(query)) continue;
                    if (mouseX >= x && mouseX <= x + COL_W && mouseY >= y && mouseY <= y + ROW_H) {
                        m.toggle.run();
                        return true;
                    }
                    y += ROW_H + 1;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchField != null && searchField.isFocused()) {
            return searchField.keyPressed(keyCode, scanCode, modifiers);
        }
        if (keyCode == 256) {
            startClosing();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int keyCode) {
        if (searchField != null && searchField.isFocused()) {
            return searchField.charTyped(chr, keyCode);
        }
        return super.charTyped(chr, keyCode);
    }

    public void startClosing() {
        if (!closing) {
            closing = true;
            closeTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onClose() {
        startClosing();
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
