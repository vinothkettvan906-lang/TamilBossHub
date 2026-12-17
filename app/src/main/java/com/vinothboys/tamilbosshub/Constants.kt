package com.vinothboys.tamilbosshub

/**
 * Central configuration constants.
 * Swap the Google Test AdMob IDs below with your live AdMob IDs before Play Store release
 * (and update `admob_app_id` in res/values/strings.xml to match).
 */
object Constants {
    // Live Google AdMob IDs
    const val ADMOB_APP_ID = "ca-app-pub-5188079514897026~9506982900"
    const val ADMOB_BANNER_ID = "ca-app-pub-5188079514897026/7810757853"
    const val ADMOB_INTERSTITIAL_ID = "ca-app-pub-5188079514897026/2505305330"

    // Content URLs
    const val BLOGGER_FEED_URL = "https://tamilbosstoday.blogspot.com/feeds/posts/default?alt=json&max-results=25"
    const val YOUTUBE_CHANNEL_URL = "https://www.youtube.com/channel/UCkmfLi47MnqmCg21yYhHq_A"
    const val PRIVACY_POLICY_URL = "https://tamilbosstoday.blogspot.com/p/privacy-policy.html"

    // SharedPreferences keys (local storage, no Firebase)
    const val PREFS_NAME = "tamilboss_hub_prefs"
    const val KEY_HIGH_SCORE = "quiz_high_score"
    const val KEY_TOTAL_POINTS = "quiz_total_points"
    const val KEY_QUIZZES_PLAYED = "quiz_games_played"
}
