package com.gregtechceu.gtceu.api.mui;

import com.gregtechceu.gtceu.common.mui.GTGuiTheme;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import org.jetbrains.annotations.NotNull;

import static com.gregtechceu.gtceu.GTCEu.MOD_ID;

@OnlyIn(Dist.CLIENT)
public class GTGuiScreen extends ModularScreen {

    /**
     * Creates a GT screen for common code. The return type keeps the conversion to {@link ModularScreen} in this
     * client class: a common class doing it would need this class, and so client classes, to be verified on a
     * dedicated server.
     */
    public static ModularScreen of(@NotNull ModularPanel<?> mainPanel) {
        return new GTGuiScreen(mainPanel);
    }

    /**
     * @see #of(ModularPanel)
     */
    public static ModularScreen of(@NotNull ModularPanel<?> mainPanel, GTGuiTheme theme) {
        return new GTGuiScreen(mainPanel, theme);
    }

    /**
     * @see #of(ModularPanel)
     */
    public static ModularScreen of(String owner, ModularPanel<?> mainPanel, String themeId) {
        return new GTGuiScreen(owner, mainPanel, themeId);
    }

    public GTGuiScreen(@NotNull ModularPanel<?> mainPanel) {
        this(mainPanel, GTGuiTheme.STANDARD);
    }

    public GTGuiScreen(@NotNull ModularPanel<?> mainPanel, GTGuiTheme theme) {
        this(MOD_ID, mainPanel, theme);
    }

    public GTGuiScreen(@NotNull String owner, @NotNull ModularPanel<?> mainPanel, GTGuiTheme theme) {
        this(owner, mainPanel, theme.getId());
    }

    public GTGuiScreen(String owner, ModularPanel<?> mainPanel, String themeId) {
        super(owner, mainPanel);
        useTheme(themeId);
    }
}
