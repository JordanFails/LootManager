package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTableHandler
import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.Rarity
import me.jordanfails.lootmanager.struct.Reward
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.Menu
import me.jordanfails.unify.utils.ItemBuilder
import me.jordanfails.unify.utils.PlayerUtils
import me.jordanfails.unify.utils.sendMessage
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack

class RarityMenu(
    val subLootTable: SubLootTable,
    val reward: Reward
) : Menu("Select A Rarity") {

    override fun getTitle(player: Player): String {
        return "Select a Rarity"
    }

    override fun getButtons(player: Player): Map<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()
        var i = 0
        Rarity.entries.forEach { rarity ->
            buttons[i++] = object : Button() {
                override fun getButtonItem(player: Player): ItemStack {
                    return ItemBuilder(Material.WOOL)
                        .data(rarity.color.data.toShort())
                        .name(rarity.displayName)
                        .build()
                }

                override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                    reward.rarity = rarity
                    player.closeInventory()
                    SubTableRewardEditMenu(subLootTable).open(player)
                    player.sendMessage(LootTablePlugin.instance.prefix("Your current loot manager action has been completed! &7(&fRarity Selected: ${rarity.displayName}&7)"))
                    PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
                }
            }
        }
        return buttons
    }
}