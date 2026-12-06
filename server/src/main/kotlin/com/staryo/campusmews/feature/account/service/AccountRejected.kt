package com.staryo.campusmews.feature.account.service

import com.staryo.campusmews.protocol.error.ErrorCode

class AccountRejected(
    val code: ErrorCode,
) : Exception(code.name)
