package com.raihan.compass

/** Things you will probably want to edit live here. */
object AppConfig {
    // ---- Developer card (Settings > About the developer) ----
    const val DEVELOPER_NAME = "Muhammed Raihan"
    val developerLines = listOf(
        "Hi! I love building cute, useful apps with Material You.",
        "This compass is made with care, smooth physics and a lot of tiny details.",
        "Thanks for using it. Your support means the world!",
    )
    const val GITHUB_PROFILE = "https://github.com/raihan-dev404"

    // ---- Update checker (reads the latest GitHub Release) ----
    // CHANGE UPDATE_REPO_NAME to the repo where you publish releases.
    // Release tag example: v1.1.0 (attach the .apk to the release and write
    // your "what's new" text in the release description).
    const val UPDATE_REPO_OWNER = "raihan-dev404"
    const val UPDATE_REPO_NAME = "compass-app"
}
