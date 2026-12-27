package ru.kotlovan.mod;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Matrix4f;
import ru.kotlovan.mod.event.EventBus;
import ru.kotlovan.mod.event.EventRender2D;
import ru.kotlovan.mod.event.EventRender3D;
import ru.kotlovan.mod.event.EventUpdate;
import ru.kotlovan.mod.module.Module;
import ru.kotlovan.mod.module.ModuleManager;

public class Kotlovan {
    private static Kotlovan INSTANCE;
    private boolean initialized;

    public static Kotlovan getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Kotlovan();
        }
        return INSTANCE;
    }

    public void init() {
        if (initialized) return;

        ModuleManager.getInstance().init();

        for (Module module : ModuleManager.getInstance().getModules()) {
            EventBus.getInstance().register(module);
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> onTick(client));

        initialized = true;
    }

    private void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        EventBus.getInstance().post(new EventUpdate(0f));
    }

    public void onRender3D(MatrixStack matrices, float tickDelta) {
        if (!initialized) return;
        Matrix4f proj = new Matrix4f(matrices.peek().getModel());
        EventBus.getInstance().post(new EventRender3D(matrices, tickDelta, System.nanoTime(), proj));
    }

    public void onRender2D(float tickDelta, MatrixStack matrices) {
        if (!initialized) return;

        TargetHUD.render(matrices, tickDelta);

        Matrix4f proj = new Matrix4f(matrices.peek().getModel());
        EventBus.getInstance().post(new EventRender2D(matrices, tickDelta, System.nanoTime(), proj));
    }
}
