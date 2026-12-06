package com.staryo.campusmews.common.session

interface TokenStorage {
    fun read(): String?

    fun write(token: String)

    fun clear()
}
