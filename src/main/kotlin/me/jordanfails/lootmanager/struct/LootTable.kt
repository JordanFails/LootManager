package me.jordanfails.lootmanager.struct

import com.fasterxml.jackson.annotation.JsonIgnore
import org.bukkit.Material

data class LootTable(
    @get:JsonIgnore @set:JsonIgnore var name: String = "",
    @get:JsonIgnore @set:JsonIgnore var display: Material? = null,
    var category: LootTableCategory = LootTableCategory.DEFAULT,
    var tables: MutableList<SubLootTable> = mutableListOf()
) {
    constructor(name: String, display: Material) : this(
        name = name,
        display = display,
        tables = mutableListOf(),
        category = LootTableCategory.DEFAULT
    ) {
        setup()
    }

    @JsonIgnore
    fun addTable(table: SubLootTable) {
        tables.add(table)
    }

    @JsonIgnore
    fun getActiveTable(): SubLootTable? = tables.firstOrNull { it.isActive }

    @JsonIgnore
    fun getByName(name: String): SubLootTable? = tables.firstOrNull { it.name == name }

    @JsonIgnore
    private fun setup() {
        if (tables.isEmpty()) {
            val table = SubLootTable(this, "Default", Material.GRASS)
            table.isActive = true
        }
    }
}