# AdsManager

Reusable AdMob + UMP consent stack for Android apps.

## Installation

Add JitPack to your root `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.umirtech:AdsManager:1.0.3")
}
```

## Usage

Initialize once from `Application.onCreate`:

```kotlin
AdsManager.init(
    this,
    AdsManagerConfig(
        imageNativeUnitId = "...",
        videoNativeUnitId = "...",
        interstitialUnitId = "...",
        rewardedUnitId = "...",
        onConsentResolved = { allowed -> /* wire analytics consent */ },
    ),
)
```

Then request consent from an Activity:

```kotlin
AdsManager.requestConsent(this)
```

`AdsManager.init(...)` also starts `NetworkMonitor` automatically (host apps no
longer need to call `NetworkMonitor.start(...)` themselves); native ad requests
are gated until network connectivity is available.

Debug behavior is based on the **host app's** debuggable flag, not on this
library's build type. Debuggable host apps automatically use Google's test ad
units, UMP debug geography (default EEA), optional `resetConsentInDebug`, and
`testDeviceIds`. Release host apps use the configured production unit IDs and
real UMP geography.

To force the UMP test form on every debug launch:

```kotlin
AdsManagerConfig(
    /* unit IDs ... */
    resetConsentInDebug = true,
    debugConsentGeography = ConsentDebugGeography.EEA,
)
```

See the source for the full API.
