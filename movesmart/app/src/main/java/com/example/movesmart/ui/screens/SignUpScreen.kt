/*
 * This file implements the Sign-Up Screen, allowing new users to register for an account and create their wellness profile.
 */

package com.example.movesmart.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.movesmart.database.HealthDataRepository
import com.example.movesmart.ui.theme.*
import com.example.movesmart.viewmodel.AuthViewModel
import com.example.movesmart.viewmodel.AuthState

/**
 * This code performs the rendering of the Sign-Up Screen, which collects the user's name, email, and password to create a new account.
 */
@Composable
fun SignUpScreen(
    viewModel: AuthViewModel,
    onSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {},
) {
    // This code manages the local input state for full name, email, and password confirmation
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // This code observes the authentication status to handle navigation after successful registration
    val authState by viewModel.authState.collectAsState()

    // This code performs navigation to the onboarding or main screen when the user is authenticated
    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // This code defines the branding section at the top of the sign-up page
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                // This code displays the MoveSmart logo
                Image(
                    painter = painterResource(id = com.example.movesmart.R.drawable.app_logo),
                    contentDescription = "app logo",
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // This code displays a welcoming header for new users
                Text(
                    text = "Join MoveSmart",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
            }

            // This code renders the central card containing the registration form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp)
                ) {
                    // This code displays the "Create account" section title
                    Text(
                        text = "Create account",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // This code defines the text field for the user's full name
                    Column(modifier = Modifier.padding(bottom = 20.dp)) {
                        Text(
                            text = "Full Name",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF364153),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFF9FAFB),
                                focusedContainerColor = Color(0xFFF9FAFB),
                                unfocusedBorderColor = BorderLight,
                                focusedBorderColor = PrimaryBlue
                            )
                        )
                    }

                    // This code defines the text field for the user's email address
                    Column(modifier = Modifier.padding(bottom = 20.dp)) {
                        Text(
                            text = "Email",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF364153),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFF9FAFB),
                                focusedContainerColor = Color(0xFFF9FAFB),
                                unfocusedBorderColor = BorderLight,
                                focusedBorderColor = PrimaryBlue
                            )
                        )
                    }

                    // This code defines the text field for the user's chosen password
                    Column(modifier = Modifier.padding(bottom = 20.dp)) {
                        Text(
                            text = "Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF364153),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFF9FAFB),
                                focusedContainerColor = Color(0xFFF9FAFB),
                                unfocusedBorderColor = BorderLight,
                                focusedBorderColor = PrimaryBlue
                            )
                        )
                    }

                    // This code defines the text field to confirm the entered password
                    Column(modifier = Modifier.padding(bottom = 20.dp)) {
                        Text(
                            text = "Confirm Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF364153),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFFF9FAFB),
                                focusedContainerColor = Color(0xFFF9FAFB),
                                unfocusedBorderColor = BorderLight,
                                focusedBorderColor = PrimaryBlue
                            )
                        )
                    }

                    // This code defines the sign-up button with password validation and a gradient background
                    Button(
                        onClick = {
                            // This code performs a check to ensure the password and confirmation match before signing up
                            if (password == confirmPassword) {
                                viewModel.signUp(fullName, email, password)
                            } else {
                                // This code would handle showing a password mismatch error to the user
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .shadow(10.dp, RoundedCornerShape(16.dp)),
                        enabled = authState !is AuthState.Loading,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent
                        ),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF2B7FFF),
                                            Color(0xFF00C950)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // This code conditionally shows a loading indicator while the account is being created
                            if (authState is AuthState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                // This code displays the button text when not loading
                                Text(
                                    text = "Create Account",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // This code performs the display of any error messages from the authentication process
                    if (authState is AuthState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = (authState as AuthState.Error).message,
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // This code provides a link for users who already have an account to go to the login screen
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Already have an account? ",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                        TextButton(
                            onClick = onLoginClick,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.alignByBaseline()
                        ) {
                            Text(
                                text = "Log in",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryBlue
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * This code provides a preview for the Sign-Up Screen within the Android Studio layout editor.
 */
@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    MoveSmartTheme {
        val context = androidx.compose.ui.platform.LocalContext.current
        val repository = HealthDataRepository(context)
        val viewModel = AuthViewModel(repository)
        SignUpScreen(viewModel = viewModel)
    }
}
