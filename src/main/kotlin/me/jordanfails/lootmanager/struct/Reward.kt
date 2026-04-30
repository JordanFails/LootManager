package me.jordanfails.lootmanager.struct

import com.fasterxml.jackson.annotation.JsonIgnore
import me.jordanfails.unify.utils.ItemSerialization
import me.jordanfails.unify.utils.RandomUtil
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

data class Reward(
    var item: String = "",
    var chance: Double = 1.0,
    var rarity: Rarity = Rarity.COMMON,
    var cost: Int = 1000,
    var min: Int = 1,
    var max: Int = 1,
    var maxPulls: Int = -1,
    var timesPulled: Int = 0,
    var command: String = "",
    var data: RewardData = RewardData(RewardDataType.NONE),
    var showChance: Boolean? = true
) {
    @JsonIgnore
    private var itemStack: ItemStack? = null

    constructor(item: ItemStack) : this(
        item = ItemSerialization.serialize(item)!!,
        chance = 1.0,
        cost = 1000,
        rarity = Rarity.COMMON,
        command = "",
        min = item.amount,
        max = item.amount,
        maxPulls = -1,
        timesPulled = 0,
        data = RewardData(RewardDataType.NONE)
    ) {
        itemStack = ItemSerialization.deserialize(this.item)
    }

    constructor(item: String) : this() {
        this.item = item
    }

    @JsonIgnore
    fun getRandomizedAmountForGive(): Int = RandomUtil.getRandInt(min, max)

    @JsonIgnore
    fun handleGive(player: Player) {
        if (command.isNotEmpty()) {
            Bukkit.getServer().dispatchCommand(
                Bukkit.getConsoleSender(),
                command
                    .replace("{player}", player.name)
                    .replace("{amount}", getRandomizedAmountForGive().toString())
            )
            return
        }

        val i = getItemStack()
        i.amount = getRandomizedAmountForGive()


        //todo: make /claim better and make it its own plugin
//        if (PlayerUtils.isPlayerInventoryFull(player)) {
//            val collectionItem = CollectionItem(
//                CollectionType.MISCELLANEOUS,
//                System.currentTimeMillis(),
//                SerializedItemStack(i).get()
//            )
//            BinPlugin.getInstance().binManager.addItem(player, collectionItem)
//            return
//        }

        player.inventory.addItem(i)
    }

    @JsonIgnore
    fun getItemStack(): ItemStack {
        if (itemStack == null) itemStack = ItemSerialization.deserialize(item)
        return itemStack!!
    }

    @JsonIgnore
    fun setItemStack(itemStack: ItemStack) {
        this.itemStack = itemStack
    }
}