package com.staryo.catgo.feature.account.service

import com.staryo.catgo.protocol.error.ErrorCode

class AccountRejected(val code: ErrorCode) : Exception(code.name)
