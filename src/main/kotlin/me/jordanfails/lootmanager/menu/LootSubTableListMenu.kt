package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.buttons.BackButton
import me.jordanfails.unify.menu.menus.menus.ConfirmMenu
import me.jordanfails.unify.menu.pagination.PaginatedBorderedMenu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import me.jordanfails.unify.utils.PlayerUtils
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack


class LootSubTableListMenu(
    val table: LootTable
): PaginatedBorderedMenu() {
    override fun getPrePaginatedTitle(player: Player): String {
        return "Active Sub Tables"
    }

    override fun getAllPagesButtons(player: Player): Map<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()
        var i = 0
        table.tables.forEach {
            buttons[i++] = object : Button() {
                override fun getButtonItem(player: Player): ItemStack {
                    return ItemBuilder(it.display!!).name(it.name).lore(CC.translate(listOf(
                        "&f * Active Table: ${if(table.getActiveTable() == it) "&a&lYES" else "&c&lNO"}",
                        "&f * Rewards: ${it.rewards.size}",
                        "",
                        "&7Left-Click to edit sub table loot",
                        "&7Shift-Left-Click to edit settings",
                        "&7Right-Click to remove sub table."
                    ))).build()
                }

                override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                    if(clickType == ClickType.LEFT) {
                        player.closeInventory()
                        SubTableRewardEditMenu(it).open(player)
                        player.sendMessage(LootTablePlugin.instance.prefix("You are now editing this sub-table loot."))
                        PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
                        return
                    }

                    if(clickType == ClickType.SHIFT_LEFT) {
                        player.closeInventory()
                        SubTableOptionMenu(table, it).open(player)
                        player.sendMessage(LootTablePlugin.instance.prefix("You are now editing this sub-table options."))
                        PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
                        return
                    }

                    if(clickType == ClickType.RIGHT) {
                        player.closeInventory()
                        ConfirmMenu(
                            titleText = "Confirm Table Deletion",
                        ) { confirmed ->
                            if(confirmed) {
                                table.tables.remove(it)
                            }
                        }.open(player)
                    }
                }
            }
        }

        return buttons
    }

    override fun getGlobalButtons(player: Player): Map<Int, Button>? {
        val buttons = mutableMapOf<Int, Button>()
        buttons[49] = BackButton("Loot Table List") { p ->
            p.sendMessage(LootTablePlugin.instance.prefix("&eReturning to loot table list..."))

            PlayerUtils.playSound(p, Sound.LEVEL_UP, 0.75F)
        }

        return buttons
    }

}