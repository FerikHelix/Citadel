package com.github.alexthe666.citadel.server.generation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.google.common.collect.ImmutableList;

import net.minecraft.world.level.levelgen.material.MaterialRules;
import net.minecraft.world.level.levelgen.material.condition.MaterialCondition;
import net.minecraft.world.level.levelgen.material.rule.MaterialRule;

public class SurfaceRulesManager {
    private static final List<MaterialRule> OVERWORLD_REGISTRY = new ArrayList<>();
    private static final List<MaterialRule> NETHER_REGISTRY = new ArrayList<>();
    private static final List<MaterialRule> END_REGISTRY = new ArrayList<>();
    private static final List<MaterialRule> CAVE_REGISTRY = new ArrayList<>();

    private static final Map<MaterialRule, MaterialRule> MERGED_RULES = Collections.synchronizedMap(new WeakHashMap<>());

    public SurfaceRulesManager() {
    }

    public static void registerOverworldSurfaceRule(MaterialCondition condition, MaterialRule rule) {
        registerOverworldSurfaceRule(MaterialRules.ifTrue(condition, rule));
    }

    public static void registerOverworldSurfaceRule(MaterialRule rule) {
        OVERWORLD_REGISTRY.add(rule);
    }

    public static void registerNetherSurfaceRule(MaterialCondition condition, MaterialRule rule) {
        registerNetherSurfaceRule(MaterialRules.ifTrue(condition, rule));
    }

    public static void registerNetherSurfaceRule(MaterialRule rule) {
        NETHER_REGISTRY.add(rule);
    }

    public static void registerEndSurfaceRule(MaterialCondition condition, MaterialRule rule) {
        registerEndSurfaceRule(MaterialRules.ifTrue(condition, rule));
    }

    public static void registerEndSurfaceRule(MaterialRule rule) {
        END_REGISTRY.add(rule);
    }

    public static void registerCaveSurfaceRule(MaterialCondition condition, MaterialRule rule) {
        registerCaveSurfaceRule(MaterialRules.ifTrue(condition, rule));
    }

    public static void registerCaveSurfaceRule(MaterialRule rule) {
        CAVE_REGISTRY.add(rule);
    }

    public static MaterialRule mergeRules(MaterialRule prev, List<MaterialRule> toMerge) {
        ImmutableList.Builder<MaterialRule> builder = ImmutableList.builder();
        builder.addAll(toMerge);
        builder.add(prev);
        return MaterialRules.sequence(builder.build());
    }

    public static MaterialRule mergeOverworldRules(MaterialRule rulesIn) {
        return MERGED_RULES.computeIfAbsent(rulesIn, r -> mergeRules(r, OVERWORLD_REGISTRY));
    }
}
