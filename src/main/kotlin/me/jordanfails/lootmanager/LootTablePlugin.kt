package me.jordanfails.lootmanager

import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.StringUtil
import org.bukkit.plugin.java.JavaPlugin

class LootTablePlugin : JavaPlugin() {

    companion object {
        lateinit var instance: LootTablePlugin
    }

    var lootTableHandler: LootTableHandler? = null

    override fun onEnable() {
        instance = this
        lootTableHandler = LootTableHandler(this.dataFolder.path)
    }

    override fun onDisable() {
        // Plugin shutdown logic
    }

    fun prefix(string: String, vararg arguments: Any): String = CC.translate("&b&lLoot Manager &8➼ &f" + StringUtil.colorFormat(string, *arguments))
}
