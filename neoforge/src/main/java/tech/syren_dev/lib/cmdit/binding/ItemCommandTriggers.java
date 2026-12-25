package tech.syren_dev.lib.cmdit.binding;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Convenience adapters developers can call from NeoForge interaction events.
 */
public final class ItemCommandTriggers {
    private ItemCommandTriggers() {}

    public static boolean onRightClickAir(Player player, Level level, ItemStack stack) {
        return ItemCommandBindingService.executeIfPresent(new InteractionContext(player, level, stack, InteractionTrigger.RIGHT_CLICK_AIR, null, null));
    }

    public static boolean onRightClickBlock(Player player, Level level, ItemStack stack, BlockPos pos) {
        return ItemCommandBindingService.executeIfPresent(new InteractionContext(player, level, stack, InteractionTrigger.RIGHT_CLICK_BLOCK, pos, null));
    }

    public static boolean onRightClickEntity(Player player, Level level, ItemStack stack, Entity target) {
        return ItemCommandBindingService.executeIfPresent(new InteractionContext(player, level, stack, InteractionTrigger.RIGHT_CLICK_ENTITY, null, target));
    }

    public static boolean onLeftClickEntity(Player player, Level level, ItemStack stack, Entity target) {
        return ItemCommandBindingService.executeIfPresent(new InteractionContext(player, level, stack, InteractionTrigger.LEFT_CLICK_ENTITY, null, target));
    }

    public static boolean onKillEntity(Player player, Level level, ItemStack stack, Entity target) {
        return ItemCommandBindingService.executeIfPresent(new InteractionContext(player, level, stack, InteractionTrigger.KILL_ENTITY, null, target));
    }
}
