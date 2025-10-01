package com.example.ringsiderevolution.data.firebase

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.example.ringsiderevolution.utils.Constants
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthService @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) {

    // ===== ESTADO ACTUAL =====

    fun getCurrentUser(): FirebaseUser? = firebaseAuth.currentUser
    fun isUserLoggedIn(): Boolean = firebaseAuth.currentUser != null
    fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid
    fun getCurrentUserEmail(): String? = firebaseAuth.currentUser?.email
    fun isCurrentUserAnonymous(): Boolean = firebaseAuth.currentUser?.isAnonymous ?: false

    // ===== AUTENTICACIÓN CON EMAIL =====

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            if (password.length < Constants.MIN_PASSWORD_LENGTH) {
                return Result.failure(Exception("La contraseña debe tener al menos ${Constants.MIN_PASSWORD_LENGTH} caracteres"))
            }

            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error en autenticación"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            if (password.length < Constants.MIN_PASSWORD_LENGTH) {
                return Result.failure(Exception("La contraseña debe tener al menos ${Constants.MIN_PASSWORD_LENGTH} caracteres"))
            }

            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error al crear usuario"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== AUTENTICACIÓN CON GOOGLE (CAMBIO DE API) =====

    /**
     * Inicia sesión con Google usando Credential Manager API (nuevo método)
     * @param context Contexto de la aplicación
     * @param serverClientId El Web Client ID de tu proyecto Firebase (lo obtienes de google-services.json)
     */
    suspend fun signInWithGoogle(context: Context, serverClientId: String): Result<FirebaseUser> {
        return try {
            val credentialManager = CredentialManager.create(context)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                request = request,
                context = context
            )

            val credential = result.credential
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val googleIdToken = googleIdTokenCredential.idToken

            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
            val authResult = firebaseAuth.signInWithCredential(firebaseCredential).await()

            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error en autenticación con Google"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== AUTENTICACIÓN ANÓNIMA =====

    suspend fun signInAnonymously(): Result<FirebaseUser> {
        return try {
            val authResult = firebaseAuth.signInAnonymously().await()
            val user = authResult.user
            if (user != null) {
                Result.success(user)
            } else {
                Result.failure(Exception("Error en login anónimo"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ===== RESTO DE MÉTODOS =====

    suspend fun sendPasswordReset(email: String): Result<Unit> {
        return try {
            firebaseAuth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(newPassword: String): Result<Unit> {
        return try {
            if (newPassword.length < Constants.MIN_PASSWORD_LENGTH) {
                return Result.failure(Exception("La contraseña debe tener al menos ${Constants.MIN_PASSWORD_LENGTH} caracteres"))
            }

            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                currentUser.updatePassword(newPassword).await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("No hay usuario autenticado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun signOut() {
        firebaseAuth.signOut()
    }

    suspend fun deleteCurrentUser(): Result<Unit> {
        return try {
            val currentUser = firebaseAuth.currentUser
            if (currentUser != null) {
                currentUser.delete().await()
                Result.success(Unit)
            } else {
                Result.failure(Exception("No hay usuario autenticado"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


}