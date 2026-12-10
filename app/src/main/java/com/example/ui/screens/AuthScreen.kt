package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.data.StudentRepository
import com.example.data.SupabaseConfig
import com.example.ui.AuthUiState
import com.example.ui.components.ClassifyBookLogo
import com.example.ui.theme.ClassifyStrings
import com.example.ui.theme.ClassifyTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun AuthScreen(
    authState: AuthUiState,
    onLoginWithEmail: (
        studentName: String,
        studentClass: String,
        email: String,
        password: String,
        confirmPassword: String,
    ) -> Unit,
    onClearError: () -> Unit,
    onBackToWelcome: () -> Unit,
    modifier: Modifier = Modifier,
    onLoginCenterInRoot: (Offset) -> Unit = {},
) {
    val strings = ClassifyStrings.current
    val tokens = ClassifyTheme.tokens
    val focusManager = LocalFocusManager.current
    val density = LocalDensity.current
    val usesSupabaseSignIn = SupabaseConfig.isConfigured
    val loginButtonCenter = remember { mutableStateOf<Offset?>(null) }

    BackHandler { onBackToWelcome() }

    var studentName by rememberSaveable { mutableStateOf("") }
    var studentClass by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    val sheetReveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch {
            delay(100L)
            sheetReveal.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
            )
        }
    }

    val floatAnim = rememberInfiniteTransition(label = "authSkyFloat")
    val bobOffset by floatAnim.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "authBobOffset",
    )

    fun submitLogin() {
        focusManager.clearFocus()
        loginButtonCenter.value?.let(onLoginCenterInRoot)
        onLoginWithEmail(studentName, studentClass, email, password, confirmPassword)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.cardSurface)
            .imePadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Pastel Sky Backdrop with Classify Logo & Scalloped Cloud Wave (mirrors reference right screen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .background(tokens.heroGradientBrush),
            ) {
                val skyBase = tokens.cardSurface
                val skyCloudTint = tokens.pastelCardB.copy(alpha = 0.45f)
                val motifStroke = tokens.pastelMotifA

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        color = motifStroke,
                        radius = w * 0.19f,
                        center = Offset(w * 0.80f, h * 0.30f),
                        style = Stroke(width = 2.dp.toPx()),
                    )

                    // Background cloud layer
                    drawCircle(color = skyCloudTint, radius = w * 0.16f, center = Offset(w * 0.16f, h * 0.90f))
                    drawCircle(color = skyCloudTint, radius = w * 0.21f, center = Offset(w * 0.44f, h * 0.85f))
                    drawCircle(color = skyCloudTint, radius = w * 0.22f, center = Offset(w * 0.76f, h * 0.82f))

                    // Foreground scalloped cloud wave blending seamlessly into the login body
                    drawCircle(color = skyBase, radius = w * 0.17f, center = Offset(w * 0.08f, h * 0.98f))
                    drawCircle(color = skyBase, radius = w * 0.20f, center = Offset(w * 0.32f, h * 0.95f))
                    drawCircle(color = skyBase, radius = w * 0.19f, center = Offset(w * 0.58f, h * 0.97f))
                    drawCircle(color = skyBase, radius = w * 0.24f, center = Offset(w * 0.86f, h * 0.93f))
                    drawRect(
                        color = skyBase,
                        topLeft = Offset(0f, h * 0.96f),
                        size = androidx.compose.ui.geometry.Size(w, h * 0.08f),
                    )
                }

                // Subtle Back to Welcome chip
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = tokens.chipOnHero,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .clip(RoundedCornerShape(9999.dp))
                        .clickable { onBackToWelcome() }
                        .testTag("auth_back_welcome"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.authBackToWelcome,
                            tint = tokens.chipTextOnHero,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = tokens.chipTextOnHero,
                        )
                    }
                }

                // Floating Classify Book Logos in pastel sky (clear of status bar & back chip)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 42.dp, top = 56.dp)
                        .offset { IntOffset(0, bobOffset.roundToInt()) }
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = tokens.shadowTint,
                            spotColor = tokens.shadowTint,
                        ),
                ) {
                    ClassifyBookLogo(size = 78.dp, badgeMode = true)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 52.dp, top = 66.dp)
                        .offset { IntOffset(0, (-bobOffset * 0.7f).roundToInt()) },
                ) {
                    ClassifyBookLogo(size = 46.dp, badgeMode = true)
                }
            }

            // Stacked Deck Sheet Layer + Elevated Rounded Form Card overlapping pastel sky wave
            val sheetLiftPx = with(density) { 26.dp.toPx() }
            val sheetProgress = sheetReveal.value
            Box(
                modifier = Modifier
                    .widthIn(max = 500.dp)
                    .fillMaxWidth()
                    .offset(y = (-22).dp)
                    .padding(horizontal = 16.dp)
                    .graphicsLayer {
                        alpha = (0.45f + 0.55f * sheetProgress).coerceIn(0f, 1f)
                        translationY = (1f - sheetProgress) * sheetLiftPx
                        val s = 0.96f + 0.04f * sheetProgress
                        scaleX = s
                        scaleY = s
                    },
                contentAlignment = Alignment.TopCenter,
            ) {
                // Back stacked deck card edge 2 peeking smoothly above the first deck card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = tokens.pastelCardB.copy(alpha = if (tokens.isDark) 0.36f else 0.62f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .height(52.dp)
                        .offset(y = (-17).dp),
                ) {}

                // Underlying stacked card edge 1 peeking smoothly above the login sheet
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.48f else 0.76f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.58f)),
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(52.dp)
                        .offset(y = (-9).dp),
                ) {}

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = tokens.cardSurface,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    // Clean Minimal Login-Only Form Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp),
                ) {
                    Text(
                        text = strings.authLoginTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = strings.authLoginSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Live First-Name Greeting Preview ("Halo, <Nama>!")
                AnimatedVisibility(
                    visible = !usesSupabaseSignIn && (studentName.trim().isNotEmpty() || email.trim().isNotEmpty()),
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    val previewFirstName = StudentRepository.extractFirstName(
                        studentName.trim().ifEmpty { email }
                    )
                    Surface(
                        shape = RoundedCornerShape(9999.dp),
                        color = tokens.successBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = tokens.successInk,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = strings.authGreetingPreview(previewFirstName),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = tokens.successInk,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = authState.errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = tokens.dangerBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ErrorOutline,
                                contentDescription = null,
                                tint = tokens.dangerInk,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = authState.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = tokens.dangerInk,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                if (!usesSupabaseSignIn) {
                    // Local demo accounts still collect a name and class on this device.
                    TextField(
                    value = studentName,
                    onValueChange = {
                        studentName = it
                        if (authState.errorMessage != null) onClearError()
                    },
                    label = { Text(strings.authFullNameLabel) },
                    placeholder = { Text(strings.authFullNamePlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_name_input"),
                    )

                    TextField(
                    value = studentClass,
                    onValueChange = {
                        studentClass = it
                        if (authState.errorMessage != null) onClearError()
                    },
                    label = { Text(strings.authClassLabel) },
                    placeholder = { Text(strings.authClassPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_class_input"),
                    )
                }

                // Clean Underline Email Input (mirrors airy reference form aesthetic)
                TextField(
                    value = email,
                    onValueChange = {
                        email = it
                        if (authState.errorMessage != null) onClearError()
                    },
                    label = { Text(strings.authEmailLabel) },
                    placeholder = { Text(strings.authEmailPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Email,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input"),
                )

                // Clean Underline Password Input + Eye Visibility Toggle
                TextField(
                    value = password,
                    onValueChange = {
                        password = it
                        if (authState.errorMessage != null) onClearError()
                    },
                    label = { Text(strings.authPasswordLabel) },
                    placeholder = { Text(strings.authPasswordPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("login_password_visibility_toggle"),
                        ) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (passwordVisible) strings.authHidePassword else strings.authShowPassword,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = if (usesSupabaseSignIn) ImeAction.Done else ImeAction.Next,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submitLogin() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input"),
                )

                if (!usesSupabaseSignIn) {
                    // The shared Supabase account already owns its password; confirmation is only for local registration.
                    TextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        if (authState.errorMessage != null) onClearError()
                    },
                    label = { Text(strings.authConfirmPasswordLabel) },
                    placeholder = { Text(strings.authConfirmPasswordPlaceholder) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = { confirmPasswordVisible = !confirmPasswordVisible },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("login_confirm_password_visibility_toggle"),
                        ) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                contentDescription = if (confirmPasswordVisible) strings.authHidePassword else strings.authShowPassword,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    visualTransformation = if (confirmPasswordVisible) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { submitLogin() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_confirm_password_input"),
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { submitLogin() },
                    enabled = !authState.isLoading,
                    shape = RoundedCornerShape(9999.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                    modifier = Modifier
                        .widthIn(min = 216.dp, max = 260.dp)
                        .height(54.dp)
                        .onGloballyPositioned { coords ->
                            loginButtonCenter.value = coords.boundsInRoot().center
                        }
                        .testTag("login_submit_button"),
                ) {
                    if (authState.isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp),
                        )
                    } else {
                        Text(
                            text = strings.authLoginButton,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                TextButton(onClick = onBackToWelcome) {
                    Text(
                        text = strings.authBackToWelcome,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                        // Bottom-right subtle floating pastel cloud accent matching reference composition
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Canvas(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(width = 104.dp, height = 46.dp),
                            ) {
                                val c = tokens.pastelCardA.copy(alpha = if (tokens.isDark) 0.45f else 0.65f)
                                drawCircle(color = c, radius = size.height * 0.38f, center = Offset(size.width * 0.25f, size.height * 0.68f))
                                drawCircle(color = c, radius = size.height * 0.48f, center = Offset(size.width * 0.50f, size.height * 0.48f))
                                drawCircle(color = c, radius = size.height * 0.36f, center = Offset(size.width * 0.78f, size.height * 0.68f))
                            }
                        }
                    }
                }
            }
        }
    }
}
