package com.hiten.pairprogress.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hiten.pairprogress.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
	viewModel: AuthViewModel = hiltViewModel(),
	onLoginSuccess: () -> Unit
) {
	var email by remember { mutableStateOf("") }
	var password by remember { mutableStateOf("") }
	var isLoginMode by remember { mutableStateOf(true) }

	val authState by viewModel.authState.collectAsState()

	LaunchedEffect(authState) {
		if (authState is AuthState.Success) {
			onLoginSuccess()
		}
	}

	val neonPurple = Color(0xFF8B5CF6)
	val neonCyan = Color(0xFF06B6D4)
	val baseColor = Color(0xFF181F2A)
	val deepColor = Color(0xFF0C111B)
	val backgroundGradient = Brush.verticalGradient(
		colors = listOf(
			baseColor,
			Color(0xFF141A27),
			deepColor
		)
	)
	val panelGradient = Brush.verticalGradient(
		colors = listOf(
			Color.White.copy(alpha = 0.10f),
			Color.White.copy(alpha = 0.05f)
		)
	)

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundGradient),
		contentAlignment = Alignment.Center
	) {
		Column(
			modifier = Modifier
				.fillMaxWidth(0.9f)
				.shadow(20.dp, RoundedCornerShape(24.dp))
				.clip(RoundedCornerShape(24.dp))
				.background(panelGradient)
				.border(
					width = 1.dp,
					color = Color.White.copy(alpha = 0.22f),
					shape = RoundedCornerShape(24.dp)
				)
				.padding(32.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Text(
				text = if (isLoginMode) "Welcome Back" else "Join the Squad",
				fontSize = 34.sp,
				fontWeight = FontWeight.ExtraBold,
				color = Color.White,
				modifier = Modifier.padding(bottom = 8.dp)
			)

			Text(
				text = if (isLoginMode) "Keep the streak alive." else "Start syncing your progress.",
				fontSize = 14.sp,
				color = Color.White.copy(alpha = 0.6f),
				modifier = Modifier.padding(bottom = 32.dp)
			)

			OutlinedTextField(
				value = email,
				onValueChange = { email = it },
				label = { Text("Email", color = Color.White.copy(alpha = 0.6f)) },
				singleLine = true,
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
				colors = OutlinedTextFieldDefaults.colors(
					focusedBorderColor = neonCyan,
					unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
					focusedTextColor = Color.White,
					unfocusedTextColor = Color.White,
					cursorColor = neonCyan,
					focusedContainerColor = Color.White.copy(alpha = 0.05f),
					unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
				),
				modifier = Modifier
					.fillMaxWidth()
					.padding(bottom = 16.dp),
				shape = RoundedCornerShape(16.dp)
			)

			OutlinedTextField(
				value = password,
				onValueChange = { password = it },
				label = { Text("Password", color = Color.White.copy(alpha = 0.6f)) },
				singleLine = true,
				visualTransformation = PasswordVisualTransformation(),
				keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
				colors = OutlinedTextFieldDefaults.colors(
					focusedBorderColor = neonCyan,
					unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
					focusedTextColor = Color.White,
					unfocusedTextColor = Color.White,
					cursorColor = neonCyan,
					focusedContainerColor = Color.White.copy(alpha = 0.05f),
					unfocusedContainerColor = Color.White.copy(alpha = 0.04f)
				),
				modifier = Modifier
					.fillMaxWidth()
					.padding(bottom = 32.dp),
				shape = RoundedCornerShape(16.dp)
			)

			Button(
				onClick = {
					if (isLoginMode) {
						viewModel.logIn(email, password)
					} else {
						viewModel.signUp(email, password)
					}
				},
				modifier = Modifier
					.fillMaxWidth()
					.height(56.dp)
					.clip(RoundedCornerShape(16.dp)),
				colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
				contentPadding = PaddingValues(0.dp)
			) {
				Box(
					modifier = Modifier
						.fillMaxSize()
						.background(Brush.horizontalGradient(listOf(neonPurple, neonCyan))),
					contentAlignment = Alignment.Center
				) {
					Text(
						text = if (isLoginMode) "Log In" else "Sign Up",
						fontSize = 18.sp,
						fontWeight = FontWeight.Bold,
						color = Color.White
					)
				}
			}

			Spacer(modifier = Modifier.height(24.dp))

			TextButton(onClick = { isLoginMode = !isLoginMode }) {
				Text(
					text = if (isLoginMode) {
						"New here? Create an account"
					} else {
						"Got an account? Sign in"
					},
					color = Color.White.copy(alpha = 0.8f),
					fontSize = 14.sp,
					fontWeight = FontWeight.Medium
				)
			}
		}
	}
}
