package com.staryo.campusmews.common.session

// id: what the server calls it
enum class SignInProvider(
    val id: String,
) {
    Google("google"),
    GitHub("github"),
}
