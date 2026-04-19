package me.khajiitos.protectyourstructures;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.level.block.Block;

public class SacredPlaceMobEffect extends MobEffect {
    public static final TagKey<Block> SACRED_PLACE_DESTRUCTABLE =
            BlockTags.create(ResourceLocation.fromNamespaceAndPath(ProtectYourStructures.MOD_ID, "sacred_place_destructable"));

    public SacredPlaceMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }
}
