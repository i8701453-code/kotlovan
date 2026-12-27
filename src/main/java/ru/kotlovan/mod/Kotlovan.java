package ru.kotlovan.mod;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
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

        // Регистрируем все модули в EventBus
        for (Module module : ModuleManager.getInstance().getModules()) {
            EventBus.getInstance().register(module);
        }

        // Тик-иветы
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            onTick(client);
        });

        initialized = true;
    }

    private void onTick(MinecraftClient mc) {
        if (mc.player == null) return;
        EventBus.getInstance().post(new EventUpdate());
    }

    public void onRender3D(net.minecraft.client.util.math.MatrixStack matrices, float tickDelta) {
        if (!initialized) return;
        EventBus.getInstance().post(new EventRender3D(matrices, tickDelta));
    }

    public void onRender2D(float tickDelta, MatrixStack matrices) {
        if (!initialized) return;

        // TargetHUD рисуем здесь, где есть и matrices, и tickDelta
        TargetHUD.render(matrices, tickDelta);

        EventBus.getInstance().post(new EventRender2D(tickDelta, matrices));
    }
}
