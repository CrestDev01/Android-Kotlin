package com.example.boilerplate.feature.auth.data

import com.example.boilerplate.feature.auth.domain.AuthError
import com.example.boilerplate.feature.auth.domain.AuthResult
import com.example.boilerplate.feature.auth.domain.User
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Provider

internal class FirebaseAuthRepository
    @Inject
    constructor(
        private val auth: Provider<FirebaseAuth>,
        private val firestore: Provider<FirebaseFirestore>,
    ) : SessionAuthRepository {
        override val currentUserId: String? get() = auth.get().currentUser?.uid

        override val currentUser: Flow<User?> =
            callbackFlow {
                val listener =
                    FirebaseAuth.AuthStateListener { state ->
                        trySend(
                            state.currentUser?.let {
                                User(it.uid, it.displayName.orEmpty(), it.email.orEmpty())
                            },
                        )
                    }
                auth.get().addAuthStateListener(listener)
                awaitClose { auth.get().removeAuthStateListener(listener) }
            }

        override suspend fun signIn(
            email: String,
            password: String,
        ): AuthResult = attempt { auth.get().signInWithEmailAndPassword(email, password).await() }

        override suspend fun signUp(
            name: String,
            email: String,
            password: String,
        ): AuthResult =
            attempt {
                val result = auth.get().createUserWithEmailAndPassword(email, password).await()
                val user = checkNotNull(result.user)
                // Not awaited: creating the account already leaves this screen, which would cancel
                // us. Firestore keeps the write and retries it when the network returns.
                user.updateProfile(userProfileChangeRequest { displayName = name })
                firestore
                    .get()
                    .collection("users")
                    .document(user.uid)
                    .set(mapOf("name" to name, "email" to email))
            }

        override fun signOut() = auth.get().signOut()

        private suspend fun attempt(block: suspend () -> Unit): AuthResult =
            try {
                block()
                AuthResult.Success
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                AuthResult.Failure(e.toAuthError())
            }

        private fun Exception.toAuthError() =
            when (this) {
                is FirebaseAuthInvalidCredentialsException, is FirebaseAuthInvalidUserException ->
                    AuthError.InvalidCredentials

                is FirebaseAuthUserCollisionException -> AuthError.EmailInUse

                is FirebaseNetworkException -> AuthError.Network

                else -> AuthError.Unknown
            }
    }
