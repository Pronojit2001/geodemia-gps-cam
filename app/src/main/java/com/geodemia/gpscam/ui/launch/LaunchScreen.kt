package com.geodemia.gpscam.ui.launch

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geodemia.gpscam.location.LocationProvider
import com.geodemia.gpscam.ui.onboarding.OnboardingPreferences
import com.geodemia.gpscam.ui.permissions.hasCapturePermissions
import com.geodemia.gpscam.ui.theme.ChromeTokens
import com.geodemia.gpscam.ui.theme.GeoTagChromeTheme
import com.geodemia.gpscam.ui.theme.ProofColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The identity moment (design section 05, screen 01). Shows the brand mark
 * with a pulsing ring and the tagline, warms last-known GPS in the background
 * so the first capture is fast, then routes on. Holds no ImageCapture �?" it is
 * structurally incapable of taking a photo �?" and never blocks on the warm.
 */
@Composable
fun LaunchScreen(onNavigateToOnboarding: () -> Unit, onNavigateToCapture: () -> Unit) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        // Fire-and-forget GPS warm; harmless (null) if location isn't granted yet.
        if (hasCapturePermissions(context)) {
            launch(Dispatchers.Default) { runCatching { LocationProvider(context).getFreshFix() } }
        }
        val hasCompleted = withContext(Dispatchers.IO) { OnboardingPreferences(context).hasCompletedOnboarding.first() }
        kotlinx.coroutines.delay(700)
        if (hasCompleted) onNavigateToCapture() else onNavigateToOnboarding()
    }

    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseValue"
    )

    GeoTagChromeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF101C34), Color(0xFF17294A), Color(0xFF101C34))
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier
                                .size((190 * pulse).dp)
                                .clip(CircleShape)
                                .background(ProofColors.Verified.copy(alpha = 0.10f))
                        )
                        Box(
                            Modifier
                                .size(164.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.05f))
                        )
                        Image(
                            painter = painterResource(id = com.geodemia.gpscam.R.drawable.geodemia_logo),
                            contentDescription = "Geodemia logo",
                            modifier = Modifier.size(118.dp)
                        )
                    }
                    Spacer(Modifier.height(28.dp))
                    Text("Geodemia GPS Cam", color = ChromeTokens.Ink, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Trusted field photos with location proof",
                        color = ChromeTokens.InkMuted,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Developed by Geodemia",
                        color = Color(0xFFB9D3A8),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
