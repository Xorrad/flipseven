package me.mimic.flipseven

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
