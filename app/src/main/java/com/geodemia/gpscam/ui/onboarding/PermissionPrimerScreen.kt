package com.geodemia.gpscam.ui.onboarding

import com.geodemia.gpscam.util.launchSafely
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Engineering
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.geodemia.gpscam.profile.UserProfile
import com.geodemia.gpscam.stamp.StampPreferences
import com.geodemia.gpscam.ui.permissions.CAPTURE_PERMISSIONS
import com.geodemia.gpscam.ui.theme.ChromeTokens
import com.geodemia.gpscam.ui.theme.GeoTagChromeTheme
import com.geodemia.gpscam.ui.theme.Motion
import com.geodemia.gpscam.ui.theme.ProofColors
import com.geodemia.gpscam.ui.theme.Radii
import com.geodemia.gpscam.ui.theme.Spacing

@Composable
fun PermissionPrimerScreen(onContinue: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var step by rememberSaveable { mutableStateOf(0) }
    var profile by rememberSaveable { mutableStateOf(UserProfile.FIELD) }

    fun finish() = scope.launchSafely(tag = "Onboarding", onError = { onContinue() }) {
        val prefs = OnboardingPreferences(context)
        prefs.setProfile(profile)
        StampPreferences(context).edit { profile.applyDefaults(it) }
        prefs.setCompleted()
        onContinue()
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { finish() }

    BackHandler(enabled = step == 1) { step = 0 }

    GeoTagChromeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = androidx.compose.material3.MaterialTheme.colorScheme.background) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0xFF101C34), Color(0xFF162748), Color(0xFF101C34))))
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn(tween(Motion.STANDARD)) togetherWith fadeOut(tween(Motion.QUICK)) },
                    label = "onboardingStep"
                ) { current ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = Spacing.XL, vertical = Spacing.XL),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(Modifier.widthIn(max = 620.dp)) {
                            StepBadge(current + 1, 2)
                            Spacer(Modifier.height(Spacing.L))
                            if (current == 0) ProfileStep(profile, onSelect = { profile = it }, onNext = { step = 1 })
                            else PermissionStep(onContinue = { launcher.launch(CAPTURE_PERMISSIONS) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepBadge(step: Int, total: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .clip(CircleShape)
                .background(ProofColors.Verified.copy(alpha = 0.18f))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("Step $step of $total", color = Color(0xFFBFE0A8), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun ProfileStep(selected: UserProfile, onSelect: (UserProfile) -> Unit, onNext: () -> Unit) {
    Text("Set up Geodemia GPS Cam", color = Muted, fontSize = 14.sp)
    Spacer(Modifier.height(6.dp))
    Text("How will you use it?", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    Text(
        "Choose a setup. It only sets smart defaults for stamp fields and workflow. You can change everything later in Settings.",
        color = Muted,
        fontSize = 14.sp,
        lineHeight = 21.sp
    )
    Spacer(Modifier.height(Spacing.XL))
    UserProfile.entries.forEach { profile ->
        ProfileOption(
            profile = profile,
            icon = if (profile == UserProfile.FIELD) Icons.Outlined.School else Icons.Outlined.Engineering,
            selected = profile == selected,
            onClick = { onSelect(profile) }
        )
        Spacer(Modifier.height(Spacing.M))
    }
    Spacer(Modifier.height(Spacing.L))
    Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Continue", fontSize = 16.sp) }
}

@Composable
private fun ProfileOption(profile: UserProfile, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(Radii.L)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.03f))
            .border(BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ProofColors.Verified else ChromeTokens.OutlineSoft), shape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(Spacing.L)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) ProofColors.Verified.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = if (selected) Color(0xFFBFE0A8) else Ink, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(Spacing.M))
            Column(Modifier.weight(1f)) {
                Text(profile.title, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(profile.summary, color = Muted, fontSize = 13.sp)
            }
            if (selected) {
                Box(Modifier.size(24.dp).clip(CircleShape).background(ProofColors.Verified), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Check, contentDescription = "Selected", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.height(Spacing.M))
        profile.details.forEach { line ->
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Check, contentDescription = null, tint = Color(0xFF9FC889), modifier = Modifier.size(16.dp).padding(top = 2.dp))
                Spacer(Modifier.width(Spacing.S))
                Text(line, color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun PermissionStep(onContinue: () -> Unit) {
    Text("Privacy and permissions", color = Muted, fontSize = 14.sp)
    Spacer(Modifier.height(6.dp))
    Text("Before your first shot", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    Text(
        "Geodemia GPS Cam is built for field proof. Permissions are used only for capture features, and you stay in control.",
        color = Muted,
        fontSize = 14.sp,
        lineHeight = 21.sp
    )
    Spacer(Modifier.height(Spacing.XL))

    PermissionRow(Icons.Outlined.CameraAlt, "Camera", "Used only to take the photo you choose to capture.")
    PermissionRow(Icons.Outlined.LocationOn, "Location", "Used while the camera is open to stamp where a photo was taken. Never in background.")
    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
        PermissionRow(Icons.Outlined.CameraAlt, "Storage", "Only on older Android (9 and below), to save photos to your gallery.")
    }
    PermissionRow(Icons.Outlined.Wifi, "Network (optional features)", "Used for map tiles, weather, and address lookup when available. Capture and proof work offline.")

    Spacer(Modifier.height(12.dp))
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Radii.M))
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, ChromeTokens.OutlineSoft, RoundedCornerShape(Radii.M))
            .padding(Spacing.L)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("No ads. No accounts. No tracking.", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(
                if (com.geodemia.gpscam.analytics.Analytics.isAvailable)
                    "Optional anonymous usage statistics are only used if you agree in the Play build. Photos never leave the device unless you share them."
                else "No analytics SDK in this build. Your photos never leave the device unless you share them.",
                color = Muted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        }
    }

    Spacer(Modifier.height(28.dp))
    Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(54.dp)) { Text("Allow and continue", fontSize = 16.sp) }
}

@Composable
private fun PermissionRow(icon: ImageVector, title: String, body: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(Radii.M))
            .background(Color.White.copy(alpha = 0.04f))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.06f)),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = Color(0xFFBFE0A8), modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(3.dp))
            Text(body, color = Muted, fontSize = 12.5.sp, lineHeight = 18.sp)
        }
    }
}

private val Ink = ChromeTokens.Ink
private val Muted = ChromeTokens.InkMuted
