package com.example.calorietracker.domain.model

enum class ActivityLevel(val coefficient: Double, val label: String) {
    SEDENTARY(1.2, "Сидячий образ жизни"),
    LIGHT(1.375, "Лёгкая активность (1-3 раза в неделю)"),
    MODERATE(1.55, "Средняя активность (3-5 раз в неделю)"),
    ACTIVE(1.725, "Высокая активность (6-7 раз в неделю)"),
    VERY_ACTIVE(1.9, "Экстремальная активность (спортсмены)")
}