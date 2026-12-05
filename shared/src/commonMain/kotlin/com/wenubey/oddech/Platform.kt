package com.wenubey.oddech

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
