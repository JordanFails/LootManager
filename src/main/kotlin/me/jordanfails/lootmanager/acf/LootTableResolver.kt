package me.jordanfails.lootmanager.acf

import co.aikar.commands.BukkitCommandCompletionContext
import co.aikar.commands.BukkitCommandExecutionContext
import co.aikar.commands.InvalidCommandArgument
import me.jordanfails.lootmanager.LootTableHandler
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.unify.utils.command.CommonCommandContext
import java.util.stream.Collectors

class LootTableResolver(
    val lootTableHandler: LootTableHandler
) : CommonCommandContext<LootTable> (
    "parentTables",
    LootTable::class.java,
) {
    override fun getContext(arg: BukkitCommandExecutionContext?): LootTable? {
        val arg = arg?.popFirstArg() ?: return null
        val lootTable = lootTableHandler.findLootTable(arg) ?:
            throw InvalidCommandArgument("&cA loot table with the name &e\"$arg\"&c does not exist!")

        return lootTable
    }

    override fun getCompletions(context: BukkitCommandCompletionContext): Collection<String> {
        return lootTableHandler.tables.stream().map { it.name }.collect(Collectors.toList())
    }
}