package com.gregtechceu.gtceu.api.mui;

import com.gregtechceu.gtceu.common.mui.GTGuiTheme;
import com.gregtechceu.gtceu.config.ConfigHolder;

import brachy.modularui.animation.Animator;
import brachy.modularui.screen.ModularPanel;
import brachy.modularui.screen.ModularScreen;
import org.jetbrains.annotations.NotNull;

import static com.gregtechceu.gtceu.GTCEu.MOD_ID;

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

    @Override
    protected void configurePanelAnimation(Animator animator) {
        animator.duration(ConfigHolder.INSTANCE.client.ui.animationTime);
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
