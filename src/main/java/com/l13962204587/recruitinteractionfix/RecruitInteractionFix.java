package com.l13962204587.recruitinteractionfix;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@Mod(RecruitInteractionFix.MOD_ID)
public final class RecruitInteractionFix {
    public static final String MOD_ID = "recruitinteractionfix";

    public RecruitInteractionFix() {
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.GAME)
    public static final class InteractionHandler {
        private static final String RECRUIT_BASE =
                "com.talhanation.recruits.entities.AbstractRecruitEntity";
        private static final String ORDERABLE_BASE =
                "com.talhanation.recruits.entities.AbstractOrderAbleEntity";

        @SubscribeEvent
        public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
            if (isRecruit(event.getTarget()) && !event.getEntity().isCrouching()) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
            if (isRecruit(event.getTarget()) && !event.getEntity().isCrouching()) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
            Player player = event.getEntity();
            if (!player.isCrouching()) return;

            HitResult hit = player.pick(6.0D, 0.0F, false);
            if (hit instanceof EntityHitResult entityHit && isRecruit(entityHit.getEntity())) {
                event.setCancellationResult(InteractionResult.SUCCESS);
                event.setCanceled(true);
            }
        }

        private static boolean isRecruit(Entity entity) {
            Class<?> type = entity.getClass();
            while (type != null && type != Object.class) {
                String name = type.getName();
                if (RECRUIT_BASE.equals(name) || ORDERABLE_BASE.equals(name)) return true;
                type = type.getSuperclass();
            }
            return false;
        }
    }
}
