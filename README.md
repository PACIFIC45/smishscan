# SmishScan

A Deterministic Finite Automaton classifier for detecting phishing in SMS messages and embedded links.
COSC 302 – Automata and Language Theory, PUP Sta. Mesa, BSCS 3-1N, Group 13.

SmishScan builds **one DFA** directly from six smishing rules (R1–R6). Each incoming SMS is split into text and links, converted to symbols, and read through the DFA in a single pass. If an accepting state is reached, the user gets a notification naming the matched rule.

---

## 1. What to install

| Tool | Version | Notes |
|---|---|---|
| Android Studio | Koala (2024.1) or newer | Bundles JDK 17 and the Android SDK manager |
| JDK | 17 | Android Studio's bundled JDK is fine; do not install a different one |
| Android SDK | Platform 34 | SDK Manager → SDK Platforms → "Android 14.0 (API 34)" |
| Git | any recent | https://git-scm.com |
| A GitHub account | | One shared repo for all three coders |

Optional but recommended: a real Android phone (Android 8.0+) with USB debugging on. The emulator works too, see section 4.

## 2. Get the project running

1. **Clone** the repo:
   ```
   git clone <your-repo-url>
   cd smishscan
   ```
2. In Android Studio choose **File → Open** and select the `smishscan` folder (the one containing `settings.gradle.kts`).
3. Android Studio reads `gradle/wrapper/gradle-wrapper.properties` and downloads Gradle 8.7 by itself. Wait for **Sync** to finish (first time takes several minutes).
4. If it asks for the SDK, accept the prompt to install Android SDK Platform 34.
5. Press **Run ▶** with an emulator or phone selected. You should see a screen that says "SmishScan".

### Command line (optional)

The Gradle wrapper script is not included. **One person only** should run this once, then commit the generated files:

```
gradle wrapper --gradle-version 8.7     # needs Gradle installed (brew / sdkman / choco)
git add gradlew gradlew.bat gradle/wrapper
git commit -m "Add Gradle wrapper"
```

After that, everyone can run:

```
./gradlew test              # unit tests (Windows: gradlew.bat test)
./gradlew assembleDebug     # builds app/build/outputs/apk/debug/app-debug.apk
```

Without the wrapper you can still run tests inside Android Studio: right-click `app/src/test` → **Run Tests**.

## 3. Project layout

```
app/src/main/java/smishscan/
├── core/          PERSON A   Sym, Step, Rule, Dfa, Rules (R1–R6), DfaBuilder
├── pipeline/      PERSON B   Extractor, Tokenizer, SmishClassifier, Verdict
└── ui/            PERSON C   MainActivity, SmsReceiver, notification, screens
app/src/test/                 Unit tests (A: core/DfaTest, B: pipeline/PipelineTest)
data/                         Sample SMS dataset (CSV: label,language,message)
docs/                         Proposal PDF, diagrams, transition table
```

`core/` and `pipeline/` are plain Kotlin with **no Android imports**, so their tests run on your laptop in seconds without an emulator. Keep it that way.

## 4. Division of work

| Person | Owns | Done when |
|---|---|---|
| **A: Automata core** | `core/` | `DfaBuilder.build(Rules.ALL)` makes a 15-state DFA and every test in `DfaTest` passes. Also add a function that prints the transition table for Figure 2 and the state table. |
| **B: Pipeline** | `pipeline/` | `Extractor`, `Tokenizer`, `SmishClassifier` work and `PipelineTest` passes. Then write a benchmark that measures detection rate, false positives, and scan time vs. message length on `data/`. |
| **C: Android app** | `ui/`, `AndroidManifest.xml` | Receiver gets an SMS, notification appears naming the rule, tapping opens a screen with the message, rule, and text/link source. Add a flagged-message list and a "paste a message to test" screen. |

**Contract files** are `core/Contracts.kt` and `pipeline/Contracts.kt`. Changing them affects everyone: announce it in the group chat and merge it alone in its own pull request.

