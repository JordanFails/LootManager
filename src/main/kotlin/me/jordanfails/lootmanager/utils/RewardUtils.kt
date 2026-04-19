package me.jordanfails.lootmanager.utils

import me.jordanfails.lootmanager.struct.Reward
import java.util.concurrent.ThreadLocalRandom

object RewardUtils {

    fun getRandomReward(list: List<Reward>): Reward {
        val count = list.sumOf { it.chance }
        var rand = ThreadLocalRandom.current().nextDouble(0.0, count)
        for (reward in list) {
            rand -= reward.chance
            if (rand <= 0.0) return reward
        }
        return list.last()
    }

    fun getPercentageCount(list: List<Reward>): Double =
        list.sumOf { it.chance }
}