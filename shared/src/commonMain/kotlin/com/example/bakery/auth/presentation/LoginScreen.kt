package com.example.bakery.auth.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalSlider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import bakery.shared.generated.resources.Res
import bakery.shared.generated.resources.authbanne
import bakery.shared.generated.resources.login_error_auth
import bakery.shared.generated.resources.login_error_network
import bakery.shared.generated.resources.login_error_server
import bakery.shared.generated.resources.login_error_taken
import bakery.shared.generated.resources.login_error_unknown
import bakery.shared.generated.resources.login_error_password_digit
import bakery.shared.generated.resources.login_error_password_empty
import bakery.shared.generated.resources.login_error_password_letter
import bakery.shared.generated.resources.login_error_password_short
import bakery.shared.generated.resources.login_error_username_chars
import bakery.shared.generated.resources.login_error_username_empty
import bakery.shared.generated.resources.login_error_username_short
import bakery.shared.generated.resources.login_hide
import bakery.shared.generated.resources.login_password
import bakery.shared.generated.resources.login_show
import bakery.shared.generated.resources.login_sign_in
import bakery.shared.generated.resources.login_subtitle
import bakery.shared.generated.resources.login_title
import bakery.shared.generated.resources.login_username
import com.example.bakery.auth.domain.AuthError
import com.example.bakery.auth.domain.PasswordError
import com.example.bakery.auth.domain.UsernameError
import com.example.bakery.common.ui.PageIllustration
import com.example.bakery.common.ui.theme.onPrimaryContainerDark
import com.example.bakery.common.ui.theme.onSurfaceLight
import com.example.bakery.common.ui.theme.outfieledColors
import com.example.bakery.common.ui.theme.primaryContainerDark
import com.example.bakery.common.ui.theme.primaryContainerLight
import com.example.bakery.common.ui.theme.surfaceDimLight
import com.example.bakery.common.ui.theme.surfaceLight
import com.example.bakery.onboarding.presentation.isTwoPaneLayout
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val SinglePaneMaxWidth = 480.dp
private val TwoPaneFormMaxWidth = 420.dp
private val TwoPaneHeaderMaxWidth = 400.dp


@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LoginEffect.NavigateToHome -> onSignedIn()
                is LoginEffect.ShowError -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(getString(effect.error.toRes()))
                }
            }
        }
    }

    val onUsernameChanged = { value: String -> viewModel.onIntent(LoginIntent.UsernameChanged(value)) }
    val onPasswordChanged = { value: String -> viewModel.onIntent(LoginIntent.PasswordChanged(value)) }
    val onTogglePassword = { viewModel.onIntent(LoginIntent.TogglePasswordVisibility) }
    val onSignIn = { viewModel.onIntent(LoginIntent.SignInClicked) }

    Box(modifier = modifier.fillMaxSize()) {
        if (isTwoPaneLayout()) {
            LoginTwoPane(state, onUsernameChanged, onPasswordChanged, onTogglePassword, onSignIn)
        } else {
            LoginSinglePane(state, onUsernameChanged, onPasswordChanged, onTogglePassword, onSignIn)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
        )
    }
}

@Composable
private fun LoginSinglePane(
    state: LoginState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceDimLight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = SinglePaneMaxWidth)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            LoginHeader(
                align = TextAlign.Center,
                modifier = Modifier.padding(bottom = 32.dp),
            )
            LoginForm(
                state = state,
                onUsernameChanged = onUsernameChanged,
                onPasswordChanged = onPasswordChanged,
                onTogglePassword = onTogglePassword,
                onSignIn = onSignIn,
            )
        }
    }
}

@Composable
private fun LoginTwoPane(
    state: LoginState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(surfaceLight)
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(Res.drawable.authbanne),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(surfaceDimLight)
                .imePadding(),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = TwoPaneFormMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                LoginHeader(
                    align = TextAlign.Start,
                    large = true,
                    modifier = Modifier.widthIn(max = TwoPaneHeaderMaxWidth),)
                LoginForm(
                    state = state,
                    onUsernameChanged = onUsernameChanged,
                    onPasswordChanged = onPasswordChanged,
                    onTogglePassword = onTogglePassword,
                    onSignIn = onSignIn,
                )
            }
        }
    }
}





@Composable
private fun LoginHeader(
    align: TextAlign,
    modifier: Modifier = Modifier,
    large: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (align == TextAlign.Center) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = stringResource(Res.string.login_title),
            style = if (large) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
            textAlign = align,
        )
        Text(
            text = stringResource(Res.string.login_subtitle),
            style = if (large) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
            color = onSurfaceLight,
            textAlign = align,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun LoginForm(
    state: LoginState,
    onUsernameChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    val passwordFocus = remember { FocusRequester() }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            colors = outfieledColors(),
            value = state.username,
            onValueChange = onUsernameChanged,
            label = { Text(stringResource(Res.string.login_username)) },
            isError = state.usernameError != null,
            supportingText = state.usernameError?.let { e -> { Text(stringResource(e.toRes())) } },
            singleLine = true,
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(onNext = { passwordFocus.requestFocus() }),
            modifier = Modifier.fillMaxWidth(),
            shape = CircleShape,
        )

        OutlinedTextField(
            colors = outfieledColors(),
            value = state.password,
            onValueChange = onPasswordChanged,
            label = { Text(stringResource(Res.string.login_password)) },
            isError = state.passwordError != null,
            supportingText = state.passwordError?.let { e -> { Text(stringResource(e.toRes())) } },
            singleLine = true,
            enabled = !state.isLoading,
            visualTransformation =
                if (state.isPasswordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
            trailingIcon = {
                TextButton(onClick = onTogglePassword) {
                    Text(
                        text = stringResource(
                            if (state.isPasswordVisible) Res.string.login_hide
                            else Res.string.login_show,
                        ),
                        color = onSurfaceLight,
                    )
                }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSignIn()
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(passwordFocus),
            shape = CircleShape,
        )

        Button(
            onClick = {
                focusManager.clearFocus()
                onSignIn()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = primaryContainerDark,
                contentColor = onPrimaryContainerDark,
            ),
            enabled = !state.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = stringResource(Res.string.login_sign_in),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}

private fun UsernameError.toRes(): StringResource = when (this) {
    UsernameError.Empty -> Res.string.login_error_username_empty
    UsernameError.TooShort -> Res.string.login_error_username_short
    UsernameError.InvalidChars -> Res.string.login_error_username_chars
}

private fun PasswordError.toRes(): StringResource = when (this) {
    PasswordError.Empty -> Res.string.login_error_password_empty
    PasswordError.TooShort -> Res.string.login_error_password_short
    PasswordError.NoLetter -> Res.string.login_error_password_letter
    PasswordError.NoDigit -> Res.string.login_error_password_digit
}

private fun AuthError.toRes(): StringResource = when (this) {
    AuthError.InvalidCredentials, AuthError.SessionExpired -> Res.string.login_error_auth
    AuthError.EmailAlreadyTaken -> Res.string.login_error_taken
    AuthError.Network -> Res.string.login_error_network
    AuthError.Server -> Res.string.login_error_server
    AuthError.Unknown -> Res.string.login_error_unknown
}
