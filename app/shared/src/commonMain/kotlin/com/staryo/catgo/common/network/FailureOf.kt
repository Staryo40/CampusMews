package com.staryo.catgo.common.network

fun failureOf(e: ApiException): Failure = if (e.status == null) Failure.Unreachable else Failure.Rejected(e.code)
