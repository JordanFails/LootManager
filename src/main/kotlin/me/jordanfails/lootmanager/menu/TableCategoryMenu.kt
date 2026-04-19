package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.LootTableCategory
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.pagination.PaginatedBorderedMenu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack

class TableCategoryMenu : PaginatedBorderedMenu() {
    override fun getPrePaginatedTitle(player: Player): String {
        return "&7All Registered Types (&f${LootTablePlugin.instance.lootTableHandler!!.tables.size}&7)"
    }

    override fun getAllPagesButtons(player: Player): Map<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()
        var i = 0;
        LootTableCategory.entries.forEach { category ->
            buttons[i++] = object : Button() {
                override fun getButtonItem(player: Player): ItemStack {
                    return ItemBuilder(Material.CHEST)
                        .name(CC.translate(category.display))
                        .lore(CC.translate(listOf(
                            "",
                            "&f* Registered Loot Tables: ${LootTablePlugin.instance.lootTableHandler!!.tables.stream().filter { table -> (table.category == category) }.count()}",
                            "",
                            "&7Left-Click to view all",
                            "&7loot tables of this category."
                        ))).build()
                }

                override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                    player.closeInventory()
                    TableListMenu(category).open(player)
                }
            }
        }

        return buttons
    }

    override fun size(buttons: Map<Int, Button>): Int {
        return 9 * 3
    }
}