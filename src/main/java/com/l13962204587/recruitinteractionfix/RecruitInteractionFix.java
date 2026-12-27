package com.l13962204587.recruitinteractionfix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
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

    /**
     * Keep Recruits' Move! availability synchronized with the PLAYER ENTITY's
     * own view direction. Player#pick uses the player's yaw/pitch (not the
     * third-person camera orientation), which is exactly the desired behavior.
     */
    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
    public static final class CommandScreenHandler {
        private static final String COMMAND_SCREEN =
                "com.talhanation.recruits.client.gui.CommandScreen";
        private static final String MOVE_TRANSLATION_KEY = "gui.recruits.command.text.move";

        @SubscribeEvent
        public static void onScreenRender(ScreenEvent.Render.Pre event) {
            Screen screen = event.getScreen();
            if (!COMMAND_SCREEN.equals(screen.getClass().getName())) return;

            Minecraft minecraft = Minecraft.getInstance();
            Player player = minecraft.player;
            if (player == null || minecraft.level == null) return;

            // Match Recruits' own getBlockPos() implementation exactly:
            // a 200-block ray using the player entity's rotation.
            HitResult hit = player.pick(200.0D, 1.0F, true);
            BlockPos rayBlockPos = hit != null && hit.getType() == HitResult.Type.BLOCK
                    ? ((BlockHitResult) hit).getBlockPos()
                    : null;

            try {
                var rayBlockPosField = screen.getClass().getField("rayBlockPos");
                rayBlockPosField.set(screen, rayBlockPos);
            } catch (ReflectiveOperationException ignored) {
                return;
            }

            boolean hasActiveGroup = false;
            AbstractWidget moveButton = null;
            for (var child : screen.children()) {
                if (!(child instanceof AbstractWidget widget)) continue;

                if (widget.getClass().getSimpleName().equals("RecruitsGroupButton") && widget.active) {
                    hasActiveGroup = true;
                }

                if (widget.getMessage().getString().equals(
                        net.minecraft.network.chat.Component.translatable(MOVE_TRANSLATION_KEY).getString())) {
                    moveButton = widget;
                }
            }

            if (moveButton != null) {
                moveButton.active = hasActiveGroup && rayBlockPos != null;
            }
        }
    }
}
