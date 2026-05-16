package com.suryasakthi.solar.presentation.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.GoogleAuthProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.suryasakthi.solar.R
import com.suryasakthi.solar.domain.model.UserProfile
import com.suryasakthi.solar.domain.repository.SolarRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Authenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: SolarRepository
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(
        if (auth.currentUser != null) AuthState.Authenticated else AuthState.Idle
    )
    val authState = _authState.asStateFlow()

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        _authState.value = if (firebaseAuth.currentUser != null) {
            AuthState.Authenticated
        } else {
            AuthState.Idle
        }
    }

    init {
        auth.addAuthStateListener(authStateListener)
    }

    override fun onCleared() {
        super.onCleared()
        auth.removeAuthStateListener(authStateListener)
    }

    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Please enter both email and password")
            return
        }
        
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                auth.signInWithEmailAndPassword(email, pass).await()
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Login failed.")
            }
        }
    }

    fun signUp(
        email: String,
        pass: String,
        name: String = "",
        capacity: Double = 0.0,
        location: String = ""
    ) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val result = auth.createUserWithEmailAndPassword(email, pass).await()
                val user = result.user
                if (user != null) {
                    val initialProfile = UserProfile(
                        uid = user.uid,
                        email = email,
                        name = name.ifEmpty { email.substringBefore("@") },
                        panelCapacityKwp = capacity,
                        location = location,
                        tariffRate = 8.5
                    )
                    repository.updateUserProfile(initialProfile)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Signup failed.")
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                val credentialManager = CredentialManager.create(context)
                val webClientId = context.getString(R.string.default_web_client_id)
                
                if (webClientId.contains("YOUR_WEB_CLIENT_ID")) {
                    _authState.value = AuthState.Error("Developer Error: Web Client ID not configured in strings.xml")
                    return@launch
                }

                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(false) // Set to false to always show picker as per requirement
                    .build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()

                val result = credentialManager.getCredential(context, request)
                val credential = result.credential

                if (credential is GoogleIdTokenCredential) {
                    val firebaseCredential = GoogleAuthProvider.getCredential(credential.idToken, null)
                    val authResult = auth.signInWithCredential(firebaseCredential).await()
                    
                    val user = authResult.user
                    if (user != null) {
                        // Check if profile exists, if not create one
                        val existingProfile = repository.getUserProfile(user.uid)
                        if (existingProfile == null) {
                            val initialProfile = UserProfile(
                                uid = user.uid,
                                email = user.email ?: "",
                                name = user.displayName ?: "",
                                photoUrl = user.photoUrl?.toString() ?: "",
                                panelCapacityKwp = 0.0,
                                location = "",
                                tariffRate = 8.5
                            )
                            repository.updateUserProfile(initialProfile)
                        }
                    }
                    _authState.value = AuthState.Authenticated
                } else {
                    _authState.value = AuthState.Error("Login cancelled or failed.")
                }
            } catch (e: GetCredentialException) {
                _authState.value = AuthState.Error("Google Sign-In Error: ${e.message}")
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.localizedMessage ?: "Google Sign-In failed.")
            }
        }
    }

    fun clearError() {
        _authState.value = if (auth.currentUser != null) AuthState.Authenticated else AuthState.Idle
    }
}
