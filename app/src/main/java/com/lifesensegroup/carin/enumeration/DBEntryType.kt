package com.lifesensegroup.carin.enumeration

enum class DBEntryType(val value: String) {
    MeasuringDayStarted("measuringDay_started"),
    MeasuringDayFinished("measuringDay_finished"),
    MeasuringDayStopped("measuringDay_stopped"),
    Leak("leak"),
    Drink("drink"),
    Dry("dry"),
    Video("video"),
    AppInstalled("app_installed"),
    AppUpdated("app_updated"),
    Progress("progress"),
    SentimentStart("sentimentStart"),
    SentimentEnd("sentimentEnd"),
    ChallengeResult("challenge_result")
}