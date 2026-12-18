/*
 * This file contains the AuthViewModel, which manages the user authentication lifecycle including registration, login, and profile creation.
 */

package com.example.movesmart.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movesmart.database.HealthDataRepository
import com.example.movesmart.database.UserProfileEntity
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

/**
 * This code defines a sealed class to represent the various states of the authentication process.
 */
sealed class AuthState {
    // This code represents the initial state before any action is taken
    object Idle : AuthState()
    // This code indicates that an authentication request is currently in progress
    object Loading : AuthState()
    // This code indicates that the user is successfully logged into the application
    object Authenticated : AuthState()
    // This code captures any errors that occur during the authentication attempt
    data class Error(val message: String) : AuthState()
    // This code indicates that no user is currently logged in
    object Unauthenticated : AuthState()
}

/**
 * This code defines the AuthViewModel class, which interacts with Firebase Auth and the local repository for user management.
 */
class AuthViewModel(private val repository: HealthDataRepository) : ViewModel() {
    // This code retrieves the main instance of Firebase Authentication
    private val auth = FirebaseAuth.getInstance()
    
    // This code initialises the observable authentication state based on whether a user is already logged in
    private val _authState = MutableStateFlow<AuthState>(
        if (auth.currentUser != null) AuthState.Authenticated else AuthState.Unauthenticated
    )
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    /**
     * This code performs the registration of a new user using their full name, email, and a password.
     */
    fun signUp(fullName: String, email: String, password: String) {
        // This code ensures all required registration fields have been filled out by the user
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("All fields are required")
            return
        }
        
        viewModelScope.launch {
            // This code sets the state to loading while communicating with the Firebase servers
            _authState.value = AuthState.Loading
            try {
                // This code attempts to create a new user account with Firebase Authentication
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                
                if (user != null) {
                    // This code builds a local user profile for the newly registered account
                    val userId = user.uid
                    val profile = UserProfileEntity(
                        userId = userId,
                        email = email,
                        displayName = fullName,
                        createdAt = System.currentTimeMillis(),
                        updatedAt = System.currentTimeMillis(),
                        syncedToCloud = false
                    )
                    // This code saves the profile locally and pushes it to the cloud storage
                    repository.saveUserProfile(userId, profile)
                    
                    // This code updates the state to indicate successful authentication
                    _authState.value = AuthState.Authenticated
                } else {
                    // This code reports a failure if the user object could not be retrieved
                    _authState.value = AuthState.Error("Failed to create user")
                }
            } catch (e: Exception) {
                // This code provides a general error message if the registration process fails
                _authState.value = AuthState.Error("Error has occurred - Please try again")
            }
        }
    }

    /**
     * This code performs the login process for an existing user using their email and password.
     */
    fun login(email: String, password: String) {
        // This code ensures that both the email and password fields are provided
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Email and password are required")
            return
        }

        viewModelScope.launch {
            // This code shows the loading state while the login request is being processed
            _authState.value = AuthState.Loading
            try {
                // This code attempts to sign in the user through Firebase Authentication
                auth.signInWithEmailAndPassword(email, password).await()
                
                // This code updates the state to authenticated upon a successful login
                _authState.value = AuthState.Authenticated
            } catch (e: Exception) {
                // This code notifies the user if their login details are incorrect or if an error occurred
                _authState.value = AuthState.Error("Incorrect details - Please try again")
            }
        }
    }

    /**
     * This code performs the logout process, clearing the active session and resetting the authentication state.
     */
    fun logout() {
        // This code signs the user out of the Firebase Authentication system
        auth.signOut()
        
        // This code resets the application state to unauthenticated
        _authState.value = AuthState.Unauthenticated
    }

    /**
     * This code performs a reset of the error state to allow the user to try again.
     */
    fun clearError() {
        if (_authState.value is AuthState.Error) {
            // This code returns the state to the appropriate baseline based on the current user status
            _authState.value = if (auth.currentUser != null) AuthState.Authenticated else AuthState.Unauthenticated
        }
    }
}

/**
 * This code defines a factory class to correctly initialise the AuthViewModel with its required dependencies.
 */
class AuthViewModelFactory(private val repository: HealthDataRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    // This code performs the creation of the view model instance for the authentication logic
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(repository) as T
        }
        // This code throws an error if an incorrect view model type is requested from this factory
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
