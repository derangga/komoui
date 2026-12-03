# KomoUI

shadcn/ui-style component library for Compose Multiplatform (Android, iOS, desktop JVM and wasmJs web), built on Material 3. Published as `io.github.derangga:komoui` on Maven Central.

## Map

- `komoui/` is the published library. Components live in `src/commonMain/kotlin/com/komoui/components/`, with multi-file components in subfolders (`sidebar/`, `sonner/`, `charts/`). Theme code is in `themes/`, platform `expect`/`actual` in `kmp/`.
- `composeApp/` is the demo app's shared code, built as the iOS framework. Each component has a demo page in `src/commonMain/kotlin/com/komoui/demo/pages/components/`.
- `androidApp/` and `iosApp/` are thin launchers for the demo. The desktop and web entry points are `main.kt` in `composeApp/src/jvmMain` and `composeApp/src/wasmJsMain`.
- Versions and targets are in `gradle/libs.versions.toml` and the module `build.gradle.kts` files.

## Commands

```bash
./gradlew :komoui:allTests            # library tests, all platforms
./gradlew :komoui:build               # build the library
./gradlew :composeApp:build           # demo shared code + iOS framework
./gradlew :androidApp:assembleDebug   # Android demo
./gradlew :composeApp:run             # desktop demo
./gradlew :composeApp:wasmJsBrowserDevelopmentRun  # web demo
```

Releases go through `release.sh` (master only), which tags the version. A tag push publishes to Maven Central via `.github/workflows/maven-central.yml`.

## Writing a component

- One public `@Composable` per file, named after the file, with KDoc. Put its variant and size enums in the same file (`ButtonVariant`, `ButtonSize`).
- Parameter order: primary value or callback first, `Modifier` second.
- Read colors, radius and dark mode from `MaterialTheme.styles`, `MaterialTheme.radius` and `MaterialTheme.isDark`. Every color comes from the theme, so a theme switch restyles every component.
- Helpers are `internal` or `private`.
- Write in `commonMain`. Add platform code only when a platform API requires it, through `expect`/`actual`.
- Add a demo page for every new component. Match the style of a neighbouring page such as `ButtonPage.kt`.
- Add every new public composable to the component index in `skills/komoui/SKILL.md`, the skill that library users install. `./check-skill.sh` fails otherwise.
- Put pure logic (layout math, formatting, item calculation) in functions that `commonTest` can cover. See `PaginationItemsTest` and `TimePickerTest`.
- Follow the neighbouring components for anything not listed here.

## Commits

Subjects use `feat:`, `fix:` or `perf:` prefixes. Check `git log --oneline -10` before writing one.
