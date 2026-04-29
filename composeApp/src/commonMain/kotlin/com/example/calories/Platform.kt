package com.example.calories

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform