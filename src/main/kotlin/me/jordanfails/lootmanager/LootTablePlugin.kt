package me.jordanfails.lootmanager

import co.aikar.commands.PaperCommandManager
import me.jordanfails.lootmanager.acf.LootTableCategoryResolver
import me.jordanfails.lootmanager.acf.LootTableResolver
import me.jordanfails.lootmanager.acf.SubLootTableResolver
import me.jordanfails.lootmanager.commands.LootManagerCommand
import me.jordanfails.lootmanager.struct.LootTableCategory
import me.jordanfails.unify.acf.CommandHandler
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.StringUtil
import org.bukkit.Material
import org.bukkit.plugin.java.JavaPlugin
import java.io.IOException

class LootTablePlugin : JavaPlugin() {

    companion object {
        lateinit var instance: LootTablePlugin
    }

    lateinit var lootTableHandler: LootTableHandler
    lateinit var acfCommandHandler: PaperCommandManager
    lateinit var commandHandler: CommandHandler

    override fun onEnable() {
        instance = this
        lootTableHandler = LootTableHandler(this.dataFolder.path)
        acfCommandHandler = PaperCommandManager(this)
        commandHandler = CommandHandler(acfCommandHandler)
        commandHandler.registerResolvers(
            LootTableCategoryResolver(),
            SubLootTableResolver(lootTableHandler),
            LootTableResolver(lootTableHandler)
        )

        commandHandler.registerCommands(
            LootManagerCommand(lootTableHandler)
        )

        this.lootTableHandler.addTable("TEST", Material.STONE)
    }

    override fun onDisable() {
        try {
            this.lootTableHandler.saveToDisk()
        }catch (e: IOException) {
            e.printStackTrace()
        }
    }

    fun prefix(string: String, vararg arguments: Any): String = CC.translate("&b&lLoot Manager &8➼ &f" + StringUtil.colorFormat(string, *arguments))
}
