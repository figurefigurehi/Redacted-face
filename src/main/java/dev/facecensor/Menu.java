package dev.facecensor;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class Menu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return Settings::new;
    }

    static class Settings extends Screen {
        private final Screen parent;

        Settings(Screen parent) {
            super(Component.literal("Face Censor"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            Config c = Config.INSTANCE;
            int x = width / 2 - 100;
            addRenderableWidget(Button.builder(Component.literal("Enabled: " + (c.enabled ? "ON" : "OFF")), b -> {
                c.enabled = !c.enabled;
                rebuildWidgets();
            }).bounds(x, 60, 200, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Effect: " + c.mode), b -> {
                c.mode = Config.Mode.values()[(c.mode.ordinal() + 1) % Config.Mode.values().length];
                rebuildWidgets();
            }).bounds(x, 85, 200, 20).build());
            addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                    .bounds(x, 120, 200, 20).build());
        }

        @Override
        public void onClose() {
            Config.INSTANCE.save();
            minecraft.setScreen(parent);
        }
    }
}
