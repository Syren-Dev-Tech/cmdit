package tech.syren_dev.lib.cmdit.binding;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.Comparator;

/**
 * Reads/writes command bindings from item custom data and executes them on demand.
 */
public final class ItemCommandBindingService {
    public static final String TAG_KEY = "cmdit_command_binding";

    private ItemCommandBindingService() {}

    public static void bind(ItemStack stack, ItemCommandBinding binding) {
        CompoundTag tag = readCustomData(stack);
        tag.putString(TAG_KEY, ItemCommandBindingCodec.toJson(binding));
        writeCustomData(stack, tag);
    }

    public static boolean hasBinding(ItemStack stack) {
        CompoundTag tag = readCustomData(stack);
        return tag.contains(TAG_KEY);
    }

    public static ItemCommandBinding getBinding(ItemStack stack) {
        CompoundTag tag = readCustomData(stack);
        if (!tag.contains(TAG_KEY)) {
            return null;
        }
        return ItemCommandBindingCodec.fromJson(tag.getString(TAG_KEY));
    }

    public static void clear(ItemStack stack) {
        CompoundTag tag = readCustomData(stack);
        tag.remove(TAG_KEY);
        writeCustomData(stack, tag);
    }

    public static boolean executeIfPresent(InteractionContext context) {
        if (!(context.actor() instanceof ServerPlayer serverPlayer)) {
            return false;
        }

        ItemCommandBinding binding = getBinding(context.stack());
        if (binding == null) {
            return false;
        }

        return executeBinding(context, serverPlayer, binding);
    }

    private static boolean executeBinding(InteractionContext context, ServerPlayer serverPlayer, ItemCommandBinding binding) {
        if (!(binding.triggers().contains(InteractionTrigger.ANY) || binding.triggers().contains(context.trigger()))) {
            return false;
        }

        String command = resolveCommand(binding, context);
        if (command.isBlank()) {
            return false;
        }

        var server = serverPlayer.getServer();
        if (server == null) {
            return false;
        }

        String normalized = command.startsWith("/") ? command.substring(1) : command;
        var source = binding.runAsPlayer() ? serverPlayer.createCommandSourceStack() : server.createCommandSourceStack().withPermission(4);
        server.getCommands().performPrefixedCommand(source, normalized);

        decrementUses(context, binding);
        return true;
    }

    private static void decrementUses(InteractionContext context, ItemCommandBinding binding) {
        if (binding.isInfinite()) {
            return;
        }

        int nextUses = binding.remainingUses() - 1;
        if (nextUses <= 0) {
            if (binding.removeTagWhenExhausted()) {
                clear(context.stack());
            } else {
                bind(context.stack(), binding.withRemainingUses(0));
            }
        } else {
            bind(context.stack(), binding.withRemainingUses(nextUses));
        }
    }

    public static String resolveCommand(ItemCommandBinding binding, InteractionContext context) {
        String resolved = binding.commandTemplate();

        for (int i = 0; i < binding.arguments().size(); i++) {
            resolved = resolved.replace("$" + (i + 1), binding.arguments().get(i));
        }

        var sortedPlaceholders = binding.placeholders().stream().sorted(Comparator.comparingInt((PlaceholderBinding b) -> b.token().length()).reversed()).toList();

        for (PlaceholderBinding placeholder : sortedPlaceholders) {
            String value = switch (placeholder.type()) {
                case LITERAL -> placeholder.value();
                case ARG -> resolveArg(binding, placeholder.argIndex(), placeholder.fallback());
                case CONTEXT -> {
                    String contextValue = PlaceholderResolvers.resolve(placeholder.value(), context);
                    yield contextValue == null || contextValue.isBlank() ? placeholder.fallback() : contextValue;
                }
            };
            resolved = resolved.replace(placeholder.token(), value == null ? "" : value);
        }

        return resolved;
    }

    private static String resolveArg(ItemCommandBinding binding, int index, String fallback) {
        if (index < 0 || index >= binding.arguments().size()) {
            return fallback;
        }
        return binding.arguments().get(index);
    }

    private static CompoundTag readCustomData(ItemStack stack) {
        CustomData customData = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
        return customData.copyTag();
    }

    private static void writeCustomData(ItemStack stack, CompoundTag tag) {
        if (tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
            return;
        }
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}
