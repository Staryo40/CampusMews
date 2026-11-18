package com.staryo.catgo.common.session

interface TokenStorage {
    fun read(): String?
    fun write(token: String)
    fun clear()
}
