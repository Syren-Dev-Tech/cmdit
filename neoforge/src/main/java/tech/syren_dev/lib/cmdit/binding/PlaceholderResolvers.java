package tech.syren_dev.lib.cmdit.binding;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;

/**
 * Built-in context placeholder resolvers for command templates.
 */
public final class PlaceholderResolvers {
    private static final Map<String, PlaceholderResolver> RESOLVERS = new HashMap<>();

    static {
        register("player.name", ctx -> ctx.actor().getGameProfile().getName());
        register("player.uuid", ctx -> ctx.actor().getUUID().toString());
        register("world.dimension", ctx -> ctx.level().dimension().location().toString());
        register("trigger", ctx -> ctx.trigger().name().toLowerCase());

        register("block.x", ctx -> ctx.blockPos() == null ? "" : Integer.toString(ctx.blockPos().getX()));
        register("block.y", ctx -> ctx.blockPos() == null ? "" : Integer.toString(ctx.blockPos().getY()));
        register("block.z", ctx -> ctx.blockPos() == null ? "" : Integer.toString(ctx.blockPos().getZ()));
        register("block.pos", ctx -> {
            BlockPos pos = ctx.blockPos();
            return pos == null ? "" : pos.getX() + " " + pos.getY() + " " + pos.getZ();
        });

        register("target.name", ctx -> ctx.targetEntity() == null ? "" : ctx.targetEntity().getName().getString());
        register("target.uuid", ctx -> ctx.targetEntity() == null ? "" : ctx.targetEntity().getUUID().toString());
        register("item.id", ctx -> ctx.stack().getItemHolder().unwrapKey().map(key -> key.location().toString()).orElse(""));
        register("item.count", ctx -> Integer.toString(ctx.stack().getCount()));
    }

    private PlaceholderResolvers() {}

    public static void register(String key, PlaceholderResolver resolver) {
        RESOLVERS.put(key, resolver);
    }

    public static String resolve(String key, InteractionContext context) {
        PlaceholderResolver resolver = RESOLVERS.get(key);
        if (resolver == null) {
            return "";
        }
        return resolver.resolve(context);
    }
}
