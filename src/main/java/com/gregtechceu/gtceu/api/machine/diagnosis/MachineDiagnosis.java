package com.gregtechceu.gtceu.api.machine.diagnosis;

import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.MultiblockControllerMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MaintenanceHatchPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.MufflerPartMachine;
import com.gregtechceu.gtceu.common.machine.multiblock.part.RotorHolderPartMachine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Why a machine is not running, gathered in one list, from the GTO edition's run diagnostics (9e4152e4). GTO
 * classifies each recipe check itself; here the reasons come from where GregTech already keeps them: the recipe
 * logic's status and failure reason, the structure, and the multiblock's parts.
 */
public final class MachineDiagnosis {

    public enum Severity {

        OK(ChatFormatting.GREEN),
        INFO(ChatFormatting.GRAY),
        WARNING(ChatFormatting.YELLOW),
        PROBLEM(ChatFormatting.RED);

        public final ChatFormatting color;

        Severity(ChatFormatting color) {
            this.color = color;
        }
    }

    public record Issue(Severity severity, Component text) {

        public Component line() {
            return Component.literal("• ").append(text).withStyle(severity.color);
        }
    }

    private MachineDiagnosis() {}

    public static List<Issue> diagnose(MetaMachine machine) {
        List<Issue> issues = new ArrayList<>();
        if (machine instanceof MultiblockControllerMachine controller && !controller.isFormed()) {
            issues.add(new Issue(Severity.PROBLEM, Component.translatable("gtceu.diagnosis.unformed")));
            return issues;
        }
        if (machine instanceof IRecipeLogicMachine rlm) {
            var logic = rlm.getRecipeLogic();
            var reason = logic.getBestFailureReason();
            if (!logic.isWorkingEnabled()) {
                issues.add(new Issue(Severity.WARNING, Component.translatable("gtceu.diagnosis.paused")));
            }
            if (logic.isWaiting()) {
                issues.add(new Issue(Severity.PROBLEM, reason == null ?
                        Component.translatable("gtceu.diagnosis.waiting") :
                        Component.translatable("gtceu.diagnosis.waiting.reason", reason)));
            } else if (!logic.isWorking() && reason != null) {
                var recipe = logic.getBestFailureRecipe();
                issues.add(new Issue(Severity.WARNING, recipe == null ?
                        Component.translatable("gtceu.diagnosis.cannot_start", reason) :
                        Component.translatable("gtceu.diagnosis.cannot_start.recipe",
                                Component.literal(recipe.getId().getPath()), reason)));
            }
        }
        if (machine instanceof MultiblockControllerMachine controller) {
            for (var part : controller.getParts()) {
                if (part instanceof MaintenanceHatchPartMachine maintenance &&
                        maintenance.hasMaintenanceProblems()) {
                    issues.add(new Issue(Severity.PROBLEM, Component.translatable("gtceu.diagnosis.maintenance",
                            maintenance.getNumMaintenanceProblems())));
                }
                if (part instanceof MufflerPartMachine muffler && !muffler.isFrontFaceFree()) {
                    issues.add(new Issue(Severity.PROBLEM, Component.translatable("gtceu.diagnosis.muffler_blocked",
                            muffler.getBlockPos().toShortString())));
                }
                if (part instanceof RotorHolderPartMachine rotorHolder) {
                    if (!rotorHolder.isFrontFaceFree()) {
                        issues.add(new Issue(Severity.PROBLEM, Component.translatable(
                                "gtceu.diagnosis.rotor_blocked", rotorHolder.getBlockPos().toShortString())));
                    }
                    if (!rotorHolder.hasRotor()) {
                        issues.add(new Issue(Severity.PROBLEM, Component.translatable("gtceu.diagnosis.no_rotor")));
                    }
                }
            }
        }
        if (machine instanceof IRecipeLogicMachine rlm && rlm.getRecipeLogic().isWorking()) {
            issues.add(new Issue(Severity.INFO, Component.translatable("gtceu.diagnosis.running",
                    (int) Math.round(rlm.getRecipeLogic().getProgressPercent() * 100))));
        }
        if (issues.stream().noneMatch(i -> i.severity() == Severity.PROBLEM || i.severity() == Severity.WARNING)) {
            issues.addFirst(new Issue(Severity.OK, Component.translatable("gtceu.diagnosis.ok")));
        }
        return issues;
    }

    public static List<Component> lines(MetaMachine machine) {
        return diagnose(machine).stream().map(Issue::line).toList();
    }
}
