package me.jordanfails.lootmanager.menu

import me.jordanfails.lootmanager.LootTablePlugin
import me.jordanfails.lootmanager.struct.LootTable
import me.jordanfails.lootmanager.struct.SubLootTable
import me.jordanfails.unify.menu.Button
import me.jordanfails.unify.menu.buttons.BackButton
import me.jordanfails.unify.menu.menus.menus.BorderedMenu
import me.jordanfails.unify.utils.CC
import me.jordanfails.unify.utils.ItemBuilder
import me.jordanfails.unify.utils.prompt.InputPrompt
import me.jordanfails.unify.utils.toTitleCase
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.inventory.ClickType
import org.bukkit.inventory.InventoryView
import org.bukkit.inventory.ItemStack

class SubTableOptionMenu(
    val parent: LootTable,
    val editing: SubLootTable
): BorderedMenu(){

    override fun getTitle(player: Player): String {
        return "${parent.name} Options"
    }

    override fun size(buttons: Map<Int, Button>): Int {
        return 9 * 3
    }

    override fun getContentButtons(player: Player): MutableMap<Int, Button> {
        val buttons = mutableMapOf<Int, Button>()
        buttons[11] = object : Button() {
            override fun getButtonItem(player: Player): ItemStack {
                return ItemBuilder(Material.PAPER)
                    .name(CC.translate("&b&lRename Internal Name"))
                    .lore(CC.translate(listOf(
                        "&7Current Internal Name: &f${parent.name}",
                        "&7Click here to edit sub-tables internal name."
                    ))).build()
            }

            override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                player.closeInventory()
                InputPrompt()
                    .withText(LootTablePlugin.instance.prefix("Type a new internal name or 'cancel' to abort."))
                    .withRegex(Regex("[a-zA-Z0-9]+"))
                    .onFail { player.sendMessage(LootTablePlugin.instance.prefix("&cOnly A-Z/0-9 characters allowed.")) }
                    .acceptInput { input ->
                        when {
                            LootTablePlugin.instance.lootTableHandler!!.findSubTableForTable(parent, input) != null ->
                                player.sendMessage(LootTablePlugin.instance.prefix("&cThis name is already taken."))
                            else -> {
                                editing.name = input.uppercase()
                                player.sendMessage(LootTablePlugin.instance.prefix("Name updated!"))
                                playSuccess(player)
                            }
                        }
                    }
                    .start(player)
            }
        }


        buttons[13] = object : Button() {
            override fun getButtonItem(player: Player): ItemStack {
                return ItemBuilder(parent.display!!)
                    .name(CC.translate("&3&lChange Material"))
                    .lore(CC.translate(listOf(
                        "&7Current Material: &f${editing.display!!.name.toTitleCase()}",
                        "",
                        "&7Click here to edit sub-tables material."
                    ))).build()
            }

            override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                player.closeInventory()
                InputPrompt()
                    .withText("&7Type a valid Minecraft material name (e.g. &fDIAMOND_SWORD&7).")
                    .withRegex(Regex("[A-Z0-9_]+"), caseInsensitive = true)
                    .onFail { player.sendMessage(LootTablePlugin.instance.prefix("&cOnly A-Z, 0-9, and underscores are allowed.")) }
                    .acceptInput { input ->
                        val material = Material.matchMaterial(input)
                        if (material == null) {
                            player.sendMessage(LootTablePlugin.instance.prefix("&c'$input' is not a valid material."))
                        } else {
                            parent.display = material
                            playSuccess(player)
                            player.sendMessage(LootTablePlugin.instance.prefix("&aMaterial updated to &e${material.name.toTitleCase()}&a!"))
                        }
                    }
                    .start(player)
            }
        }


        buttons[15] = object : Button() {
            override fun getButtonItem(player: Player): ItemStack {
                return ItemBuilder(if(parent.getActiveTable() == editing) Material.REDSTONE_TORCH_ON else Material.REDSTONE_TORCH_OFF)
                    .name(CC.translate("&d&lActive Table"))
                    .lore(CC.translate(listOf(
                        "&7Active Table: &f${if(parent.getActiveTable() == editing) "&a&lACTIVE" else "&c&lINACTIVE"}",
                        "",
                        "&7Click here to toggle the loot-tables action."
                    ))).build()
            }

            override fun clicked(player: Player, slot: Int, clickType: ClickType, view: InventoryView) {
                if(parent.getActiveTable() != null) {
                    parent.getActiveTable()!!.isActive = false
                    editing.isActive = true
                    player.sendMessage(LootTablePlugin.instance.prefix("${editing.name} has been &aenabled&f."))
                    playSuccess(player)
                }
            }
        }

        buttons[22] = BackButton("Loot Table List") {
            player.closeInventory()
            LootSubTableListMenu(parent).open(player)
        }


        return buttons
    }
}