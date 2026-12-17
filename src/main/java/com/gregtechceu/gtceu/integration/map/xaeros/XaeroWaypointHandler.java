package com.gregtechceu.gtceu.integration.map.xaeros;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.integration.map.IWaypointHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.waypoint.WaypointColor;

import java.util.HashMap;
import java.util.Map;

public class XaeroWaypointHandler implements IWaypointHandler {

    private final Map<String, Integer> ids = new HashMap<>();
    private int nextId;

    @Override
    public void setWaypoint(String key, String name, int color, ResourceKey<Level> dim, BlockPos pos) {
        // Xaero replaces its session on reconnect. Do not retain its waypoint map or the previous world.
        var session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (session == null) return;
        int index = ids.computeIfAbsent(key, unused -> nextId++);
        String symbol = name.isBlank() ? "?" : name.substring(0, name.offsetByCodePoints(0, 1));
        session.getWorldManager().getCustomWaypoints(GTCEu.id(GTCEu.MOD_ID)).put(index,
                new WaypointWithDimension(dim, pos.getX(), pos.getY(), pos.getZ(), name, symbol, WaypointColor.WHITE));
    }

    @Override
    public void removeWaypoint(String key) {
        var index = ids.remove(key);
        var session = BuiltInHudModules.MINIMAP.getCurrentSession();
        if (index != null && session != null) {
            session.getWorldManager().getCustomWaypoints(GTCEu.id(GTCEu.MOD_ID)).remove(index.intValue());
        }
        if (ids.isEmpty()) nextId = 0;
    }
}
