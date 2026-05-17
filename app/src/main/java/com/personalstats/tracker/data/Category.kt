package com.personalstats.tracker.data

enum class Category(
    val key: String,
    val displayName: String,
    val unit: String,
    val iconName: String,
) {
    TOILET("TOILET", "Toilet", "gange", "wc"),
    WATER("WATER", "Vand", "dl", "water_drop"),
    NICOTINE_GUM("NICOTINE_GUM", "Nikotintyggegummi", "stk", "sports_rugby");

    companion object {
        fun fromKey(key: String) = entries.first { it.key == key }
    }
}
