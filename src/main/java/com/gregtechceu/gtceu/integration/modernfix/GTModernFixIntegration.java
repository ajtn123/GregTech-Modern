package com.gregtechceu.gtceu.integration.modernfix;

import lombok.Getter;
import org.embeddedt.modernfix.api.entrypoint.ModernFixClientIntegration;
import org.jetbrains.annotations.ApiStatus;

/**
 * Tracks whether ModernFix loads models on demand. Before 26.1 this integration also ran GT's baked model
 * replacements for models ModernFix loaded lazily; ModernFix's 26.1 API has no model hook, and GT's models are
 * registered as model types that every model load goes through.
 */
public class GTModernFixIntegration implements ModernFixClientIntegration {

    @Getter
    private static boolean dynamicResourcesEnabled = false;

    @ApiStatus.Internal
    public GTModernFixIntegration() {}

    @Override
    public void onDynamicResourcesStatusChange(boolean enabled) {
        dynamicResourcesEnabled = enabled;
    }
}
