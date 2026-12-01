package com.mehmtcan.brainscroll.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * "Continue with Apple", drawn by the app (title [text] in the chosen app language). Put it first, at least as big as the other
 * sign-in buttons.
 */
@Composable
expect fun AppleSignInButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier)
