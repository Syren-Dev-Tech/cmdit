# Command Binding Schema

**Schema file:** [`command-binding.schema.json`](./command-binding.schema.json)

Defines a declarative item-to-command binding payload intended for storage in item custom data.

## Required root fields

- `version` *(integer, min 1)*
- `commandTemplate` *(string)*
- `triggers` *(array of trigger enum values, at least one)*
- `execution` *(object)*

## Key fields

- `id` *(optional namespaced string, `modid:path`)*
- `arguments` *(array of strings; used by positional tokens `$1`, `$2`, ...)*
- `placeholders` *(array of advanced token bindings)*
- `metadata` *(optional free-form object)*

## Placeholder model

Each placeholder entry includes:

- `token` (e.g. `$target`, `$1`)
- `type`: `literal | context | arg`
- `value` for `literal`/`context`
- `argIndex` for `arg`
- `fallback` optional fallback string

Built-in context keys include:

- `player.name`, `player.uuid`
- `world.dimension`, `trigger`
- `block.x`, `block.y`, `block.z`, `block.pos`
- `target.name`, `target.uuid`
- `item.id`, `item.count`

## Triggers

Allowed values:

- `any`
- `right_click_air`
- `right_click_block`
- `right_click_entity`
- `left_click_block`
- `left_click_entity`
- `attack_entity`
- `kill_entity`

## Execution

- `remainingUses` *(integer, `-1` for infinite, `0` disabled)*
- `removeTagWhenExhausted` *(boolean)*
- `runAsPlayer` *(boolean)*
- `cooldownTicks` *(optional integer metadata)*

## Example

```json
{
  "version": 1,
  "id": "example:lightning_stick",
  "commandTemplate": "summon lightning_bolt $1 $2 $3",
  "arguments": [],
  "placeholders": [
    { "token": "$1", "type": "context", "value": "block.x" },
    { "token": "$2", "type": "context", "value": "block.y" },
    { "token": "$3", "type": "context", "value": "block.z" }
  ],
  "triggers": ["right_click_block"],
  "execution": {
    "remainingUses": 1,
    "removeTagWhenExhausted": true,
    "runAsPlayer": true
  }
}
```
