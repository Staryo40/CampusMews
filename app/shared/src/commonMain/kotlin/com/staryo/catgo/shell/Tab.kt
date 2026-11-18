package com.staryo.catgo.shell

enum class Tab(val needsAccount: Boolean) : Route {
    Camera(needsAccount = true),
    Collection(needsAccount = false),
    Map(needsAccount = false),
    Profile(needsAccount = true),
}
