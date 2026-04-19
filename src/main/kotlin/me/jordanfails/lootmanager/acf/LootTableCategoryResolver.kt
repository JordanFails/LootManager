package me.jordanfails.lootmanager.acf

import co.aikar.commands.BukkitCommandCompletionContext
import co.aikar.commands.BukkitCommandExecutionContext
import co.aikar.commands.InvalidCommandArgument
import me.jordanfails.lootmanager.struct.LootTableCategory
import me.jordanfails.unify.utils.command.CommonCommandContext
import java.util.stream.Collectors

class LootTableCategoryResolver : CommonCommandContext<LootTableCategory> (
    "parentCategories",
    LootTableCategory::class.java,
) {
    override fun getContext(arg: BukkitCommandExecutionContext?): LootTableCategory? {
        val arg = arg?.popFirstArg() ?: return null
        val lootTable = LootTableCategory.getByName(arg) ?:
        throw InvalidCommandArgument("&cA loot table category with the name &e\"$arg\"&c does not exist!")

        return lootTable
    }

    override fun getCompletions(context: BukkitCommandCompletionContext): Collection<String> {
        return LootTableCategory.entries.stream().map { it.internalName }.collect(Collectors.toList())
    }
}