package me.jordanfails.lootmanager.struct

import com.fasterxml.jackson.annotation.JsonIgnore
import org.bukkit.ChatColor

data class RewardData(
    var type: RewardDataType? = null,
    var color: ChatColor? = null
) {
    constructor(type: RewardDataType) : this(
        type = type,
        color = ChatColor.GRAY
    )

    fun setDisplay(type: RewardDataType) { this.type = type }
    fun setChatColor(c: ChatColor) { this.color = c }

    @JsonIgnore
    fun displayTheString(): String = color?.let { "$it${ChatColor.BOLD}${type?.display}" } ?: type?.display.orEmpty()
}