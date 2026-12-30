plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}
android {
    namespace = "pl.mojealterego.gradlapar"
    compileSdk = 35
    buildToolsVersion = "35.0.0"
    defaultConfig {
        applicationId = "pl.mojealterego.gradlapar"
        minSdk = 26
        targetSdk = 35
        versionCode = 105
        versionName = "1.105.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildTypes {
        // Punkt 141: mock billingu wyłącznie jako jawny tryb dev — flaga
        // BillingBuildFlag141 per build type (src/debug vs src/release,
        // Kotlin; BuildConfig generowałby źródło Java i wymagał javac).
        // Punkt 144: AdMob — ID przez placeholdery manifestu. Debug:
        // oficjalne testowe ID Google (reklamy testowe). Release: ID
        // właściciela z właściwości Gradle admobAppId/admobBannerUnitId/
        // admobInterstitialUnitId/admobRewardedUnitId (np. w
        // ~/.gradle/gradle.properties, poza repo); brak = puste =
        // reklamy wyłączone, SDK nie jest inicjalizowane. Testowe ID
        // w release odrzuca dodatkowo AdMobPolicy144 (fail-closed).
        debug {
            manifestPlaceholders["admobAppId"] =
                "ca-app-pub-3940256099942544~3347511713"
            manifestPlaceholders["admobBannerUnitId"] =
                "ca-app-pub-3940256099942544/6300978111"
            manifestPlaceholders["admobInterstitialUnitId"] =
                "ca-app-pub-3940256099942544/1033173712"
            manifestPlaceholders["admobRewardedUnitId"] =
                "ca-app-pub-3940256099942544/5224354917"
        }
        release {
            manifestPlaceholders["admobAppId"] =
                (project.findProperty("admobAppId") as String?) ?: ""
            manifestPlaceholders["admobBannerUnitId"] =
                (project.findProperty("admobBannerUnitId") as String?) ?: ""
            manifestPlaceholders["admobInterstitialUnitId"] =
                (project.findProperty("admobInterstitialUnitId") as String?) ?: ""
            manifestPlaceholders["admobRewardedUnitId"] =
                (project.findProperty("admobRewardedUnitId") as String?) ?: ""
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    testOptions { unitTests.isReturnDefaultValues = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.animation:animation")
    implementation("androidx.activity:activity-compose:1.10.0")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    // Punkt 124 (audyt): usunięte martwe zależności implementation
    // material-icons-extended i ui-tooling-preview (0 użyć Icons./@Preview
    // w src/main; R8 i tak je wycinał, zysk = czas buildu i rozmiar dex debug).
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    // Punkt 122: silnik mediów WebRTC (org.webrtc, BSD-3) z Maven Central.
    // AAR ~48 MB (4 ABI); .so arm64-v8a ~12,3 MB — przy publikacji AAB
    // Play dzieli po ABI. Sygnalizacja/ICE: backend (punkt 107), bez
    // kluczy w aplikacji, bez nagrywania.
    implementation("io.github.webrtc-sdk:android:150.7871.10")
    // Punkt 141: prawdziwy klient Google Play Billing (aktualna stabilna
    // 9.2.1 z Google Maven). Artefakt `billing`, nie `billing-ktx`:
    // ktx 9.2.1 wymaga kotlin-stdlib 2.3, projekt kompiluje Kotlin
    // 2.0.21 — opakowania korutynowe na listenerach robi
    // data/PlayBillingClient141.kt. Produkty planów tworzy właściciel
    // w Play Console; bez nich UI pokazuje uczciwy komunikat.
    implementation("com.android.billingclient:billing:9.2.1")
    // Punkt 144: prawdziwy Google Mobile Ads (AdMob) 24.4.0 + UMP
    // (User Messaging Platform) 4.0.0 z Google Maven, artefakty
    // z zależnościami przechodnimi w lokalnym mirrorze (Gradle
    // offline). Nie 25.6.0 (najnowsza): jej metadane Kotlina 2.4 są
    // nieczytelne dla kompilatora projektu 2.0.21 (jak billing-ktx
    // w punkcie 141); 24.4.0 to najnowsza zgodna z tym toolchainem.
    // SDK inicjalizowane tylko przy
    // poprawnej konfiguracji ID (data/AdMobClient144.kt); bez konta
    // AdMob właściciela reklamy są wyłączone i UI mówi to uczciwie.
    implementation("com.google.android.gms:play-services-ads:24.4.0")
    implementation("com.google.android.ump:user-messaging-platform:4.0.0")
    testImplementation("junit:junit:4.13.2")
    debugImplementation("androidx.compose.ui:ui-tooling")
    // Punkt 108: testy instrumented Compose (wersja ui-test z BOM 2024.12.01
    // zadeklarowanego wyżej przez implementation(platform(...))).
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

