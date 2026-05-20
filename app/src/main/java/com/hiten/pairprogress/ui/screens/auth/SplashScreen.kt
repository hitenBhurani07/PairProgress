package com.hiten.pairprogress.ui.screens.auth

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hiten.pairprogress.R
import com.hiten.pairprogress.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
	viewModel: SplashViewModel = hiltViewModel(),
	onSplashFinished: (isLoggedIn: Boolean) -> Unit
) {
	val scale = remember { Animatable(0.9f) }
	val alpha = remember { Animatable(0f) }
	val backgroundColor = Color(0xFF181F2A)
	val logoSize = 108.dp

	LaunchedEffect(key1 = true) {
		scale.animateTo(
			targetValue = 1f,
			animationSpec = tween(durationMillis = 800)
		)
		alpha.animateTo(
			targetValue = 1f,
			animationSpec = tween(durationMillis = 600)
		)

		delay(1000)

		onSplashFinished(viewModel.isLoggedIn())
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.background(backgroundColor),
		contentAlignment = Alignment.Center
	) {
		Image(
			painter = painterResource(id = R.drawable.pair_progress_logo),
			contentDescription = "PairProgress Logo",
			modifier = Modifier
				.size(logoSize)
				.scale(scale.value)
				.alpha(alpha.value),
			contentScale = ContentScale.Fit
		)
	}
}