Only your **own** folder should change in a normal PR. If you need a change in someone else's folder, ask them.

### Suggested order

1. **Day 1:** everyone reads the contract files. Nobody blocks anybody after that.
2. **A** implements `DfaBuilder` until `DfaTest` is green.
3. **B** writes `Tokenizer` and `Extractor` against hand-written symbol lists; the tests don't need A's DFA. Then fill in `SmishClassifier` once A merges.
4. **C** builds the UI with a fake verdict (hard-code `Verdict(true, listOf(Match("R6", Source.LINK)))`) and swaps in the real classifier after A and B merge.
5. **Integration:** run the app on a phone, send test SMS, then run B's benchmark.

## 5. Git workflow

One person creates an empty GitHub repo, adds the other two as collaborators, then:

```
git init
git add .
git commit -m "Initial scaffold"
git branch -M main
git remote add origin <your-repo-url>
git push -u origin main
```

Daily routine for everyone:

```
git checkout main && git pull
git checkout -b feature/<your-name>-<what>      # e.g. feature/ana-dfa-builder
# ...work, commit often...
git push -u origin feature/<your-name>-<what>
# open a Pull Request on GitHub; one other member reviews and merges
```

Rules: never push straight to `main`; run `./gradlew test` (or the Android Studio test runner) before opening a PR; do not commit `local.properties`, `build/`, or `.idea/` (already in `.gitignore`).

## 6. Testing the SMS flow

### On the emulator

SMS from outside the phone are simulated:

```
adb emu sms send +639171234567 "URGENT! Claim your prize http://gcash-promo.xyz"
```

(`adb` is in `<Android SDK>/platform-tools`; add it to your PATH.) You can also use the emulator's **⋯ → Phone → SMS** panel.

### Grant permissions

On first launch the app must ask for SMS and notification permissions (Person C builds this). During development you can grant them from the command line instead:

```
adb shell pm grant com.smishscan android.permission.RECEIVE_SMS
adb shell pm grant com.smishscan android.permission.READ_SMS
adb shell pm grant com.smishscan android.permission.POST_NOTIFICATIONS
```

### On a real phone

Enable **Developer options → USB debugging**, plug in, accept the prompt, and select the phone in Android Studio. Send yourself an SMS from another phone. On Android 13+ a sideloaded app may need **Settings → Apps → SmishScan → ⋮ → Allow restricted settings** before it can get SMS permission.

## 7. Rules to follow while coding (from the proposal)

- The DFA is built **directly from the patterns**. No regex, no NFA, no epsilon-transitions, anywhere in the core or the pipeline. Use plain string operations (`split`, `startsWith`, `substringBefore`).
- Every state has exactly one transition for every symbol in Σ (restart rule fills the gaps; accepting states are absorbing).
- Text and links are scanned **separately**, each starting from q0.
- `Tokenizer` lowercases its own input and strips punctuation before mapping words to symbols, so `URGENT!!!` and `prize,` still match.
- The app only **flags and warns**. It never blocks, deletes, or reports messages.

## 8. Troubleshooting

| Problem | Fix |
|---|---|
| "Unsupported class file major version" | Settings → Build Tools → Gradle → Gradle JDK → choose the bundled JDK 17 |
| Sync fails to download Gradle | Check internet / proxy; File → Invalidate Caches → Restart |
| `NotImplementedError: An operation is not implemented` | That's a `TODO()` stub that hasn't been filled in yet; expected until the owner implements it |
| SMS arrives but nothing happens | Permissions not granted (section 6), or the receiver is declared but `verdict.smishing` is false |
| Unit tests not found | Make sure the test is under `app/src/test`, not `androidTest` |
| Google Play rejects the app | Expected: Play restricts SMS permissions. Distribute the debug APK directly for the class demo |

## 9. References

The full proposal is in `docs/` (copy the PDF there). The six rules, the symbol set, and the 15-state DFA are defined in Section V.
