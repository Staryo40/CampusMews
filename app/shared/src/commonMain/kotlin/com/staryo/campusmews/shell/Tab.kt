package com.staryo.campusmews.shell

enum class Tab(val needsAccount: Boolean) : Route {
    Camera(needsAccount = true),
    Collection(needsAccount = false),
    Map(needsAccount = false),
    Profile(needsAccount = true),
}
