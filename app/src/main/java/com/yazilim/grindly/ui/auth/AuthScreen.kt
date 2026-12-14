package com.yazilim.grindly.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yazilim.grindly.R
import com.yazilim.grindly.domain.validation.EmailValidationError
import com.yazilim.grindly.domain.validation.PasswordValidationError
import com.yazilim.grindly.ui.components.GrindlyCard
import com.yazilim.grindly.ui.theme.GrindlyShapes
import com.yazilim.grindly.ui.theme.GrindlyTheme
import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    isLinkingGuest: Boolean,
    onNavigateToHeroCreation: () -> Unit,
    onNavigateToMainApp: () -> Unit,
    onBack: (() -> Unit)? = null,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var passwordVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                AuthNavEvent.NavigateToHeroCreation -> onNavigateToHeroCreation()
                AuthNavEvent.NavigateToMainApp -> onNavigateToMainApp()
                AuthNavEvent.LinkedBackToApp -> onBack?.invoke() ?: onNavigateToMainApp()
            }
        }
    }

    val effectiveShowConfirm = isLinkingGuest || uiState.mode == AuthMode.SIGN_UP

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrindlyTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (isLinkingGuest && onBack != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.auth_back),
                        tint = GrindlyTheme.colors.textPrimary
                    )
                }
                Text(
                    text = stringResource(R.string.auth_back),
                    style = MaterialTheme.typography.titleSmall,
                    color = GrindlyTheme.colors.textPrimary
                )
            }
        }

        // Brand Logo & Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = if (isLinkingGuest) 4.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_grindly_logo),
                contentDescription = stringResource(R.string.app_name),
                modifier = Modifier.size(78.dp)
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (isLinkingGuest) {
                    stringResource(R.string.auth_link_title)
                } else {
                    stringResource(R.string.auth_welcome_title)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = GrindlyTheme.colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isLinkingGuest) {
                    stringResource(R.string.auth_link_subtitle)
                } else {
                    stringResource(R.string.auth_welcome_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = GrindlyTheme.colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Subtle Offline-First Firebase Banner when google-services.json is not added yet
        if (!uiState.isFirebaseConfigured) {
            GrindlyCard(
                modifier = Modifier.fillMaxWidth(),
                elevated = true,
                borderColor = GrindlyTheme.colors.primaryAccent.copy(alpha = 0.4f),
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = GrindlyTheme.colors.primaryAccent,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.auth_firebase_pending_banner),
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.textSecondary
                    )
                }
            }
        }

        // Main Auth Card
        GrindlyCard(modifier = Modifier.fillMaxWidth()) {
            // Google Sign-In (Credential Manager API)
            OutlinedButton(
                onClick = {
                    coroutineScope.launch {
                        val tokenResult = GoogleSignInHelper.requestGoogleIdToken(context)
                        viewModel.onGoogleTokenResult(tokenResult, isLinkingGuest)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = GrindlyShapes.Control,
                border = BorderStroke(1.dp, GrindlyTheme.colors.borderSubtle),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = GrindlyTheme.colors.surfaceElevated,
                    contentColor = GrindlyTheme.colors.textPrimary
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    tint = GrindlyTheme.colors.goldText,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.auth_continue_google),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = GrindlyTheme.colors.borderSubtle
                )
                Text(
                    text = stringResource(R.string.auth_or_email),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textMuted,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    color = GrindlyTheme.colors.borderSubtle
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Mode Segmented Switch (hidden when linking guest since linking creates a new account)
            if (!isLinkingGuest) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(GrindlyShapes.Control)
                        .background(GrindlyTheme.colors.background)
                        .border(1.dp, GrindlyTheme.colors.borderSubtle, GrindlyShapes.Control)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AuthModeTab(
                        label = stringResource(R.string.auth_tab_sign_in),
                        selected = uiState.mode == AuthMode.SIGN_IN,
                        onClick = { viewModel.setMode(AuthMode.SIGN_IN) },
                        modifier = Modifier.weight(1f)
                    )
                    AuthModeTab(
                        label = stringResource(R.string.auth_tab_sign_up),
                        selected = uiState.mode == AuthMode.SIGN_UP,
                        onClick = { viewModel.setMode(AuthMode.SIGN_UP) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Email Input
            val emailErrorText = when (uiState.emailError) {
                EmailValidationError.EMPTY -> stringResource(R.string.val_email_empty)
                EmailValidationError.INVALID_FORMAT -> stringResource(R.string.val_email_invalid)
                null -> null
            }

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::onEmailChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = GrindlyShapes.Control,
                label = { Text(stringResource(R.string.auth_email_label)) },
                placeholder = { Text(stringResource(R.string.auth_email_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                isError = emailErrorText != null,
                supportingText = emailErrorText?.let { msg ->
                    { Text(text = msg, color = GrindlyTheme.colors.hpBar) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                colors = grindlyTextFieldColors()
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Password Input
            val passwordErrorText = when (uiState.passwordError) {
                PasswordValidationError.EMPTY -> stringResource(R.string.val_password_empty)
                PasswordValidationError.TOO_SHORT -> stringResource(R.string.val_password_short)
                null -> null
            }

            OutlinedTextField(
                value = uiState.password,
                onValueChange = viewModel::onPasswordChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = GrindlyShapes.Control,
                label = { Text(stringResource(R.string.auth_password_label)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = stringResource(R.string.auth_toggle_password),
                            tint = GrindlyTheme.colors.textSecondary
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordErrorText != null,
                supportingText = passwordErrorText?.let { msg ->
                    { Text(text = msg, color = GrindlyTheme.colors.hpBar) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = if (effectiveShowConfirm) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!effectiveShowConfirm) viewModel.submitEmailAuth(isLinkingGuest)
                    }
                ),
                colors = grindlyTextFieldColors()
            )

            // Confirm Password (Sign Up or Link Account)
            AnimatedVisibility(visible = effectiveShowConfirm) {
                Column {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.confirmPassword,
                        onValueChange = viewModel::onConfirmPasswordChanged,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = GrindlyShapes.Control,
                        label = { Text(stringResource(R.string.auth_confirm_password_label)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        isError = uiState.confirmPasswordMismatch,
                        supportingText = if (uiState.confirmPasswordMismatch) {
                            {
                                Text(
                                    text = stringResource(R.string.val_password_mismatch),
                                    color = GrindlyTheme.colors.hpBar
                                )
                            }
                        } else {
                            null
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { viewModel.submitEmailAuth(isLinkingGuest) }
                        ),
                        colors = grindlyTextFieldColors()
                    )
                }
            }

            // General Error Banner
            val generalError = when {
                uiState.errorKey == AuthMessageKey.FIREBASE_NOT_CONFIGURED ->
                    stringResource(R.string.auth_error_firebase_not_configured)

                uiState.errorKey == AuthMessageKey.WEB_CLIENT_MISSING ->
                    stringResource(R.string.auth_error_web_client_missing)

                uiState.errorKey == AuthMessageKey.NO_GOOGLE_CREDENTIAL ->
                    stringResource(R.string.auth_error_no_google_credential)

                !uiState.errorText.isNullOrBlank() -> uiState.errorText
                else -> null
            }

            if (generalError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(GrindlyShapes.Control)
                        .background(GrindlyTheme.colors.hpTrack)
                        .border(1.dp, GrindlyTheme.colors.hpBar.copy(alpha = 0.5f), GrindlyShapes.Control)
                        .padding(12.dp)
                ) {
                    Text(
                        text = generalError,
                        style = MaterialTheme.typography.bodySmall,
                        color = GrindlyTheme.colors.hpBar
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val submitLabel = when {
                isLinkingGuest -> stringResource(R.string.auth_submit_link)
                uiState.mode == AuthMode.SIGN_IN -> stringResource(R.string.auth_submit_sign_in)
                else -> stringResource(R.string.auth_submit_sign_up)
            }

            Button(
                onClick = { viewModel.submitEmailAuth(isLinkingGuest) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = GrindlyShapes.Control,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GrindlyTheme.colors.primaryAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = submitLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Offline Guest Mode Entry Card (hidden when already linking a guest account)
        if (!isLinkingGuest) {
            GrindlyCard(
                modifier = Modifier.fillMaxWidth(),
                elevated = true,
                borderColor = GrindlyTheme.colors.goldText.copy(alpha = 0.35f)
            ) {
                OutlinedButton(
                    onClick = viewModel::continueAsGuest,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = GrindlyShapes.Control,
                    border = BorderStroke(1.dp, GrindlyTheme.colors.goldText.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = GrindlyTheme.colors.goldContainer.copy(alpha = 0.55f),
                        contentColor = GrindlyTheme.colors.goldText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloudOff,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.auth_guest_button),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.auth_guest_caption),
                    style = MaterialTheme.typography.bodySmall,
                    color = GrindlyTheme.colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(GrindlyShapes.Badge)
            .background(if (selected) GrindlyTheme.colors.surfaceElevated else GrindlyTheme.colors.background)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) GrindlyTheme.colors.textPrimary else GrindlyTheme.colors.textSecondary
        )
    }
}

@Composable
fun grindlyTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GrindlyTheme.colors.primaryAccent,
    unfocusedBorderColor = GrindlyTheme.colors.borderSubtle,
    errorBorderColor = GrindlyTheme.colors.hpBar,
    focusedContainerColor = GrindlyTheme.colors.background,
    unfocusedContainerColor = GrindlyTheme.colors.background,
    focusedTextColor = GrindlyTheme.colors.textPrimary,
    unfocusedTextColor = GrindlyTheme.colors.textPrimary,
    focusedLabelColor = GrindlyTheme.colors.primaryAccent,
    unfocusedLabelColor = GrindlyTheme.colors.textSecondary,
    focusedLeadingIconColor = GrindlyTheme.colors.primaryAccent,
    unfocusedLeadingIconColor = GrindlyTheme.colors.textSecondary,
    cursorColor = GrindlyTheme.colors.primaryAccent
)
