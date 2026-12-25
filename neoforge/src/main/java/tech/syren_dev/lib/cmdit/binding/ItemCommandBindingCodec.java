package tech.syren_dev.lib.cmdit.binding;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * JSON codec for item command bindings.
 */
public final class ItemCommandBindingCodec {
    private static final Gson GSON = new Gson();

    private ItemCommandBindingCodec() {}

    public static String toJson(ItemCommandBinding binding) {
        JsonObject root = new JsonObject();
        root.addProperty("version", binding.version());
        root.addProperty("commandTemplate", binding.commandTemplate());

        JsonArray arguments = new JsonArray();
        binding.arguments().forEach(arguments::add);
        root.add("arguments", arguments);

        JsonArray placeholders = new JsonArray();
        for (PlaceholderBinding entry : binding.placeholders()) {
            JsonObject node = new JsonObject();
            node.addProperty("token", entry.token());
            node.addProperty("type", entry.type().name().toLowerCase());
            if (entry.type() == PlaceholderValueType.ARG) {
                node.addProperty("argIndex", entry.argIndex());
            } else {
                node.addProperty("value", entry.value());
            }
            node.addProperty("fallback", entry.fallback());
            placeholders.add(node);
        }
        root.add("placeholders", placeholders);

        JsonArray triggers = new JsonArray();
        binding.triggers().forEach(trigger -> triggers.add(trigger.name().toLowerCase()));
        root.add("triggers", triggers);

        JsonObject execution = new JsonObject();
        execution.addProperty("remainingUses", binding.remainingUses());
        execution.addProperty("removeTagWhenExhausted", binding.removeTagWhenExhausted());
        execution.addProperty("runAsPlayer", binding.runAsPlayer());
        root.add("execution", execution);

        return GSON.toJson(root);
    }

    public static ItemCommandBinding fromJson(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        ItemCommandBinding.Builder builder = ItemCommandBinding.builder(root.get("commandTemplate").getAsString());
        if (root.has("version")) {
            builder.version(root.get("version").getAsInt());
        }

        if (root.has("arguments") && root.get("arguments").isJsonArray()) {
            for (JsonElement element : root.getAsJsonArray("arguments")) {
                builder.argument(element.getAsString());
            }
        }

        if (root.has("placeholders") && root.get("placeholders").isJsonArray()) {
            for (JsonElement element : root.getAsJsonArray("placeholders")) {
                JsonObject node = element.getAsJsonObject();
                String token = node.get("token").getAsString();
                String type = node.get("type").getAsString();
                String fallback = node.has("fallback") ? node.get("fallback").getAsString() : "";

                switch (type) {
                    case "literal" -> builder.literal(token, node.get("value").getAsString());
                    case "context" -> builder.context(token, node.get("value").getAsString(), fallback);
                    case "arg" -> builder.arg(token, node.get("argIndex").getAsInt(), fallback);
                    default -> throw new IllegalArgumentException("Unknown placeholder type: " + type);
                }
            }
        }

        if (root.has("triggers") && root.get("triggers").isJsonArray()) {
            JsonArray triggers = root.getAsJsonArray("triggers");
            InteractionTrigger[] parsed = new InteractionTrigger[triggers.size()];
            for (int i = 0; i < triggers.size(); i++) {
                parsed[i] = InteractionTrigger.valueOf(triggers.get(i).getAsString().toUpperCase());
            }
            builder.triggers(parsed);
        }

        if (root.has("execution") && root.get("execution").isJsonObject()) {
            JsonObject execution = root.getAsJsonObject("execution");
            if (execution.has("remainingUses")) {
                builder.remainingUses(execution.get("remainingUses").getAsInt());
            }
            if (execution.has("removeTagWhenExhausted")) {
                builder.removeTagWhenExhausted(execution.get("removeTagWhenExhausted").getAsBoolean());
            }
            if (execution.has("runAsPlayer")) {
                builder.runAsPlayer(execution.get("runAsPlayer").getAsBoolean());
            }
        }

        return builder.build();
    }
}
