package io.github.sillymarvellouschad.sketchbeasts

import androidx.compose.ui.window.ComposeUIViewController

/**
 * The game as an iOS screen. The iOS app (`iosApp/iosApp/ContentView.swift`) calls this
 * by name, so it keeps the capitalised name that Compose Multiplatform projects use.
 */
@Suppress("ktlint:standard:function-naming", "FunctionNaming")
fun MainViewController() = ComposeUIViewController { App() }
