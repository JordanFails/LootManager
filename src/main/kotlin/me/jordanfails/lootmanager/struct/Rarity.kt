package me.jordanfails.lootmanager.struct

import org.bukkit.DyeColor

enum class Rarity(val level: Int, val displayName: String, val color: DyeColor) {
    COMMON(0, "&7&lCOMMON", DyeColor.WHITE),
    RARE(2, "&B&lRARE", DyeColor.LIGHT_BLUE),
    ULTIMATE(3, "&e&lULTIMATE", DyeColor.YELLOW),
    LEGENDARY(4, "&6&lLEGENDARY", DyeColor.ORANGE);

}