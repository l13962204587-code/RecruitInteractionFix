package com.l13962204587.recruitinteractionfix;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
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
            Entity target = event.getTarget();
            if (!isRecruit(target)) return;

            // Non-sneaking right-clicks must never issue recruit orders.
            // Sneaking right-clicks are delegated to the entity's original interaction
            // method, then the event is marked successful so the held item is not used.
            if (event.getEntity().isCrouching()) {
                target.interact(event.getEntity(), event.getHand());
            }

            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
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
