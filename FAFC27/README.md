# FAFC27 — Football Universe Android prototype v0.3

A native Android app built with Kotlin and Jetpack Compose. Visual direction: minimalist black and crimson.

## Open and build
1. Install Android Studio and JDK 17.
2. Open the `FAFC27` folder in Android Studio.
3. Allow Gradle sync (internet is required to fetch dependencies).
4. Choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

## Implemented in this prototype
- 2–10 human managers, manager names, budgets and squad-size settings.
- Auction pool contains named real footballers only (no generated academy-player placeholders).
- Human managers get first chance to sign a player. AI rival clubs enter only after every human manager passes on that player.
- AI rival clubs have budgets and squads; they can sign auction players and buy eligible players from manager clubs in the transfer market.
- Player profile dialog with position, nationality, estimated value, overall rating, and an online portrait/current-club lookup through TheSportsDB where records are available.
- Manager-to-manager transfers with budget and squad updates; AI clubs can also buy from manager squads.
- Each manager chooses a country/league and one real club to replace. Duplicate club replacements are blocked.
- Free-position tactical board: choose a squad player and tap a pitch zone to place them, up to 11 starters. The displayed shape follows the number of placed players in each pitch band.
- Tactical styles: Balanced, Possession, High Press, Counter and Direct.
- Statistical match simulation uses squad/lineup ratings and selected tactical style.
- Black/crimson UI and responsive Compose layouts.

## Data and simulation limitations
- The included named-player auction pool is a curated sample, not a complete global database.
- Portrait, nationality, age and current-team lookup uses TheSportsDB's public test endpoint when available. Results may be missing, delayed or inaccurate; verify before treating transfers or affiliations as official.
- The in-app saved club labels and estimated player values are prototype data, not a live transfer feed. The market updates transfers made inside this game session, not all real-world transfers automatically.
- The match engine is statistical and text-based. It is not a full physics-based or 3D match engine and does not yet model every football rule, player movement or event.
- No online multiplayer, cloud saves, contracts/wages, transfer negotiations, full competition formats or production-ready live database integration yet.

## Network and privacy
The app requests internet access only for the optional player portrait/profile lookup. If the lookup fails, the profile falls back to saved prototype data and initials.
