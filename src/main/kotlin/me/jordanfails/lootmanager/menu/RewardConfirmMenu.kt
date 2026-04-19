package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.struct.Reward
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.Menu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import org.bukkit.Material
import org.bukkit.entity.Player

class RewardConfirmMenu(
    val subTable: SubLootTable,
    val reward: Reward
): Menu() {

    override fun getTitle(player: Player): String {
        return "Confirm Item Deletion"
    }

    override fun getButtons(player: Player): Map<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()
        val confirmItem = ItemBuilder(Material.STAINED_GLASS_PANE)
            .data(5)
            .lore(
                CC.translate(listOf(
                    "&a&lConfirm Item Deletion",
                    "",
                    "&7Click here to &aconfirm&7 the process."
                ))
            ).build()
    }
}