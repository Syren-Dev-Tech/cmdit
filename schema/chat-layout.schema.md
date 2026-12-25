# Chat Layout Schema

**Schema file:** [`chat-layout.schema.json`](./chat-layout.schema.json)

Defines a declarative structure for menu/chat output with text rows, borders, buttons, item hovers, and pagination metadata.

## Required root fields

- `version` *(integer, min 1)*
- `sections` *(array, at least one section)*

Optional root fields:

- `title` *(string)*
- `theme` *(object with colors and border glyph)*

## Section types

Each section requires `type`, one of:

- `text`
- `border`
- `buttons`
- `item`
- `pagination`

Common section properties include:

- `text`, `color`, `glyph`, `width`, `bold`, `underline`
- `buttons` (for `buttons` sections)
- `item` (for `item` sections)
- `pagination` (for `pagination` sections)

## Button entries

Each button includes:

- `label` *(string, required)*
- `command` *(string, required)*
- `clickType`: `run | suggest` (default `run`)
- optional `hover`, `color`, `bold`, `underline`

## Item preview entries

- `itemId` *(namespaced string, required)*
- `count` *(integer, default 1)*
- optional `label`

## Pagination entries

- `page` *(integer, required)*
- `totalPages` *(integer, required)*
- `commandTemplate` *(string containing `{page}`, required)*
- optional `prevLabel`, `nextLabel`

## Example

```json
{
  "version": 1,
  "title": "Warp Menu",
  "theme": {
    "primaryColor": "#FFFF55",
    "accentColor": "#55FFFF",
    "borderColor": "#888888",
    "borderGlyph": "="
  },
  "sections": [
    { "type": "border", "glyph": "=", "width": 30, "color": "#888888" },
    { "type": "text", "text": "Choose a destination", "color": "#FFFF55", "bold": true },
    {
      "type": "buttons",
      "buttons": [
        { "label": "[Spawn]", "command": "/warp spawn", "clickType": "run", "color": "#55FF55" },
        { "label": "[Shop]", "command": "/warp shop", "clickType": "run", "color": "#55FFFF" },
        { "label": "[Custom]", "command": "/warp ", "clickType": "suggest", "color": "#AAAAFF" }
      ]
    },
    {
      "type": "pagination",
      "pagination": {
        "page": 1,
        "totalPages": 3,
        "commandTemplate": "/warp page {page}"
      }
    },
    { "type": "border", "glyph": "=", "width": 30, "color": "#888888" }
  ]
}
```
