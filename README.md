# cmdit (Command It)

`cmdit` is a Minecraft-focused Java library for building interactive chat UIs and binding item interactions to command execution.

It currently provides a NeoForge implementation under `neoforge/src/main/java` with two main capabilities:

- **Composable chat builders** (menus, action rows, pagination, hover item previews)
- **Item command bindings** stored in item custom data (with trigger filtering, placeholder resolution, and usage limits)

## Why this project exists

Minecraft command workflows are powerful, but repetitive to wire up manually. This library gives you:

- A fluent API for clickable/suggested command text
- Reusable chat layout composition primitives
- A declarative model for item-triggered commands
- JSON codecs + schemas for tooling/validation

## Core APIs

- `tech.syren_dev.lib.cmdit.CommandBuilders`
  - `text()` → `CommandTextBuilder`
  - `menu()` → `MenuBuilder`
  - `pagination()` → `PaginatedTextBuilder`
  - `itemBinding(String)` → `ItemCommandBinding.Builder`
- `tech.syren_dev.lib.cmdit.chat.*`
- `tech.syren_dev.lib.cmdit.binding.*`

## Implementation examples

### 1) Build a clickable confirmation block

```java
import net.minecraft.network.chat.Component;
import tech.syren_dev.lib.cmdit.CommandBuilders;
import tech.syren_dev.lib.cmdit.chat.ClickAction;

var message = CommandBuilders.text()
    .border('=', 30, 0x888888)
    .line(Component.literal("Trade request from Alex").withStyle(s -> s.withColor(0xFFFF55)))
    .acceptReject("/trade accept Alex", "/trade deny Alex")
    .border('=', 30, 0x888888)
    .build();

player.sendSystemMessage(message);
```

### 2) Build a simple menu

```java
import tech.syren_dev.lib.cmdit.CommandBuilders;
import tech.syren_dev.lib.cmdit.chat.ClickAction;

var menu = CommandBuilders.menu()
    .title("Warp Menu")
    .option(ClickAction.runCommand("[Spawn]", "/warp spawn").withColor(0x55FF55))
    .option(ClickAction.runCommand("[Shop]", "/warp shop").withColor(0x55FFFF))
    .option(ClickAction.suggestCommand("[Custom]", "/warp ").withColor(0xAAAAFF))
    .build();

player.sendSystemMessage(menu);
```

### 3) Build paginated chat output

```java
import tech.syren_dev.lib.cmdit.CommandBuilders;

var paginator = CommandBuilders.pagination()
    .title("Online Players")
    .pageSize(8)
    .navigationCommandTemplate("/players page {page}");

for (String name : playerNames) {
    paginator.addLine("- " + name);
}

player.sendSystemMessage(paginator.buildPage(requestedPage));
```

### 4) Attach a command binding to an item

```java
import tech.syren_dev.lib.cmdit.CommandBuilders;
import tech.syren_dev.lib.cmdit.binding.InteractionTrigger;
import tech.syren_dev.lib.cmdit.binding.ItemCommandBindingService;

var binding = CommandBuilders.itemBinding("summon lightning_bolt $x $y $z")
    .context("$x", "block.x", "0")
    .context("$y", "block.y", "64")
    .context("$z", "block.z", "0")
    .triggers(InteractionTrigger.RIGHT_CLICK_BLOCK)
    .uses(3)
    .removeTagWhenExhausted(true)
    .runAsPlayer(true)
    .build();

ItemCommandBindingService.bind(stack, binding);
```

### 5) Execute item bindings from interaction hooks

```java
import tech.syren_dev.lib.cmdit.binding.ItemCommandTriggers;

boolean handled = ItemCommandTriggers.onRightClickBlock(player, level, stack, clickedPos);
if (handled) {
    // cancel/default handling as needed for your event pipeline
}
```

## Schemas

The project includes JSON Schemas for declarative data formats:

- **Command Binding Schema**
  - Docs: [`schema/command-binding.schema.md`](schema/command-binding.schema.md)
  - JSON Schema: [`schema/command-binding.schema.json`](schema/command-binding.schema.json)
- **Chat Layout Schema**
  - Docs: [`schema/chat-layout.schema.md`](schema/chat-layout.schema.md)
  - JSON Schema: [`schema/chat-layout.schema.json`](schema/chat-layout.schema.json)

Use these for editor validation, content pipelines, and runtime checks in your own tooling.

## Project layout

- `neoforge/src/main/java/tech/syren_dev/lib/cmdit` — library source
- `schema/` — JSON schemas + schema docs
- `build.gradle` / `gradle.properties` — build and version configuration
