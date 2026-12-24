package com.brain30.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
