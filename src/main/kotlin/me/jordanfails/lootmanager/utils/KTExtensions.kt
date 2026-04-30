package me.jordanfails.lootmanager.utils

import me.jordanfails.unify.utils.toTitleCase
import org.bukkit.inventory.ItemStack

fun ItemStack.getBetterDisplayName(): String {
    return if(this.itemMeta.displayName == null || this.itemMeta.displayName.isEmpty()) {
        this.type.name.toTitleCase()
    }else{
        this.itemMeta.displayName
    }
}

fun Boolean.toggle(): Boolean = !this