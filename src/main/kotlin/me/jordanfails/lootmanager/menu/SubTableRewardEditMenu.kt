package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.Reward
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.lootmanager.utils.RewardUtils
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.Button.Companion.playSuccess
import me.jordanfails.unify.menu.Menu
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
                .lore("")
                .lore("&a&lRelative Chance")
                .lore("&a${reward.chance}% &7(ABS: ${abs * 100}%)")
                .lore("")
                .lore("&b&lRarity")
                .lore(reward.rarity.displayName)
                .lore("")
                .lore("&c&lMinimum Amount")
                .lore("&c${reward.min}")
                .lore("")
                .lore("&6&lMaximum Amount")
                .lore("&6${reward.max}")
                .lore("")
                .lore("&e&lCost Amount")
                .lore("&e${reward.cost}")
                .lore("")
                .lore("&a&lCommand")
                .lore("&a${reward.command}")
                .lore("")
                .lore("&7[&aLeft Click&7] Give item")
                .lore("&7[&aRight Click&7] Edit reward")
                .lore("&7[&aShift Left&7] Delete reward")
                .lore("&7[&aShift Right&7] Edit rarity")
                .build()
        }

        override fun clicked(p: Player, slot: Int, clickType: ClickType, view: InventoryView) {
            when (clickType) {
                ClickType.SHIFT_LEFT -> RewardConfirmMenu(subTable, reward).open(p)
                ClickType.SHIFT_RIGHT -> RarityMenu(subTable, reward).open(p)
                ClickType.LEFT -> p.inventory.addItem(reward.getItemStack())
                ClickType.RIGHT -> openEditPrompt(p, reward)
                else -> {}
            }
        }
    }

    private fun openEditPrompt(player: Player, reward: Reward) {
        val actions = "setchance | setminamount | setmaxamount | setcost | setcommand | setmaxpulls"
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
        player.sendMessage(LootTablePlugin.instance.prefix("Action completed."))
        playSuccess(player)
        open(player)
    }
}