package com.example.data

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(private val context: Context) {

    private var authInstance: FirebaseAuth? = null

    private val _isConfigured = MutableStateFlow(false)
    val isConfigured: StateFlow<Boolean> = _isConfigured.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private var authListener: FirebaseAuth.AuthStateListener? = null

    init {
        initializeAuth()
    }

    fun initializeAuth(): Boolean {
        try {
            var app: FirebaseApp? = if (FirebaseApp.getApps(context).isNotEmpty()) {
                FirebaseApp.getInstance()
            } else {
                null
            }

            if (app == null) {
                try {
                    app = FirebaseApp.initializeApp(context)
                } catch (e: Throwable) {
                    Log.d("FirebaseAuthManager", "Standard google-services.json not found: ${e.message}")
                }
            }

            if (app == null) {
                // Check if API keys/Project ID were provided in BuildConfig
                val apiKey = getBuildConfigValue("FIREBASE_API_KEY")?.takeIf {
                    it.isNotBlank() && it != "DEFAULT_FIREBASE_API_KEY"
                }
                val appId = getBuildConfigValue("FIREBASE_APP_ID")?.takeIf {
                    it.isNotBlank() && it != "DEFAULT_FIREBASE_APP_ID"
                }
                val projectId = getBuildConfigValue("FIREBASE_PROJECT_ID")?.takeIf {
                    it.isNotBlank() && it != "DEFAULT_FIREBASE_PROJECT_ID"
                }

                if (!apiKey.isNullOrBlank() && !appId.isNullOrBlank()) {
                    val builder = FirebaseOptions.Builder()
                        .setApiKey(apiKey)
                        .setApplicationId(appId)
                    if (!projectId.isNullOrBlank()) {
                        builder.setProjectId(projectId)
                    }
                    app = FirebaseApp.initializeApp(context, builder.build())
                }
            }

            if (app != null) {
                val firebaseAuth = FirebaseAuth.getInstance(app)
                authInstance = firebaseAuth
                _currentUser.value = firebaseAuth.currentUser
                _isConfigured.value = true

                authListener?.let { firebaseAuth.removeAuthStateListener(it) }
                val listener = FirebaseAuth.AuthStateListener { fa ->
                    _currentUser.value = fa.currentUser
                }
                firebaseAuth.addAuthStateListener(listener)
                authListener = listener
                return true
            } else {
                authInstance = null
                _isConfigured.value = false
                return false
            }
        } catch (e: Throwable) {
            Log.w("FirebaseAuthManager", "Firebase initialization error: ${e.message}")
            authInstance = null
            _isConfigured.value = false
            return false
        }
    }

    private fun getBuildConfigValue(fieldName: String): String? {
        return try {
            val clazz = Class.forName("com.example.BuildConfig")
            val field = clazz.getField(fieldName)
            field.get(null) as? String
        } catch (_: Throwable) {
            null
        }
    }

    fun refresh(): Boolean {
        return initializeAuth()
    }

    fun clearError() {
        _authError.value = null
    }

    fun getWebClientId(): String {
        // 1. Check BuildConfig field GOOGLE_WEB_CLIENT_ID or FIREBASE_WEB_CLIENT_ID
        val fromBuildConfig = getBuildConfigValue("GOOGLE_WEB_CLIENT_ID")
            ?: getBuildConfigValue("FIREBASE_WEB_CLIENT_ID")
        if (!fromBuildConfig.isNullOrBlank() && !fromBuildConfig.startsWith("DEFAULT_")) {
            return fromBuildConfig
        }

        // 2. Check Android resource generated by Google Services plugin
        try {
            val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
            if (resId != 0) {
                val fromRes = context.getString(resId)
                if (fromRes.isNotBlank()) return fromRes
            }
        } catch (_: Throwable) {}

        // 3. Fallback to resource from generated R class
        return try {
            val resId = com.example.R.string.default_web_client_id
            context.getString(resId)
        } catch (_: Throwable) {
            ""
        }
    }

    suspend fun signInWithGoogle(callerContext: Context? = null, webClientId: String? = null): FirebaseUser? {
        if (!initializeAuth() || authInstance == null) {
            _authError.value = "Firebase Auth is not set up. Please add google-services.json or Firebase credentials."
            return null
        }
        val currentAuth = authInstance ?: return null
        val targetContext = callerContext ?: context
        val clientId = if (!webClientId.isNullOrBlank()) webClientId else getWebClientId()

        if (clientId.isBlank()) {
            _authError.value = "Google Web Client ID is not configured."
            return null
        }

        _isLoading.value = true
        _authError.value = null
        return try {
            val credentialManager = CredentialManager.create(targetContext)
            val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(signInWithGoogleOption)
                .build()

            val credentialResult = credentialManager.getCredential(targetContext, request)
            val credential = credentialResult.credential

            val idToken: String? = when (credential) {
                is GoogleIdTokenCredential -> credential.idToken
                is CustomCredential -> {
                    if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                        try {
                            GoogleIdTokenCredential.createFrom(credential.data).idToken
                        } catch (e: Exception) {
                            Log.e("FirebaseAuthManager", "Error parsing GoogleIdTokenCredential from CustomCredential", e)
                            credential.data.getString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN")
                                ?: credential.data.getString("id_token")
                                ?: credential.data.getString("idToken")
                        }
                    } else {
                        credential.data.getString("com.google.android.libraries.identity.googleid.BUNDLE_KEY_ID_TOKEN")
                            ?: credential.data.getString("id_token")
                            ?: credential.data.getString("idToken")
                    }
                }
                else -> null
            }

            if (!idToken.isNullOrBlank()) {
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = currentAuth.signInWithCredential(firebaseCredential).await()
                _currentUser.value = authResult.user
                authResult.user
            } else {
                _authError.value = "Invalid credential type received: ${credential::class.java.simpleName}"
                null
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("FirebaseAuthManager", "Google Sign-In canceled by user: ${e.message}")
            _authError.value = "Google Sign-In was canceled."
            null
        } catch (e: GetCredentialException) {
            val msg = e.localizedMessage ?: ""
            Log.w("FirebaseAuthManager", "GetCredentialException: $msg")
            _authError.value = when {
                msg.contains("16", ignoreCase = true) || msg.contains("cancel", ignoreCase = true) ->
                    "Google Sign-In was canceled."
                msg.contains("no credential", ignoreCase = true) || msg.contains("NoCredentialException", ignoreCase = true) ->
                    "No Google account selected. Please make sure you are signed into Google on this device or emulator."
                else -> "Google Sign-In: $msg"
            }
            null
        } catch (e: com.google.firebase.auth.FirebaseAuthException) {
            val errorCode = e.errorCode
            val msg = e.localizedMessage ?: ""
            Log.e("FirebaseAuthManager", "FirebaseAuthException: $errorCode - $msg", e)
            _authError.value = when {
                errorCode.contains("INVALID_CREDENTIAL", ignoreCase = true) || msg.contains("invalid credential", ignoreCase = true) ->
                    "Google Sign-In credential rejected by Firebase. Please verify that Google sign-in provider is enabled in Firebase Console."
                errorCode.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
                    "Google Sign-in provider is disabled in Firebase Console. Please enable it in Authentication > Sign-in method."
                else -> "Firebase Auth Error ($errorCode): $msg"
            }
            null
        } catch (e: Exception) {
            val msg = e.localizedMessage ?: ""
            Log.e("FirebaseAuthManager", "Google Sign-In failed: $msg", e)
            _authError.value = "Google Sign-In failed: $msg"
            null
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun signInWithGoogle(webClientId: String): FirebaseUser? {
        return signInWithGoogle(null, webClientId)
    }

    suspend fun signInWithEmail(email: String, password: String): FirebaseUser? =
        runEmailAuth { auth -> auth.signInWithEmailAndPassword(email.trim(), password).await() }

    suspend fun createAccountWithEmail(email: String, password: String): FirebaseUser? =
        runEmailAuth { auth -> auth.createUserWithEmailAndPassword(email.trim(), password).await() }

    /** Returns true when Firebase accepted the request. Firebase does not reveal whether the address has an account. */
    suspend fun sendPasswordReset(email: String): Boolean {
        val auth = requireAuth() ?: return false
        _isLoading.value = true
        _authError.value = null
        return try {
            auth.sendPasswordResetEmail(email.trim()).await()
            true
        } catch (e: Exception) {
            Log.w("FirebaseAuthManager", "Password reset failed: ${e.message}")
            _authError.value = emailAuthErrorMessage(e, action = "Password reset")
            false
        } finally {
            _isLoading.value = false
        }
    }

    private fun requireAuth(): FirebaseAuth? {
        if (!initializeAuth() || authInstance == null) {
            _authError.value = "Firebase Auth is not set up. Please add google-services.json or Firebase credentials."
            return null
        }
        return authInstance
    }

    private suspend fun runEmailAuth(block: suspend (FirebaseAuth) -> AuthResult): FirebaseUser? {
        val auth = requireAuth() ?: return null
        _isLoading.value = true
        _authError.value = null
        return try {
            val user = block(auth).user
            _currentUser.value = user
            user
        } catch (e: Exception) {
            Log.w("FirebaseAuthManager", "Email auth failed: ${e.message}")
            _authError.value = emailAuthErrorMessage(e)
            null
        } finally {
            _isLoading.value = false
        }
    }

    private fun emailAuthErrorMessage(e: Exception, action: String = "Sign-in"): String = when (e) {
        is FirebaseAuthWeakPasswordException -> "Choose a password with at least 6 characters."
        is FirebaseAuthUserCollisionException -> "An account already exists for this email. Sign in instead."
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException ->
            if (e.errorCode == "ERROR_INVALID_EMAIL") "Enter a valid email address."
            else "That email and password don't match. Check them and try again."
        is FirebaseTooManyRequestsException -> "Too many attempts. Wait a few minutes and try again."
        is FirebaseNetworkException -> "No connection. Check your internet and try again."
        is FirebaseAuthException ->
            if (e.errorCode == "ERROR_OPERATION_NOT_ALLOWED") "Email sign-in isn't turned on for this app yet."
            else "$action failed (${e.errorCode})."
        else -> "$action failed: ${e.localizedMessage ?: "unknown error"}"
    }

    fun signOut() {
        authInstance?.signOut()
        _currentUser.value = null
    }
}
