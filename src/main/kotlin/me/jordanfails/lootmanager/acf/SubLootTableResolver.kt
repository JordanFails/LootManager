package me.jordanfails.lootmanager.acf

import co.aikar.commands.BukkitCommandCompletionContext
import co.aikar.commands.BukkitCommandExecutionContext
import co.aikar.commands.InvalidCommandArgument
import me.jordanfails.lootmanager.LootTableHandler
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.unify.utils.command.CommonCommandContext
import java.util.Collections
import java.util.stream.Collectors

class SubLootTableResolver(
    private val lootTableHandler: LootTableHandler
) : CommonCommandContext<SubLootTable>(
    "subLootTables",
    SubLootTable::class.java,
) {
    override fun getContext(arg: BukkitCommandExecutionContext?): SubLootTable? {
        val subTableName = arg?.popFirstArg() ?: return null
        val parent = arg.getResolvedArg("parent", LootTable::class.java) as? LootTable
            ?: throw InvalidCommandArgument("&cYou must provide a valid parent loot table first!")

        return lootTableHandler.findSubTableForTable(parent, subTableName)
            ?: throw InvalidCommandArgument("&cA sub-loot table with the name &e\"$subTableName\"&c does not exist for &e\"${parent.name}\"&c!")
    }

    override fun getCompletions(context: BukkitCommandCompletionContext): Collection<String> {
        val parent = try {
            context.getContextValueByName(LootTable::class.java, "parent")
        } catch (_: InvalidCommandArgument) {
            null
        } ?: return Collections.emptyList()

        return lootTableHandler.getSubTablesForTable(parent)
            .stream()
            .map { it.name }
            .collect(Collectors.toList())
    }
}
