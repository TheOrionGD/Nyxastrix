# Contributing to Nyxastrix

## Prerequisites

- Android Studio with Android SDK Platform 36
- JDK compatible with Java 11 source/target compatibility
- Android device/emulator with API 24 or newer
- Gradle 9.3.1 or a compatible Android Studio Gradle toolchain

The repository currently references a Gradle wrapper distribution, but wrapper scripts/JAR are not committed. Do not assume `gradlew` or `gradlew.bat` is available until it is added.

## Set up

```bash
git clone https://github.com/TheOrionGD/Nyxastrix.git
cd Nyxastrix
```

Open the repository in Android Studio and synchronize Gradle. Debug builds do not require `.env` variables.

## Repository workflow

No branch naming convention or approved merge workflow is encoded in repository configuration. Contributors should confirm the current maintainer workflow through the issue or pull request discussion before merging.

## Coding standards

- Use Kotlin and existing Jetpack Compose patterns.
- Keep ViewModels responsible for state, repositories for persistence operations, and engines for isolated game rules.
- Preserve the `C0C0C0`/`C9A227`/`D4AF77` visual identity in documentation and `#242424`/red palette in application UI.
- Add focused tests to `app/src/test/java/com/example`.
- Keep `README.md` and supporting documents consistent with verified source behavior.

## Commit conventions

The repository does not define a formal commit message convention. Use a concise imperative subject with an optional scope, for example:

```text
fix(tactical-grid): prevent negative action points
```

## Testing

Once Gradle wrapper/toolchain availability is resolved, run:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

For instrumented tests:

```bash
gradle :app:connectedAndroidTest
```

Do not claim test success unless a local or CI run reports success. Existing test areas include tactical grid, hacking terminal, lifecycle, ViewModel/DataStore, and instrumentation.

## Pull requests

Include:

- The issue or requirement being addressed
- Implementation summary
- Affected modules
- Test commands and actual results
- Screenshots or video for UI changes
- Migration or configuration implications
- Documentation updates

Keep changes scoped to the selected repository. Never commit keystores, passwords, API keys, production secrets, or generated local database files.

Related: [Architecture](ARCHITECTURE.md) · [Technology stack](TECH_STACK.md) · [Acceptance criteria](ACCEPTANCE_CRITERIA.md).
