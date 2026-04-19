package me.khajiitos.protectyourstructures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class EventListeners {

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent e) {
        Config.load(e.getServer().registryAccess());
    }

    @SuppressWarnings("deprecation")
    public BoundingBox getStructureWholeBox(ServerLevel level, BlockPos blockPos, ResourceKey<Structure> structureKey) {
        StructureManager manager = level.structureManager();
        Registry<Structure> structureRegistry = manager.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure structure = structureRegistry.get(structureKey);

        BoundingBox boundingBox = new BoundingBox(0, 0, 0, 0, 0, 0);
        if (structure == null) return boundingBox;

        for (StructureStart structureStart : manager.startsForStructure(SectionPos.of(blockPos), structure)) {
            boundingBox.encapsulate(structureStart.getBoundingBox());
        }

        return boundingBox;
    }

    @SubscribeEvent
    public void tickPlayer(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0) {
            for (ResourceKey<Structure> structureKey : Config.structures) {
                BoundingBox structureBox = getStructureWholeBox(
                        (ServerLevel) player.level(), player.getOnPos(), structureKey);
                if (structureBox.intersects(new BoundingBox(player.getOnPos()))) {
                    player.addEffect(new MobEffectInstance(Effects.SACRED_PLACE_EFFECT, 600));
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public void onBreakBlock(BlockEvent.BreakEvent e) {
        if (e.getPlayer() != null
                && !e.getPlayer().getAbilities().instabuild
                && e.getPlayer().hasEffect(Effects.SACRED_PLACE_EFFECT)
                && !e.getState().is(SacredPlaceMobEffect.SACRED_PLACE_DESTRUCTABLE)) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlaceBlock(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof Player player
                && !player.getAbilities().instabuild
                && player.hasEffect(Effects.SACRED_PLACE_EFFECT)) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onPlaceBlockByInteract(PlayerInteractEvent.RightClickBlock e) {
        if (e.getEntity() != null
                && !e.getEntity().getAbilities().instabuild
                && e.getItemStack().getItem() instanceof BlockItem
                && e.getEntity().hasEffect(Effects.SACRED_PLACE_EFFECT)) {
            e.setCanceled(true);
        }
    }

    // FillBucketEvent no longer exists in NeoForge 1.21.1.
    // Intercept filled bucket use (water, lava, powder snow) via RightClickItem.
    @SubscribeEvent
    public void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getEntity() == null
                || e.getEntity().getAbilities().instabuild
                || !e.getEntity().hasEffect(Effects.SACRED_PLACE_EFFECT)) return;

        if (e.getItemStack().getItem() instanceof BucketItem bucket) {
            Fluid fluid = bucket.content; // public field: the fluid stored in the bucket
            if (fluid != null && !fluid.isSame(Fluids.EMPTY)) {
                // This is a filled bucket — cancel to prevent fluid placement
                e.setCanceled(true);
            }
        }
    }
}
