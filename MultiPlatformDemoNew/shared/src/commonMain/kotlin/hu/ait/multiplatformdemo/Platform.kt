package hu.ait.multiplatformdemo

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
