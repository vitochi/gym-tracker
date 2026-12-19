# AGENTS.md

## Project Overview
- **App:** Gym free-weight & machine workout tracker (Android).
- **Tech Stack:** Kotlin, Jetpack Compose (Material 3), local-first persistence (e.g., Room / DataStore).
- **UI & Copy Language:** Spanish (`es`) for all screens, labels, exercise names/tips, empty states, and actions.
- **Prompting Style:** Concise, incremental, and token-efficient.

## UI & Design Standards (Jetpack Compose + Material 3)
- Use **Material 3** components, `MaterialTheme.colorScheme`, and `MaterialTheme.typography` consistently across all screens.
- **Gym Usability & Ergonomics:**
    - Design for one-handed mobile use: keep primary actions and set-logging inputs reachable and touch targets at least `48.dp`.
    - Maintain high contrast, clear visual hierarchy (exercise title -> previous session comparison -> current set inputs), and generous spacing (`8.dp` / `16.dp` grid).
    - Use numeric keyboards (`KeyboardType.Decimal` / `KeyboardType.Number`) for weight and rep inputs.
    - Ensure Spanish labels never truncate or overlap on compact phone screens.

## Architecture & Conventions
- Separate layers cleanly:
    - `data/` (local database/entities, repositories, JSON/CSV backup export/import)
    - `domain/` (3/4/5-day split rules, weight normalization logic, session comparison, progression stats)
    - `ui/` (Compose screens, ViewModels/state, animated SVG exercise technique components)
- Offline-first by default. Keep business rules independent from UI widgets.

## Skills Usage
- **`svg-character-animation` (OpenMontage) & `molauu/svg-character-animator`:**
    - Generate standalone, lightweight animated `.svg` files for exercise technique demonstrations and save them under `app/src/main/assets/exercises/`.
    - **Android/Compose Integration Rule:** Because Jetpack Compose does not natively play animated SVG tags (`<animate>` / CSS keyframes), render these `.svg` assets using a reusable, transparent, non-interactive `WebView` composable (`AndroidView`) sized cleanly to the card container.

## Core Functional Requirements
1. **Routine Builder:** Create/edit routines with selectable **3, 4, or 5 training days** and assign exercises (machines or free weights).
2. **Exercise Weight Mode:** Support weight unit (`kg`/`lb`) and weight load type for free weights (**total weight** vs. **per dumbbell/side**) plus machine weight/stack.
3. **Active Day / Session Screen:**
    - View full day routine and animated SVG technique guide per exercise.
    - Log **sets, reps per set, and lifted weight** for each set.
    - **Live Previous-Session Comparison:** Display the previous session's weight/reps inline while logging each exercise/set.
    - **Optional Rest Timer:** Toggleable/optional rest timer between sets (must not block logging).
4. **Progress Statistics:** Track lift progression over time per exercise (max weight, working weight, volume, session history) respecting weight load mode.
5. **Backup (Export / Import):** Export and import full routines and workout history as **JSON** (and optional CSV export for logs).

## Working Rules for OpenCode
- Inspect existing files before modifying; keep diffs minimal and focused.
- Do not add unnecessary libraries or cloud dependencies.
- Ensure all user-facing strings are natural Spanish.