package me.jordanfails.lootmanager.utils

import me.jordanfails.lootmanager.struct.Reward
import java.util.concurrent.ThreadLocalRandom

object RewardUtils {

    fun getRandomReward(list: List<Reward>): Reward {
        val available = list.filter { it.timesPulled < it.maxPulls }
        val count = available.sumOf { it.chance }
        var rand = ThreadLocalRandom.current().nextDouble(0.0, count)
        for (reward in available) {
            rand -= reward.chance
            if (rand <= 0.0) return reward
        }

        if(available.isEmpty()) throw IllegalStateException("No rewards available to pull.")
        return available.last()
    }

    fun getPercentageCount(list: List<Reward>): Double =
        list.sumOf { it.chance }
}