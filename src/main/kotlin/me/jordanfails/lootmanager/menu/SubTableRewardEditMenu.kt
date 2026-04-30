package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.Reward
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.lootmanager.utils.RewardUtils
import me.jordanfails.lootmanager.utils.toggle
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.Button.Companion.playSuccess
import me.jordanfails.unify.menu.Menu
import me.jordanfails.unify.menu.menus.menus.ConfirmMenu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import me.jordanfails.unify.utils.prompt.InputPrompt
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack

class SubTableRewardEditMenu(
    private val subTable: SubLootTable
) : Menu("${subTable.table?.name}: Editing Sub Table: ${subTable.name}") {

    override fun getMinSize(): Int = 54

    override fun getButtons(player: Player): Map<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()

        subTable.rewards.forEachIndexed { index, reward ->
            buttons[index] = rewardButton(reward)
        }

        buttons[49] = backButton()

        return buttons
    }

    private fun rewardButton(reward: Reward) = object : Button() {
        override fun getButtonItem(p: Player): ItemStack {
            val totalChance = RewardUtils.getPercentageCount(subTable.rewards)
            val abs = if (totalChance != 0.0) reward.chance / totalChance else 0.0

            return ItemBuilder(reward.getItemStack().clone())
                .lore(
                    CC.translate(listOf(
                        "",
                        "&a&lRelative Chance",
                        "&a${reward.chance}% &7(ABS:&f ${abs * 100}%)",
                        "",
                        "&b&lRarity",
                        reward.rarity.displayName,
                        "",
                        "&c&lMinimum Amount",
                        "&c${reward.min}",
                        "",
                        "&a&lMaximum Amount",
                        "&c${reward.max}",
                        "",
                        "&e&lCost To Buy",
                        "&e${reward.cost}",
                        "",
                        "&a&lCommand",
                        reward.command.ifEmpty { "&cN/A" },
                        "",
                        "&d&lStock",
                        "&d${reward.maxPulls} &7(Times Pulled: &f${reward.timesPulled}&7)",
                        "   ${if(reward.maxPulls == -1) "&a&lInfinite Pulls" else "&7Pulls Remaining: &f${reward.maxPulls - reward.timesPulled}"}",
                        "",
                        "&aLeft-Click to give yourself the item",
                        "&6Right-Click to edit item",
                        "&eShift-Left-Click to delete reward",
                        "&bShift-Right-Click to edit rarity",

                    ))
                )
                .build()
        }

        override fun clicked(p: Player, slot: Int, clickType: ClickType, view: InventoryView) {
            when (clickType) {
                ClickType.SHIFT_LEFT -> ConfirmMenu("Confirm Item Deletion", mutableListOf(), true) { confirm ->
                    if(confirm) {
                        subTable.removeReward(reward)
                        SubTableRewardEditMenu(subTable).open(p)
                    }else{
                        SubTableRewardEditMenu(subTable).open(p)
                    }
                }.open(p)
                ClickType.SHIFT_RIGHT -> RarityMenu(subTable, reward).open(p)
                ClickType.LEFT -> p.inventory.addItem(reward.getItemStack())
                ClickType.RIGHT -> openEditPrompt(p, reward)
                else -> {}
            }
        }
    }

    private fun openEditPrompt(player: Player, reward: Reward) {
        val actions = "setchance | setminamount | setmaxamount | setcost | setcommand | setmaxpulls | toggleviewchance"
        InputPrompt()
            .withText(LootTablePlugin.instance.prefix("Type an action + value (e.g. &fsetchance 50.0&7)\n&7Actions: $actions"))
            .acceptInput { input ->
                val words = input.trim().split(" ")
                if (words.size < 2) {
                    player.sendMessage(LootTablePlugin.instance.prefix("&cProvide an action and a value. e.g. &fsetchance 50.0"))
                    return@acceptInput
                }

                val action = words[0].lowercase()
                val arg = words[1]

                when (action) {
                    "setchance" -> arg.toDoubleOrNull()
                        ?.let { reward.chance = it; complete(player) }
                        ?: player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid number."))

                    "setminamount" -> arg.toIntOrNull()
                        ?.let { reward.min = it; complete(player) }
                        ?: player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid number."))

                    "setmaxamount" -> arg.toIntOrNull()
                        ?.let { reward.max = it; complete(player) }
                        ?: player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid number."))

                    "setcost" -> arg.toIntOrNull()
                        ?.let { reward.cost = it; complete(player) }
                        ?: player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid number."))

                    "setmaxpulls" -> arg.toIntOrNull()
                        ?.let { reward.maxPulls = it; complete(player) }
                        ?: player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid number."))

                    "setcommand" -> {
                        reward.command = words.drop(1).joinToString(" ")
                        complete(player)
                    }

                    "toggleviewchance" -> {
                        reward.showChance = reward.showChance!!.toggle()
                        complete(player)
                    }

                    else -> player.sendMessage(LootTablePlugin.instance.prefix("&cInvalid action. Valid: $actions"))
                }
            }
            .start(player)
    }

    private fun backButton() = object : Button() {
        override fun getButtonItem(p: Player): ItemStack =
            ItemBuilder(Material.ARROW)
                .name("&bGo Back")
                .lore("&7Go back to select a new sub table.")
                .build()

        override fun clicked(p: Player, slot: Int, clickType: ClickType, view: InventoryView) {
            LootSubTableListMenu(subTable.table!!).open(p)
        }
    }

    override fun acceptsInsertedItem(player: Player, itemStack: ItemStack, slot: Int): Boolean = true
    override fun acceptsShiftClickedItem(player: Player, itemStack: ItemStack): Boolean = true

    override fun onBackgroundClick(player: Player, slot: Int, clickType: ClickType): Boolean {
        val item = player.itemOnCursor.takeIf { it.type != Material.AIR }
            ?: player.inventory.itemInHand.takeIf { it.type != Material.AIR }
            ?: return false

        subTable.addReward(Reward(item))
        player.sendMessage(
            LootTablePlugin.instance.prefix(
                "Added &f${item.itemMeta?.displayName ?: item.type.name}&7 as a new reward."
            )
        )
        playSuccess(player)
        open(player)
        return true
    }

    private fun complete(player: Player) {
        player.sendMessage(LootTablePlugin.instance.prefix("&aAction completed."))
        playSuccess(player)
        open(player)
    }
}