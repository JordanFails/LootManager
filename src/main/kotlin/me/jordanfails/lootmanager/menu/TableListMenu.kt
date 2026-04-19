package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.LootTableCategory
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.pagination.PaginatedBorderedMenu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import me.jordanfails.unify.utils.PlayerUtils
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack

class TableListMenu(
    val category: LootTableCategory
): PaginatedBorderedMenu() {
    override fun getPrePaginatedTitle(player: Player): String {
        return "Registered Tables: (${LootTablePlugin.instance.lootTableHandler!!.tables.stream().filter { table -> (table.category == this.category) }.count()})"
    }

    override fun getAllPagesButtons(player: Player): Map<Int, Button> {
        val filteredTables = LootTablePlugin.instance.lootTableHandler!!.tables.stream().filter { table -> (table.category == this.category) }
        val buttons = mutableMapOf<Int, Button>()
        var i = 0;
        filteredTables.forEach { table ->
            buttons[i++] = object : Button() {
                override fun getButtonItem(player: Player): ItemStack {
                    return ItemBuilder(if(table.display == null) Material.PAPER else table.display!!)
                        .name(table.name)
                        .lore(CC.translate(listOf(
                            "",
                            "&7&l* &fPlugin: &a${table.name}",
                            "&7&l* &fRegistered Sub Tables: &a${table.tables.size}",
                            "&7&l* &fActive Table: &a${if (table.getActiveTable() != null) table.getActiveTable()!!.name else "Not Found"}",
                            "",
                            "&7Click here to view sub loot tables."
                        ))).build()
                }

                override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                    player.sendMessage(LootTablePlugin.instance.prefix("Now viewing all sub tables for table."))
                    PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
                    player.closeInventory()
                    LootSubTableListMenu(table).open(player)
                }
            }
        }
        return buttons
    }

}