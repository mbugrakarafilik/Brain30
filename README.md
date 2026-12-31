This is a Kotlin Multiplatform project targeting Android, iOS.

Ekranlar her platformun kendi dilinde yazılır, kalan her şey ortaktır.

* [/androidApp](./androidApp/src): Jetpack Compose ekranları
* [/iosApp](./iosApp/iosApp): SwiftUI ekranları
* [/sharedLogic](./sharedLogic/src): modeller, oyun kuralları, kayıt ve ViewModel'ler

### Running the apps

Use the run configurations provided by the run widget in your IDE's toolbar. You can also use these commands and options:

- Android app: `./gradlew :androidApp:assembleDebug`
- iOS app: open the [/iosApp](./iosApp) directory in Xcode and run it from there.

### Running tests

Use the run button in your IDE's editor gutter, or run tests using Gradle tasks:

- Android tests: `./gradlew :sharedLogic:testDebugUnitTest`
- iOS tests: `./gradlew :sharedLogic:iosSimulatorArm64Test`

---

Learn more about [Kotlin Multiplatform](https://www.jetbrains.com/help/kotlin-multiplatform-dev/get-started.html)…
