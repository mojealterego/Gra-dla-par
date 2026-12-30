# Gra dla Par — reguły R8/ProGuard (punkt 79)
# Aplikacja nie używa refleksji do własnych klas domenowych (kodeki
# zapisów są ręczne, oparte o tekst), więc nie potrzebujemy szerokich
# -keep. Poniższe reguły są minimalne i uzasadnione:
#
# 1. Kotlin coroutines: ServiceLoader + pola volatile w klasach
#    wewnętrznych (zalecane przez dokumentację kotlinx-coroutines).
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembernames class kotlinx.** {
    volatile <fields>;
}
# 2. Compose: klasy z adnotacją @Stable/@Immutable są obsługiwane przez
#    reguły konsumenckie bibliotek AndroidX; własny kod nie wymaga keep.
# 3. Zachowaj atrybuty potrzebne do czytelnych stacktrace'ów.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
# 4. Punkt 122: org.webrtc — natywna biblioteka woła klasy Javy przez JNI
#    po nazwach (obserwatorzy, capturer, audio), AAR nie niesie reguł
#    konsumenckich, więc zachowujemy cały pakiet bez obfuscacji.
-keep class org.webrtc.** { *; }
-keep interface org.webrtc.** { *; }
-dontwarn org.webrtc.**
