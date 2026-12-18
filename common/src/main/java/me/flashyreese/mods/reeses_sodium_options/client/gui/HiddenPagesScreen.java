package me.flashyreese.mods.reeses_sodium_options.client.gui;

import me.flashyreese.mods.reeses_sodium_options.client.config.ReeseSodiumOptionsConfig;
import net.caffeinemc.mods.sodium.client.config.ConfigManager;
import net.caffeinemc.mods.sodium.client.config.structure.ModOptions;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.CommonComponents;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Set;

/**
 * Lets the player hide other mods' pages from the options screen. Only this screen hides them, so they come back when the
 * mod is removed or when the mod ID is taken out of {@code hiddenMods} in the config file.
 */
public class HiddenPagesScreen extends Screen {
    private static final Set<String> ALWAYS_SHOWN = Set.of("sodium", "reeses-sodium-options", "reeses_sodium_options");
    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private static final int ROW_SPACING = 24;
    private static final int COLUMN_SPACING = 210;
    private static final int TOP = 40;

    private final Screen parent;

    public HiddenPagesScreen(Screen parent) {
        super(Component.translatable("rso.hidden_pages.title"));
        this.parent = parent;
    }

    public static boolean canHide(ModOptions modOptions) {
        return !ALWAYS_SHOWN.contains(modOptions.configId());
    }

    public static boolean isHidden(ModOptions modOptions) {
        return canHide(modOptions) && ReeseSodiumOptionsConfig.config().isModHidden(modOptions.configId());
    }

    @Override
    protected void init() {
        List<ModOptions> mods = ConfigManager.CONFIG.getModOptions().stream().filter(HiddenPagesScreen::canHide).toList();
        int rows = Math.max(1, (this.height - TOP - 50) / ROW_SPACING);
        int columns = Math.max(1, (mods.size() + rows - 1) / rows);
        int left = this.width / 2 - (columns * COLUMN_SPACING - (COLUMN_SPACING - BUTTON_WIDTH)) / 2;
        for (int i = 0; i < mods.size(); i++) {
            ModOptions mod = mods.get(i);
            int x = left + (i / rows) * COLUMN_SPACING;
            int y = TOP + (i % rows) * ROW_SPACING;
            this.addRenderableWidget(Button.builder(label(mod), button -> {
                ReeseSodiumOptionsConfig.config().setModHidden(mod.configId(), !isHidden(mod));
                ReeseSodiumOptionsConfig.save();
                button.setMessage(label(mod));
            }).bounds(x, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        }
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose())
                .bounds(this.width / 2 - 100, this.height - 30, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private static Component label(ModOptions mod) {
        return Component.translatable(isHidden(mod) ? "rso.hidden_pages.hidden" : "rso.hidden_pages.shown", mod.name());
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        super.render(guiGraphics, mouseX, mouseY, delta);
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
        if (this.children().size() <= 1) {
            guiGraphics.drawCenteredString(this.font, Component.translatable("rso.hidden_pages.empty"), this.width / 2, TOP + 6, 0xA0A0A0);
        }
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }
}
