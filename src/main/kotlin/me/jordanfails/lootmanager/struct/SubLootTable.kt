package me.jordanfails.lootmanager.struct

import com.fasterxml.jackson.annotation.JsonIgnore
import me.jordanfails.lootmanager.LootTablePlugin
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

data class SubLootTable(
    var mainTable: String = "",
    var name: String = "",
    var display: Material? = null,
    var rewards: MutableList<Reward> = mutableListOf(),
    var isActive: Boolean = false
) {
    constructor(table: LootTable, name: String, display: Material) : this(
        mainTable = table.name,
        name = name,
        display = display,
        rewards = mutableListOf(Reward(ItemStack(Material.DIAMOND))),
        isActive = false
    ) {
        table.tables.add(this)
    }

    @get:JsonIgnore
    val table: LootTable?
        get() = LootTablePlugin.instance.lootTableHandler?.findLootTable(mainTable)

    @JsonIgnore
    fun setTable(table: LootTable) {
        mainTable = table.name
    }

    @JsonIgnore
    fun removeReward(reward: Reward) {
        rewards.remove(reward)
    }

    @JsonIgnore
    fun addReward(reward: Reward) {
        rewards.add(reward)
    }
}