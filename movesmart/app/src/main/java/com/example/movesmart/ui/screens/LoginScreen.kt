/*
 * This file implements the Login Screen, providing a secure interface for existing users to access their accounts.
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
 * This code performs the rendering of the Login Screen, which features email/password inputs and branding for MoveSmart.
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onSuccess: () -> Unit = {},
    onSignUpClick: () -> Unit = {},
    onForgotPasswordClick: () -> Unit = {},
) {
    // This code manages the local state for the user's email and password inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    // This code observes the current authentication state from the view model
    val authState by viewModel.authState.collectAsState()

    // This code performs an automatic navigation to the home screen upon successful authentication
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
            // This code defines the logo section at the top of the login screen
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 40.dp)
            ) {
                // This code displays the application's logo image
                Image(
                    painter = painterResource(id = com.example.movesmart.R.drawable.app_logo),
                    contentDescription = "app logo",
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // This code displays the "MoveSmart" brand name
                Text(
                    text = "MoveSmart",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextPrimary
                )
            }

            // This code renders the central white card containing the login form
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
            ) {
                Column(
                    modifier = Modifier.padding(32.dp)
                ) {
                    // This code displays the welcome heading
                    Text(
                        text = "Welcome back",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextPrimary,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )

                    // This code defines the input field for the user's email address
                    Column(modifier = Modifier.padding(bottom = 20.dp)) {
                        Text(
                            text = "Email",
                            fontSize = 14.sp,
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

                    // This code defines the input field for the user's password, obscuring the text
                    Column(modifier = Modifier.padding(bottom = 12.dp)) {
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


                    // This code defines the login button with a gradient background and a loading state
                    Button(
                        onClick = { viewModel.login(email, password) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .offset(y = 15.dp)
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
                            // This code conditionally shows a progress indicator while logging in
                            if (authState is AuthState.Loading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                // This code displays the button text when not in the loading state
                                Text(
                                    text = "Log In",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    // This code performs the display of an error message if the login attempt fails
                    if (authState is AuthState.Error) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = (authState as AuthState.Error).message,
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // This code provides a link for users who do not yet have an account to sign up
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Don't have an account? ",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                        TextButton(
                            onClick = onSignUpClick,
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.alignByBaseline()
                        ) {
                            Text(
                                text = "Sign up",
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
