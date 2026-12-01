package com.mehmtcan.brainscroll.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * The drawn Apple button (white, black mark, 12 dp corners), not the system's ASAuthorizationAppleIDButton: the system button takes its
 * title from the phone's language when the app starts, so after a language change inside the app it kept the old language.
 * The title here is the app's own string, always in the chosen app language.
 */
@Composable
actual fun AppleSignInButton(text: String, onClick: () -> Unit, modifier: Modifier) = DrawnAppleSignInButton(text, onClick, modifier)
