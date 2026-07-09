# BetterEzWebsAndGaps
Inspired by [EzGapsAndGaps](https://modrinth.com/plugin/ezwebsandgaps)

A Paper plugin that adds customizable shaped crafting recipes for golden apples and cobwebs, with an in-game GUI editor and YAML config support.

## Default Recipes

### Golden Apple

![Golden Apple Recipe](https://cdn.modrinth.com/data/cached_images/61025c5cb020e2e8491b96335cb50460006e3227.png)

### Cobweb

![Cobweb Recipe](https://cdn.modrinth.com/data/cached_images/f90650f3e0ace478ab5a840c39b2032e220c7b7a.png)

## Requirements

- Java 21
- Paper 1.21+ (or compatible Spigot fork)

## Building

```bash
mvn clean package
```

The compiled JAR is output to `target/BetterEzWebsAndGaps-1.0.jar`.

## Project Structure

```
src/main/java/org/kai295/betterEzWebsAndGaps/
├── BetterEzWebsAndGaps.java    # Plugin entry point
├── command/
│   └── BewagCommand.java       # /bewag command handler
├── config/
│   └── RecipeConfig.java       # config.yml load/save
├── gui/
│   ├── RecipeEditorGui.java    # 3x3 editor with save/cancel
│   └── RecipeListGui.java      # Recipe selection menu
├── listener/
│   └── GuiListener.java        # Inventory click/drag handling
├── model/
│   └── CustomRecipe.java       # Recipe data model
└── recipe/
    └── RecipeManager.java      # Bukkit ShapedRecipe registration
```

## Configuration

Default recipes are defined in `src/main/resources/config.yml` and copied to the plugin data folder on first run.

```yaml
recipes:
  golden_apple:
    enabled: true
    result: GOLDEN_APPLE
    amount: 1
    shape:
      - " G "
      - "GPG"
      - " G "
    ingredients:
      G: GOLD_INGOT
      P: APPLE
```

Shape rows use spaces for empty slots. Each non-space character must have a matching entry in `ingredients`.

## Commands

| Command | Permission | Description |
|---------|------------|-------------|
| `/bewag` | `betterezwebsandgaps.edit` | Open recipe list GUI |
| `/bewag edit <id>` | `betterezwebsandgaps.edit` | Open editor for a recipe |
| `/bewag reload` | `betterezwebsandgaps.reload` | Reload from config |
| `/bewag list` | `betterezwebsandgaps.use` | Print recipes to chat |

## GUI Layout

The editor uses a 54-slot inventory:

- Slots `11-13`, `20-22`, `29-31`: 3x3 crafting grid
- Slot `24`: Result item
- Slot `40`: Save button (lime stained glass)
- Slot `42`: Cancel button (red stained glass)
- All other slots: Black stained glass border

## Adding New Recipes

1. Add a new entry under `recipes` in `config.yml` with a unique ID.
2. Define `result`, `amount`, `shape`, and `ingredients`.
3. Run `/bewag reload` or restart the server.
4. The new recipe appears in the `/bewag` list GUI automatically.

## API Notes

- Recipes are registered as Bukkit `ShapedRecipe` instances with namespaced keys under this plugin.
- The GUI converts placed items into shape patterns at save time, assigning characters to each unique material.
- Recipe IDs are stored in the list GUI items via `PersistentDataContainer` for reliable click detection.

## License

See repository license file.
# BetterEzWebsAndGaps
