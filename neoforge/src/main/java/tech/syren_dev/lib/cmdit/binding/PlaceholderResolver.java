package tech.syren_dev.lib.cmdit.binding;

@FunctionalInterface
public interface PlaceholderResolver {
    String resolve(InteractionContext context);
}
