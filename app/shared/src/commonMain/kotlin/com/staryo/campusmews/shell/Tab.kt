package com.staryo.campusmews.shell

enum class Tab(
    val needsAccount: Boolean,
) : Route {
    Collection(needsAccount = false),
    Camera(needsAccount = true),
    Map(needsAccount = false),
    Profile(needsAccount = true),
}
