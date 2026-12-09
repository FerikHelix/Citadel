package com.github.alexthe666.citadel.server.item;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/**
 * Data holder for Citadel's configurable tool materials.
 * <p>
 * Minecraft 26.4 removed {@code Tier} in favour of the data-component based
 * {@link ToolMaterial} record, so this class exposes the same values and can be
 * converted into a {@link ToolMaterial} when an item is built.
 */
public class CustomToolMaterial {
    private String name;
    private int harvestLevel;
    private int durability;
    private float damage;
    private float speed;
    private int enchantability;
    private Ingredient ingredient = null;
    private final TagKey<Block> incorrectDrops;

    public CustomToolMaterial(String name, int harvestLevel, int durability, float damage, float speed, int enchantability, TagKey<Block> incorrectDrops) {
        this.name = name;
        this.harvestLevel = harvestLevel;
        this.durability = durability;
        this.damage = damage;
        this.speed = speed;
        this.enchantability = enchantability;
        this.incorrectDrops = incorrectDrops;
    }

    public String getName() {
        return name;
    }

    public int getUses() {
        return durability;
    }

    public float getSpeed() {
        return speed;
    }

    public float getAttackDamageBonus() {
        return damage;
    }

    public TagKey<Block> getIncorrectBlocksForDrops() {
        return incorrectDrops;
    }

    public float getLevel() {
        return harvestLevel;
    }

    public int getEnchantmentValue() {
        return enchantability;
    }

    public Ingredient getRepairIngredient() {
        return ingredient == null ? Ingredient.of(net.minecraft.core.HolderSet.empty()) : ingredient;
    }

    public void setRepairMaterial(Ingredient ingredient) {
        this.ingredient = ingredient;
    }

    public ToolMaterial toToolMaterial() {
        return new ToolMaterial(incorrectDrops, durability, speed, damage, enchantability, ItemTags.IRON_TOOL_MATERIALS);
    }
}
