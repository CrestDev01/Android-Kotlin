package com.example.boilerplate.feature.auth.data

import com.example.boilerplate.core.common.UserSession
import com.example.boilerplate.feature.auth.domain.AuthRepository

/** One object answers both "sign me in" and "who is signed in", so the two cannot disagree. */
internal interface SessionAuthRepository :
    AuthRepository,
    UserSession
