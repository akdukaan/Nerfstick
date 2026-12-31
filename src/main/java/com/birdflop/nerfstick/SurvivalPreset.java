package com.birdflop.nerfstick;

import java.util.List;
import java.util.regex.Pattern;

/**
 * The block properties that are fair to modify in survival. Leaves out anything that can dupe items, create blocks or
 * fluids, delete blocks, lose stored items, or give free redstone power. When adding a block, list its properties by
 * name instead of allowing all of them.
 */
public final class SurvivalPreset {
    private SurvivalPreset() { } // Prevent instantiation

    public static final String PERMISSION = "nerfstick.preset.survival";

    private record Rule(Pattern blocks, List<String> properties) { }

    private static final List<Rule> RULES = List.of(
            rule(".*_stairs", "facing|half|shape"),
            rule(".*_trapdoor", "facing|half|open"),
            rule(".*_fence_gate", "facing|in_wall|open"),
            rule(".*_door", "hinge"),
            rule(".*_fence", "north|south|east|west"),
            rule(".*_wall", "north|south|east|west|up"),
            rule(".*(_bars|glass_pane)", "north|south|east|west"),
            rule(".*mushroom_(block|stem)", "north|south|east|west|up|down"),
            rule(".*_(log|wood|stem|hyphae|pillar|froglight|chain)", "axis"),
            rule("(.*basalt|.*bamboo_block|bone_block|hay_block|deepslate|muddy_mangrove_roots)", "axis"),
            rule(".*_leaves", "persistent"),
            rule(".*_glazed_terracotta", "facing"),
            rule(".*_(sign|banner|skull)", "facing|rotation"),
            rule("(player|zombie|creeper|piglin|dragon)_(wall_)?head", "facing|rotation"),
            rule(".*lantern", "facing|hanging"),
            rule(".*wall_torch", "facing"),
            rule(".*chest", "facing|type"),
            rule(".*shulker_box", "facing"),
            rule("(.*_button|lever|grindstone)", "face|facing"),
            rule("(.*_)?rail", "shape"),
            rule("(furnace|blast_furnace|smoker|campfire|soul_campfire)", "facing|lit"),
            rule("(redstone_lamp|.*copper_bulb)", "lit"),
            rule("(repeater|comparator)", "facing|delay|mode"),
            rule("(barrel|dispenser|dropper|hopper|observer|lectern|ladder|loom|stonecutter|.*anvil)", "facing"),
            rule("(end_rod|.*lightning_rod|carved_pumpkin|decorated_pot|chiseled_bookshelf|bell)", "facing"),
            rule("(pink_petals|wildflowers|leaf_litter|dried_ghast)", "facing"),
            rule("barrel", "open"),
            rule("bell", "attachment"),
            rule("crafter", "orientation"),
            rule("note_block", "note|instrument")
    );

    // blocks is a regex for the block ID, and properties is a list separated by |
    private static Rule rule(String blocks, String properties) {
        return new Rule(Pattern.compile(blocks), List.of(properties.split("\\|")));
    }

    public static boolean allows(String namespace, String id, String property) {
        if (!namespace.equals("minecraft")) return false;
        return RULES.stream().anyMatch(rule -> rule.properties().contains(property) && rule.blocks().matcher(id).matches());
    }
}
