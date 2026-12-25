package tech.syren_dev.lib.cmdit.binding;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Declarative command binding that can be stored in an item custom tag.
 */
public final class ItemCommandBinding {
    public static final int INFINITE_USES = -1;

    private final int version;
    private final String commandTemplate;
    private final List<String> arguments;
    private final List<PlaceholderBinding> placeholders;
    private final Set<InteractionTrigger> triggers;
    private final int remainingUses;
    private final boolean removeTagWhenExhausted;
    private final boolean runAsPlayer;

    private ItemCommandBinding(Builder builder) {
        this.version = builder.version;
        this.commandTemplate = builder.commandTemplate;
        this.arguments = List.copyOf(builder.arguments);
        this.placeholders = List.copyOf(builder.placeholders);
        this.triggers = Set.copyOf(builder.triggers);
        this.remainingUses = builder.remainingUses;
        this.removeTagWhenExhausted = builder.removeTagWhenExhausted;
        this.runAsPlayer = builder.runAsPlayer;
    }

    public int version() {
        return version;
    }

    public String commandTemplate() {
        return commandTemplate;
    }

    public List<String> arguments() {
        return arguments;
    }

    public List<PlaceholderBinding> placeholders() {
        return placeholders;
    }

    public Set<InteractionTrigger> triggers() {
        return triggers;
    }

    public int remainingUses() {
        return remainingUses;
    }

    public boolean removeTagWhenExhausted() {
        return removeTagWhenExhausted;
    }

    public boolean runAsPlayer() {
        return runAsPlayer;
    }

    public boolean isInfinite() {
        return remainingUses == INFINITE_USES;
    }

    public ItemCommandBinding withRemainingUses(int uses) {
        return builderFrom(this).remainingUses(uses).build();
    }

    public static Builder builder(String commandTemplate) {
        return new Builder(commandTemplate);
    }

    public static Builder builderFrom(ItemCommandBinding binding) {
        Builder builder = new Builder(binding.commandTemplate).version(binding.version).remainingUses(binding.remainingUses).removeTagWhenExhausted(binding.removeTagWhenExhausted).runAsPlayer(binding.runAsPlayer).triggers(binding.triggers.toArray(InteractionTrigger[]::new));
        builder.arguments.addAll(binding.arguments);
        builder.placeholders.addAll(binding.placeholders);
        return builder;
    }

    public static final class Builder {
        private int version = 1;
        private final String commandTemplate;
        private final List<String> arguments = new ArrayList<>();
        private final List<PlaceholderBinding> placeholders = new ArrayList<>();
        private final EnumSet<InteractionTrigger> triggers = EnumSet.of(InteractionTrigger.ANY);
        private int remainingUses = 1;
        private boolean removeTagWhenExhausted = true;
        private boolean runAsPlayer = true;

        private Builder(String commandTemplate) {
            this.commandTemplate = commandTemplate;
        }

        public Builder version(int value) {
            this.version = value;
            return this;
        }

        public Builder argument(String value) {
            this.arguments.add(value);
            return this;
        }

        public Builder literal(String token, String value) {
            this.placeholders.add(PlaceholderBinding.literal(token, value));
            return this;
        }

        public Builder context(String token, String contextKey, String fallback) {
            this.placeholders.add(PlaceholderBinding.context(token, contextKey, fallback));
            return this;
        }

        public Builder arg(String token, int index, String fallback) {
            this.placeholders.add(PlaceholderBinding.arg(token, index, fallback));
            return this;
        }

        public Builder triggers(InteractionTrigger... values) {
            this.triggers.clear();
            if (values.length == 0) {
                this.triggers.add(InteractionTrigger.ANY);
            } else {
                this.triggers.addAll(List.of(values));
            }
            return this;
        }

        public Builder uses(int value) {
            this.remainingUses = Math.max(0, value);
            return this;
        }

        public Builder infiniteUses() {
            this.remainingUses = INFINITE_USES;
            return this;
        }

        public Builder remainingUses(int value) {
            this.remainingUses = value;
            return this;
        }

        public Builder removeTagWhenExhausted(boolean value) {
            this.removeTagWhenExhausted = value;
            return this;
        }

        public Builder runAsPlayer(boolean value) {
            this.runAsPlayer = value;
            return this;
        }

        public ItemCommandBinding build() {
            return new ItemCommandBinding(this);
        }
    }
}
