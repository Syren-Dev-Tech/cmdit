package tech.syren_dev.lib.cmdit.binding;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Runtime interaction data used for placeholder evaluation.
 */
public record InteractionContext(Player actor, Level level, ItemStack stack, InteractionTrigger trigger, BlockPos blockPos, Entity targetEntity) {
}
