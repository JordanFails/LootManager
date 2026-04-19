package me.jordanfails.lootmanager.struct

import java.util.*

enum class LootTableCategory(val internalName: String, val display: String) {
    EXPEDITION("Expedition", "&6&lExpeditions"),
    VOYAGE("Voyage", "&a&lVoyages"),
    ROLL("Roll", "&6&lRoll"),
    EVENT("Events", "&b&lServer Events"),
    SHOP("Shops", "&a&lShops"),
    QUESTS("Scrolls", "&d&lChronicle"),
    DEFAULT("Default", "&c&lDefault");

    companion object {
        fun getByName(str: String?): LootTableCategory? {
            return Arrays.stream(entries.toTypedArray())
                .filter { lootTableCategory: LootTableCategory? ->
                    lootTableCategory!!.name.equals(
                        str,
                        ignoreCase = true
                    )
                }.findFirst().orElse(null)
        }
    }
}