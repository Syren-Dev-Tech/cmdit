package tech.syren_dev.lib.cmdit.chat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/**
 * Builds text that shows a full item tooltip when hovered in chat.
 */
public final class ChatItemPreview {
    private ChatItemPreview() {}

    public static MutableComponent fromStack(ItemStack stack) {
        return fromStack(stack, stack.getHoverName().getString());
    }

    public static MutableComponent fromStack(ItemStack stack, String label) {
        return Component.literal(label).withStyle(style -> style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(stack))));
    }
}
