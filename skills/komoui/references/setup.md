# Setup

## Requirements

| | 0.4.1 | 0.5.0 |
|---|---|---|
| Kotlin | 2.2.20 | 2.4.x |
| Compose Multiplatform | 1.10.2 | 1.13.x |
| Targets | Android, iOS | Android, iOS, desktop (JVM), web (wasmJs) |

Android needs `minSdk` 24. Below API 26, enable [core library desugaring](https://developer.android.com/studio/write/java8-support#library-desugaring) if you use the date and time components, which rely on `java.time`. KomoUI 0.5.0 also needs `compileSdk` 37.1 and Android Gradle Plugin 9.1.0 or newer, and drops the `iosX64` simulator target.

## Dependency

```kotlin
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("io.github.derangga:komoui:<version>")
        }
    }
}
```

In an Android-only app, put the `implementation` line in the app module's `dependencies` block. iOS consumers of the XCFramework use `import KomoUI`.

## Extra dependencies

Declare these yourself when your code uses their types. KomoUI does not expose material-icons-extended, and 0.4.1 does not expose kotlinx-datetime either:

- `org.jetbrains.kotlinx:kotlinx-datetime:0.7.1` for `Calendar` and `DatePicker`, with KomoUI 0.4.1 only. KomoUI 0.5.0 brings kotlinx-datetime 0.8.0 with it. If you keep your own declaration, use 0.8.0 or newer.
- `org.jetbrains.compose.material:material-icons-extended:1.7.3` for Material icons.

## Moving off `shadcn-ui-kmp`

KomoUI continues `io.github.derangga:shadcn-ui-kmp`, which gets no more releases.

1. Replace the coordinate with `io.github.derangga:komoui:<version>`.
2. Replace `com.shadcn.ui` with `com.komoui` in all imports.
3. Rename `ShadcnTheme` to `KomoTheme`, `ShadcnStyles` to `KomoStyles`, `ShadcnRadius` to `KomoRadius`, and the theme parameters `shadcnLightColors`, `shadcnDarkColors`, `shadcnRadius` to `komoLightColors`, `komoDarkColors`, `komoRadius`.
4. From 0.4.0 the toast package is `components.sonner`. It was `components.sooner` before.
