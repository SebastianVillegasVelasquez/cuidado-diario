# cuidado-diario

Android app built with Kotlin and Jetpack Compose.

## Requirements

- Android Studio with Android SDK 37
- JDK 25 (Gradle daemon toolchain)

## Setup

```sh
./gradlew installGitHooks
```

This installs the `pre-commit` (formatting and static analysis) and `commit-msg`
([Conventional Commits](https://www.conventionalcommits.org)) hooks. Run it again if the hooks change.

## Commands

| Command | Description |
| --- | --- |
| `./gradlew spotlessApply` | Format the code |
| `./gradlew spotlessCheck detekt lintDebug` | Run all quality checks |
| `./gradlew testDebugUnitTest` | Run unit tests |
| `./gradlew koverHtmlReportDebug` | Generate the coverage report |
| `./gradlew connectedDebugAndroidTest` | Run instrumented tests on a device |

## License

[Apache 2.0](LICENSE)
