# Skrip Otomatis Penyusun Proyek Android OverlayTester
$root = "$env:USERPROFILE\Desktop\Proyek_OverlayTester_Siap_Upload"

# 1. Buat Struktur Folder Lengkap
$folders = @(
    "$root\.github\workflows",
    "$root\gradle\wrapper",
    "$root\app\src\main\java\com\testing\overlaymenu",
    "$root\app\src\main\res\drawable",
    "$root\app\src\main\res\layout",
    "$root\app\src\main\res\values",
    "$root\app\src\main\res\xml"
)
foreach ($f in $folders) { New-Item -ItemType Directory -Force -Path $f | Out-Null }

# 2. Buat File Pelengkap Gradle Root & App
Set-Content -Path "$root\settings.gradle.kts" -Value @'
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}
rootProject.name = "OverlayTester"
include(":app")
'@

Set-Content -Path "$root\build.gradle.kts" -Value @'
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
}
'@

Set-Content -Path "$root\gradle.properties" -Value @'
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
'@

Set-Content -Path "$root\app\build.gradle.kts" -Value @'
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.testing.overlaymenu"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.testing.overlaymenu"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
}
'@

Set-Content -Path "$root\app\src\main\res\values\strings.xml" -Value @'
<resources>
    <string name="app_name">Overlay Tester</string>
</resources>
'@

# 3. Buat File Workflow GitHub Actions (Tanpa butuh gradlew lokal)
Set-Content -Path "$root\.github\workflows\build-apk.yml" -Value @'
name: Build Android APK

on:
  push:
    branches: [ "main", "master" ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout Kode Proyek
        uses: actions/checkout@v4

      - name: Setup Java JDK 17
        uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Setup Gradle
        uses: gradle/actions/setup-gradle@v3
        with:
          gradle-version: '8.4'

      - name: Build Debug APK
        run: gradle assembleDebug

      - name: Upload File APK Hasil Build
        uses: actions/upload-artifact@v4
        with:
          name: OverlayTester-Debug-APK
          path: app/build/outputs/apk/debug/app-debug.apk
'@

# 4. Salin File Kode Milik Anda (jika berada di folder yang sama dengan skrip ini)
$currentDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$mapping = @{
    "AndroidManifest_3.xml" = "$root\app\src\main\AndroidManifest.xml"
    "AndroidManifest.xml" = "$root\app\src\main\AndroidManifest.xml"
    "bg_red_border_3.xml" = "$root\app\src\main\res\drawable\bg_red_border.xml"
    "bg_red_border.xml" = "$root\app\src\main\res\drawable\bg_red_border.xml"
    "layout_floating_menu_3.xml" = "$root\app\src\main\res\layout\layout_floating_menu.xml"
    "layout_floating_menu.xml" = "$root\app\src\main\res\layout\layout_floating_menu.xml"
    "accessibility_service_config_2.xml" = "$root\app\src\main\res\xml\accessibility_service_config.xml"
    "accessibility_service_config.xml" = "$root\app\src\main\res\xml\accessibility_service_config.xml"
    "FloatingMenuService_3.kt" = "$root\app\src\main\java\com\testing\overlaymenu\FloatingMenuService.kt"
    "FloatingMenuService.kt" = "$root\app\src\main\java\com\testing\overlaymenu\FloatingMenuService.kt"
    "MainActivity_3.kt" = "$root\app\src\main\java\com\testing\overlaymenu\MainActivity.kt"
    "MainActivity.kt" = "$root\app\src\main\java\com\testing\overlaymenu\MainActivity.kt"
    "TouchAssistService_2.kt" = "$root\app\src\main\java\com\testing\overlaymenu\TouchAssistService.kt"
    "TouchAssistService.kt" = "$root\app\src\main\java\com\testing\overlaymenu\TouchAssistService.kt"
}

foreach ($key in $mapping.Keys) {
    $src = Join-Path $currentDir $key
    if (Test-Path $src) {
        Copy-Item -Path $src -Destination $mapping[$key] -Force
    }
}

Write-Host "SELESAI! Folder siap upload telah dibuat di Desktop: Proyek_OverlayTester_Siap_Upload" -ForegroundColor Green
Start-Process explorer.exe $root