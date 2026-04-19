package me.jordanfails.lootmanager.commands

import co.aikar.commands.BaseCommand
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Name
import co.aikar.commands.annotation.Subcommand
import me.jordanfails.lootmanager.LootTableHandler
import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.menu.TableCategoryMenu
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.lootmanager.struct.LootTableCategory
import me.jordanfails.lootmanager.struct.Reward
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.lootmanager.utils.getBetterDisplayName
import me.jordanfails.unify.utils.PlayerUtils
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@CommandAlias("lootmanager|lm|loottable|loot|lt")
@CommandPermission("command.lootmanager")
class LootManagerCommand(
    val lootTableHandler: LootTableHandler
) : BaseCommand() {
    @Default
    fun onDefault(player: Player) {
        if(lootTableHandler.tables.isEmpty()) {
            player.sendMessage(LootTablePlugin.instance.prefix("&cThere are no loot tables registered!"))
            PlayerUtils.playSound(player, Sound.ANVIL_BREAK, 0.75F)
            return
        }
        player.sendMessage(LootTablePlugin.instance.prefix("&aYou are now viewing all current loot tables!"))
        PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
        TableCategoryMenu().open(player)

    }

    @Subcommand("createsub")
    @CommandCompletion("@parentTables")
    fun onCreate(player: Player, @Name("parent") parent: LootTable, @Name("name")name: String) {
        if(lootTableHandler.findSubTableForTable(parent, name) != null) {
            player.sendMessage(LootTablePlugin.instance.prefix("&cA sub-loot table for this table already exists!"))
            PlayerUtils.playSound(player, Sound.ANVIL_BREAK, 0.75F)
            return
        }

        val subTable = SubLootTable(parent, name, Material.GRASS)
        PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
        player.sendMessage(LootTablePlugin.instance.prefix("&aYou have successfully created a new sub-loot table for &f${parent.name}&a!"))
    }

    @Subcommand("addreward")
    @CommandCompletion("@parentTables @subLootTables")
    fun onAddReward(player: Player, @Name("parent") parent: LootTable, @Name("subloottable") subLootTable: SubLootTable) {
        val itemStack = player.itemInHand
        if(itemStack == null || itemStack.type == Material.AIR) {
            player.sendMessage(LootTablePlugin.instance.prefix("&cYou must be holding an item to add a reward!"))
            PlayerUtils.playSound(player, Sound.ANVIL_BREAK, 0.75F)
            return
        }

        subLootTable.addReward(Reward(itemStack))
        player.sendMessage(LootTablePlugin.instance.prefix("&aYou have successfully added ${itemStack.getBetterDisplayName()} as a reward to &f${subLootTable.name}&a!"))
        PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F);
    }

    @Subcommand("setcategory")
    @CommandCompletion("@parentTables @subLootTables")
    fun onSetCategory(player: CommandSender, @Name("table")table: LootTable, @Name("category")category: LootTableCategory) {
        if(table.category == category) {
            player.sendMessage(LootTablePlugin.instance.prefix("&cThis loot table is already in the &f${category.display}&c category!"))
            if(player is Player) {
                PlayerUtils.playSound(player, Sound.ANVIL_BREAK, 0.75F)
            }
            return
        }

        table.category = category
        player.sendMessage(LootTablePlugin.instance.prefix("&aYou have successfully set the category of &f${table.name}&a to &f${category.display}&a!"))
        if(player is Player) {
            PlayerUtils.playSound(player, Sound.LEVEL_UP, 0.75F)
        }
    }
}
