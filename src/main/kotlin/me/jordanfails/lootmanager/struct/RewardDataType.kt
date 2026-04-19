package me.jordanfails.lootmanager.struct

enum class RewardDataType(s: String) {
    NONE(""),
    OP("[OP]"),
    NEW_UPDATE("[NEW UPDATE]"),
    RARE("[RARE]"),
    RETURN("[RETURN]"),
    SUPER_RARE("[INSANELY RARE]"),
    AMOUNT_PER_MAP("[%amount%x A MAP]"),
    UNLIMITED("[UNLIMITED]"),
    NEW("[NEW]");

    val display: String = s
}