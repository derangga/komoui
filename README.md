# KomoUI

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Maven Central](https://img.shields.io/maven-central/v/io.github.derangga/komoui)](https://central.sonatype.com/artifact/io.github.derangga/komoui)

**KomoUI** (Kotlin Modern UI) is a Compose Multiplatform UI component library for Android, iOS, desktop (JVM) and web (wasmJs). Beautifully designed, customizable components with a Material 3 foundation.

Docs with live previews: [komoui.site](https://komoui.site)

## Overview

KomoUI brings a clean, modern component system to Compose Multiplatform:

- **Accessibility** — components are designed with accessibility in mind.
- **Customization** — easily themeable and adaptable to your application's design tokens.
- **Developer Experience** — simple, intuitive APIs that feel native to Compose.

## Requirements

- Kotlin 2.4.x
- Compose Multiplatform 1.13.x
- Android: `compileSdk` 37.1 (required by Compose 1.13) and Android Gradle Plugin 9.1.0 or newer
- Android: `minSdk` 24. Below API 26, enable [core library desugaring](https://developer.android.com/studio/write/java8-support#library-desugaring) if you use the date and time components, which rely on `java.time`.
- iOS: arm64, simulatorArm64 (Compose 1.13 dropped the Intel simulator target `iosX64`)
- Desktop: JVM. Remote images in `Avatar` load through the Ktor Java engine.
- Web: wasmJs in the browser. `LocalDate.format(pattern)` and `LocalDateTime.format(pattern)` support only the `y`, `M`, `d`, `H`, `h`, `m`, `s` and `a` tokens, with English names.

## Installation

Add the dependency to your module's `build.gradle.kts`. The latest version lives on the [release tags](https://github.com/derangga/komoui/tags).

```kotlin
dependencies {
    implementation("io.github.derangga:komoui:0.5.0")
}
```

Release 0.4.1 was built with Kotlin 2.2.20 and Compose Multiplatform 1.10.2. The requirements above, the desktop and web targets, and some components below arrive with 0.5.0.

## Quick Start

Wrap your content in `KomoTheme` and start using components:

```kotlin
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KomoTheme {
                // your screen / navigation / components
            }
        }
    }
}
```

Use any component — they're unprefixed (`Button`, `Card`, `Dialog`, …):

```kotlin
import com.komoui.components.Button
import com.komoui.components.Input

@Composable
fun MyScreen() {
    var text by remember { mutableStateOf("") }

    Input(
        value = text,
        onValueChange = { text = it },
        placeholder = "Enter your name",
    )
    Button(onClick = { /* handle click */ }) {
        Text("Submit")
    }
}
```

Access design tokens via the `MaterialTheme.styles` extension:

```kotlin
KomoTheme {
    Column {
        Text(
            text = "Account",
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.styles.foreground,
        )
        Text(
            text = "Make changes to your account here.",
            fontSize = 14.sp,
            color = MaterialTheme.styles.mutedForeground,
        )
    }
}
```

`MaterialTheme.radius` and `MaterialTheme.isDark` are also available.

## Components

Accordion · Alert · AlertDialog · AspectRatio · Avatar · Badge · Breadcrumb · Button · ButtonGroup · Calendar · Card · Carousel · Charts (Bar/Line/Area/Pie/Radial) · Checkbox · Collapsible · Combobox · Command · DataTable · DatePicker · Dialog · Drawer · DropdownMenu · Empty · Field · HoverCard · Input · InputGroup · InputOTP · Kbd · Label · MultiSelect · Pagination · Popover · Progress · RadioButton · RangeSlider · ScrollArea · Select · Separator · Sheet · Sidebar · Skeleton · Slider · Sonner · Spinner · Switch · Table · Tabs · Textarea · TimePicker · Toggle · ToggleGroup · Tooltip

## Use with AI agents

KomoUI ships a skill that teaches coding agents how to set up and use the library. Install it into your project with the [skills CLI](https://github.com/vercel-labs/skills):

```bash
npx skills add derangga/komoui#<your komoui version> --skill komoui
```

Pinning to your version keeps the skill matched to your dependency. Releases up to 0.4.1 contain no skill, so on those leave out the `#<version>` part:

```bash
npx skills add derangga/komoui --skill komoui
```

## Migrating from `shadcn-ui-kmp`

KomoUI is the rebranded continuation of the `shadcn-ui-kmp` library. If you depend on `io.github.derangga:shadcn-ui-kmp:0.2.x`, see [MIGRATION.md](MIGRATION.md) for the (short) checklist: new coordinate, package rename, theme rename. The old artifact is end-of-life and will receive no further releases.

## Acknowledgments

KomoUI is an **independent open-source project** and is **not affiliated** with shadcn or shadcn/ui.

It is a port inspired by the excellent [shadcn/ui](https://github.com/shadcn-ui/ui) design system and component style, adapted for Jetpack Compose and Kotlin Multiplatform. We sincerely thank shadcn for creating and open-sourcing the original components under the MIT license, which made this port possible.

## License

[MIT](LICENSE.md) — see the LICENSE for full text, including the preserved upstream copyright notice.
