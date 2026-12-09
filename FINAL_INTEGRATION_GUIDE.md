# Final Integration Guide

## ✅ What's Complete

All 14 screens are implemented and ready. The ViewModel has been updated with new states. Now we need to wire the navigation.

## 🔧 MainActivity.kt Integration Steps

### 1. Remove Old Chrome (Top/Bottom Bars)

The design uses the new `MindSpaceTabBar` component inside each screen, not a global bottom bar. Remove:

```kotlin
// DELETE: topBar section (lines 107-143)
// DELETE: bottomBar section (lines 144-184)
// DELETE: showChrome logic
```

### 2. Add New Routes

Add to the sealed class:
```kotlin
sealed class Screen(val route: String) {
    object FirstRun : Screen("first_run")
    object WelcomeBack : Screen("welcome_back")
    object BrainDump : Screen("brain_dump")
    object EnergyCheck : Screen("energy_check")
    object Processing : Screen("processing")
    object Dashboard : Screen("dashboard")
    object AnchorFocus : Screen("anchor_focus")
    object SessionClose : Screen("session_close")
    object Journey : Screen("journey")
    object Settings : Screen("settings")
    object Crisis : Screen("crisis")
}
```

### 3. Update NavHost with State-Based Routing

Replace the NavHost content with:

```kotlin
NavHost(
    navController = navController,
    startDestination = when (viewModel.uiState) {
        is SessionUiState.FirstRun -> "first_run"
        is SessionUiState.WelcomeBack -> "welcome_back"
        else -> "brain_dump"
    }
) {
    // First Run
    composable("first_run") {
        FirstRunScreen(
            onStartFirstSession = {
                viewModel.startNewSession()
                navController.navigate("brain_dump")
            }
        )
    }

    // Welcome Back
    composable("welcome_back") {
        val state = viewModel.uiState as? SessionUiState.WelcomeBack
        WelcomeBackScreen(
            lastAnchor = state?.lastAnchor,
            onContinue = {
                viewModel.continueLastSession()
                navController.navigate("dashboard")
            },
            onStartFresh = {
                viewModel.startNewSession()
                navController.navigate("brain_dump")
            }
        )
    }

    // Brain Dump
    composable("brain_dump") {
        BrainDumpScreen(
            animatedVisibilityScope = this,
            sharedTransitionScope = this@SharedTransitionLayout,
            onNext = { input ->
                viewModel.currentInput = input
                navController.navigate("energy_check")
            },
            onCrisis = { navController.navigate("crisis") }
        )
    }

    // Energy Check
    composable("energy_check") {
        EnergyCheckScreen(
            animatedVisibilityScope = this,
            sharedTransitionScope = this@SharedTransitionLayout,
            onSelectionChanged = { viewModel.selectedEnergy = it },
            onReady = {
                viewModel.submitBrainDump()
                navController.navigate("processing")
            }
        )
    }

    // Processing
    composable("processing") {
        ProcessingScreen(
            animatedVisibilityScope = this,
            sharedTransitionScope = this@SharedTransitionLayout,
            onComplete = {}
        )
        LaunchedEffect(viewModel.uiState) {
            when (viewModel.uiState) {
                is SessionUiState.Success -> {
                    navController.navigate("dashboard") {
                        popUpTo("brain_dump") { inclusive = false }
                    }
                }
                is SessionUiState.Error -> {
                    navController.popBackStack("brain_dump", false)
                }
                else -> {}
            }
        }
    }

    // Dashboard
    composable("dashboard") {
        DashboardScreen(
            animatedVisibilityScope = this,
            sharedTransitionScope = this@SharedTransitionLayout,
            uiState = viewModel.uiState,
            onStartReflection = { navController.navigate("brain_dump") },
            onAnchorClick = { anchor, gentleSteps ->
                viewModel.focusOnAnchor(anchor, gentleSteps)
                navController.navigate("anchor_focus")
            }
        )
    }

    // Anchor Focus (mode screen - no tab bar)
    composable("anchor_focus") {
        val state = viewModel.uiState as? SessionUiState.AnchorFocus
        if (state != null) {
            AnchorFocusScreen(
                anchorTask = state.anchor,
                gentleSteps = state.gentleSteps,
                onComplete = {
                    viewModel.completeAnchor()
                    navController.navigate("session_close")
                }
            )
        }
    }

    // Session Close
    composable("session_close") {
        SessionCloseScreen(
            onBackToHome = {
                viewModel.returnToHome()
                navController.navigate("welcome_back") {
                    popUpTo("brain_dump") { inclusive = true }
                }
            },
            onViewSession = {
                viewModel.viewFullSession()
                navController.navigate("dashboard")
            }
        )
    }

    // Journey
    composable("journey") {
        JourneyScreen(
            viewModel = viewModel,
            onStartReflection = { navController.navigate("brain_dump") }
        )
    }

    // Settings
    composable("settings") {
        SettingsScreen(viewModel)
    }

    // Crisis (mode screen - no tab bar)
    composable("crisis") {
        CrisisSupportScreen(
            onClose = { navController.popBackStack() }
        )
    }
}
```

### 4. Handle TabBar Navigation

The `MindSpaceTabBar` is inside each screen. Wire its clicks to navigation:

Add to each screen that has TabBar (Dashboard, Journey, Settings):
```kotlin
onTabClick = { tab ->
    when (tab) {
        "dump" -> navController.navigate("brain_dump")
        "plan" -> navController.navigate("dashboard")
        "journey" -> navController.navigate("journey")
        "you" -> navController.navigate("settings")
    }
}
```

### 5. Simplify Scaffold

```kotlin
Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background
) { innerPadding ->
    NavHost(...) { ... }
}
```

No topBar, no bottomBar - screens handle their own chrome.

## 📊 Navigation Flow Summary

```
FirstRun (new user)
  └─> BrainDump

WelcomeBack (returning)
  ├─> Continue → Dashboard
  └─> Start Fresh → BrainDump

BrainDump
  └─> EnergyCheck
      └─> Processing
          └─> Dashboard
              └─> AnchorFocus (tap anchor)
                  └─> SessionClose
                      ├─> Back to Home → WelcomeBack
                      └─> View Session → Dashboard

TabBar (on Dashboard, Journey, Settings):
  - Dump → BrainDump
  - Plan → Dashboard
  - Journey → Journey
  - You → Settings

Crisis (from BrainDump):
  - Mode screen (no tab bar)
  - Back → returns to previous
```

## 🎯 Final Steps

1. **Update MainActivity.kt** with the structure above
2. **Remove old navigation chrome** (top/bottom bars)
3. **Wire TabBar clicks** in each screen
4. **Test the complete flow**
5. **Build and run**

## ✨ Result

A fully integrated, pixel-perfect implementation of the MindSpace design with:
- Quiet premium aesthetic
- Serif typography warmth
- Document-style layouts
- State-aware navigation
- Energy-adaptive dashboards
- Complete user flow from first run to returning sessions

**Everything is ready to wire up!**
