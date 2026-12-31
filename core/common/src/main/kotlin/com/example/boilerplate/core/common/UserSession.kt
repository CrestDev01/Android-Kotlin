package com.example.boilerplate.core.common

/** Who is signed in. Implemented by the auth feature, so other features need not depend on it. */
interface UserSession {
    val currentUserId: String?
}
