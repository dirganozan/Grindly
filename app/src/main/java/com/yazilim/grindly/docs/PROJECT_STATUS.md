# Grindly — Proje Durumu ve Yeni Oturum Devir Notları (Session Handoff)

> **Son Güncelleme:** 2026-12-14  
> **Ana Spesifikasyon:** `app/src/main/java/com/yazilim/grindly/docs/GRINDLY_SPEC.md`  
> **Durum:** Tüm 5 geliştirme aşaması, canlı Firebase entegrasyonu, veri güvenliği sertleştirmeleri ve özel uygulama logosu **tamamlandı ve doğrulandı** (`:app:assembleDebug` başarılı, 24/24 birim test geçiyor, 0 uyarı).

---

## 1. Tamamlanan Aşamalar ve Mimari Özeti

### Aşama 1 — Temel, Bağımlılıklar & Midnight Obsidian RPG Teması
- **Build Stack:** AGP `9.3.3` (Built-in Kotlin `2.2.10`), Gradle `9.5.0`, `compileSdk = 37.1`, `minSdk = 26`, `targetSdk = 36`, Compose BOM `2026.02.01`, Hilt `2.61` + KSP `2.3.6`, Room `2.8.5`, Navigation Compose `2.10.2`, WorkManager `2.12.0`, DataStore `1.3.0`, Firebase BoM `34.19.0`, Credential Manager `1.6.0`, Google ID `1.1.1`.
- **Tema & Tipografi:** `ui/theme/` (`Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt`) — tüm Midnight Obsidian hex renkleri, çevrimdışı gömülü `Plus Jakarta Sans` (400–800, tam Türkçe karakter destekli), sabit genişlikli rakam stilleri (`fontFeatureSettings = "tnum"`).
- **Çift Dil (TR + EN):** `res/values/strings.xml` (EN) ve `res/values-tr/strings.xml` (TR) tam senkronize.
- **Yeniden Kullanılabilir Bileşenler:** `ui/components/GrindlyComponents.kt`, `HeroAvatar.kt`, `RpgDialogs.kt`.

### Aşama 2 — Room Veritabanı (v2), Çekirdek RPG Motoru & Repository Katmanı
- **Room DB (`GrindlyDatabase`, `version = 2`):**
  - `UserProfileEntity` (`unlockedItemIds` alanı `MIGRATION_1_2` ile eklendi)
  - `QuestEntity`
  - `FocusSessionEntity`
  - `ShopItemEntity` (varsayılan katalog `DefaultShopCatalog.kt` içinde)
  - `DailyActivityEntity` (30 günlük ısı haritası & 7/30 günlük analiz)
  - Şema çıktıları: `app/schemas/`
- **Çekirdek Motor (`domain/engine/RpgEngine.kt`):**
  - `requiredXpForLevel(level) = floor(100 * 1.2^(level - 1))`
  - Zorluk ödülleri (`EASY/MEDIUM/HARD`), 25 dk tabanlı orantılı Odak ödülleri (`15/25/45/60 dk`), Pro Hafta Sonu `2x XP`
  - Seviye atlamada `+25 HP`, gece yarısı `-15 HP`/kaçırılan günlük, `HP <= 0` durumunda seviye düşürmeden `XP=0, HP=50`, otomatik **Seri Kalkanı**, ücretsiz `5` günlük alışkanlık sınırı.
- **Repository & Hibrit Bulut Köprüsü:** Atomik Room transaction'lı `UserRepositoryImpl`, `QuestRepositoryImpl`, `FocusRepositoryImpl`, `ShopRepositoryImpl`, `FirestoreSyncService` (`users/{uid}` + `quests`, `focus_sessions`, `daily_activities`).

### Aşama 3 — Kimlik Doğrulama & Kahraman Oluşturma
- **Hibrit Auth (`AuthRepositoryImpl.kt` + `GoogleSignInHelper.kt`):**
  - Firebase E-posta/Şifre (Giriş & Kayıt + satır içi doğrulama `InputValidators.kt`)
  - **Google ile Devam Et:** Credential Manager API ile **`GetSignInWithGoogleOption`** (birincil) + `GetGoogleIdOption` yedeği, `Activity` context garantisi ve dinamik `default_web_client_id` çözümü.
  - **Misafir Modu** + yerel ilerlemeyi kaybetmeden **Misafir → Firebase Hesap Bağlama** (`migrateGuestToAccount`).
- **Onboarding (`HeroCreationScreen.kt`):** Kahraman adı, 6 RPG amblemi, 3 odak hedefi (*Ders & Yazılım*, *Spor & Sağlık*, *Disiplin & Rutin*) ve 3 başlangıç görevi ekleme anahtarı.
- **Navigasyon (`GrindlyNavHost.kt`):** Tip güvenli `@Serializable` rotalar (`SplashRoute`, `AuthRoute`, `HeroCreationRoute`, `MainAppRoute`).

### Aşama 4 — 4 Ana Ekran ve Reaktif ViewModel'ler
1. **Görevler (`ui/quests/QuestsScreen.kt`):** Kompakt Kahraman üst kartı, filtre çipleri, titreşimli görev kartları, `+` FAB Bottom Sheet (hatırlatıcı `TimePicker` + Android 13+ bildirim izni), ücretsiz 5 günlük sınırında Pro modalı, Seviye Atlama kutlama penceresi.
2. **Odaklanma Arenası (`ui/focus/FocusArenaScreen.kt`):** Canvas dairesel ilerleme halkası, `tnum` geri sayım (`15/25/45/60 dk`), ödül önizlemesi, **Odak Kilidi** (geri tuşu + sekme değişim koruması) ve `FLAG_KEEP_SCREEN_ON`.
3. **Kahraman Profili (`ui/profile/HeroProfileScreen.kt`):** Canvas `STR/INT/DIS/FOC` Radar Grafiği + çubuklar, 30 günlük GitHub tarzı ısı haritası, 7/30 günlük RPG raporu, kozmetik kuşanma, Hesap Bağlama / Manuel Bulut Senkronizasyonu / Çıkış / **Hesabı ve Verileri Kalıcı Sil**.
4. **Mağaza & Pro (`ui/shop/ShopScreen.kt`):** Altın Hanı (Can İksiri, Seri Kalkanı, Unvanlar, canlı önizlemeli Avatar Çerçeveleri) + Grindly Pro abonelik kartı.

### Aşama 5 — Arka Plan İşçileri & Abonelik Altyapısı
- **WorkManager (`worker/`):** `MidnightResetWorker` (`00:00:05` periyodik), `QuestReminderWorker` (`HH:mm`), `MidnightScheduleCalculator`, `GrindlyWorkScheduler`, `GrindlyNotificationHelper`.
- **Abonelik Soyutlaması (`domain/billing/` + `data/billing/`):** `SubscriptionManager`, `BillingRepository`, `GrindlyProducts` (`grindly_pro_monthly`, `grindly_pro_yearly`), `FakeBillingRepository` (yalnızca `BuildConfig.DEBUG` içinde çalışan sandbox).

---

## 2. Firebase & Güvenlik Durumu
- **Firebase Projesi:** Yerel `app/google-services.json` ile yapılandırılır (`.gitignore` ile gizli tutulur), paket adı `com.yazilim.grindly`.
- **`app/google-services.json`:** Şablon için `app/google-services.json.example` dosyasını inceleyin. Dosya yerelde mevcutsa `BuildConfig.HAS_GOOGLE_SERVICES = true` olur ve Firebase Auth / Firestore otomatik etkinleşir; yoksa uygulama çevrimdışı Misafir Modunda sorunsuz derlenir ve çalışır.
- **Debug/Release Keystore Parmak İzleri:** Google ile Giriş için SHA-1 / SHA-256 parmak izleri `./gradlew signingReport` komutuyla alınıp Firebase Console'a eklenir (public repoda paylaşılmaz).
- **Firestore Kuralları:** Proje kökündeki `firestore.rules` güncel (`unlockedItemIds` + `deleteUserData` destekli, `default deny`, sıkı `request.auth.uid == uid`).
  - *Hatırlatma:* Güncel `firestore.rules` dosyasının Firebase Console'da **Publish** edilmiş olduğundan emin olunmalı.
- **Uygulanan Güvenlik Sertleştirmeleri:**
  - `android:allowBackup="false"`, `android:usesCleartextTraffic="false"`, `backup_rules.xml` & `data_extraction_rules.xml` dışlamaları
  - `.gitignore` içine `app/google-services.json` eklendi
  - Kullanıcı bazlı kozmetik izolasyonu (`UserProfileEntity.unlockedItemIds`, Room `MIGRATION_1_2`) + `QuestRepositoryImpl` sahiplik kontrolü + çıkışta `testProEntitled` temizliği
  - `FakeBillingRepository` yalnızca `BuildConfig.DEBUG` ile sınırlandı; `release` için R8 (`isMinifyEnabled = true`, `isShrinkResources = true`) + `app/src/main/keepRules/rules.keep` aktif
  - Bildirimlerde `VISIBILITY_PRIVATE` + çıkışta tüm görev hatırlatıcı işçilerinin iptali
  - Google Play uyumlu uygulama içi **Hesabı ve Verileri Kalıcı Sil** akışı

---

## 3. Uygulama Logosu
- Kullanıcı tarafından sağlanan Grindly logosu beyaz kenarlıklardan arındırılıp `L4` yumuşak geçişle işlendi:
  - Adaptive Icon: `drawable/ic_launcher_background.xml` (`#2B343D → #11141B`), `mipmap-*/ic_launcher_foreground.png`, `drawable/ic_launcher_monochrome.xml` (bildirim küçük ikonu + Android 13+ temalı ikon)
  - Legacy Launcher: `mipmap-*/ic_launcher.png` ve `ic_launcher_round.png`
  - Uygulama içi marka logosu: `drawable-nodpi/ic_grindly_logo.png` (`SplashScreen` ve `AuthScreen`'de kullanılıyor)

---

## 4. Geliştirme ve Test Notları
- **JDK Gereksinimi:** OpenJDK 21 (`JAVA_HOME` Android Studio JBR veya JDK 21 kurulumuna yönlendirilmelidir).
- **Windows Türkçe Karakter İçeren Kullanıcı Adı (`C:\Users\<kullanıcı>`) Unit Test Notu:** Gradle Test Executor `@argfile` kodlama uyumsuzluğunu önlemek için CLI'dan birim test çalıştırırken şu komut kullanılır:
  ```powershell
  $env:JAVA_HOME = "<ANDROID_STUDIO_JBR_PATH>"
  .\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --no-daemon "-Dorg.gradle.jvmargs=-Xmx2048m -Dsun.jnu.encoding=windows-1254 -Dfile.encoding=windows-1254"
  ```
- **Mevcut Birim Testler (24/24 Geçiyor):**
  - `RpgEngineTest` (10), `MidnightScheduleCalculatorTest` (5), `InputValidatorsTest` (4), `SubscriptionManagerTest` (3), `UserProfileEntitySecurityTest` (1), `ExampleUnitTest` (1).

---

## 5. Sonraki Oturum İçin Bekleyen / İsteğe Bağlı Adımlar
1. **Gerçek Ödeme Entegrasyonu (Yayın öncesi zorunlu — Pro satışı için):** `RepositoryModule.kt` içinde `FakeBillingRepository` yerine gerçek Google Play Billing Library veya RevenueCat SDK bağlamak + mümkünse `isPro` alanını sunucu tarafında doğrulamak.
2. **İsteğe Bağlı Özellikler:**
   - Pro'ya özel 2–3 ek koyu tema varyantı
   - Mevcut görev düzenleme (`Edit Quest`)
   - Görev silindiğinde Firestore belgesini de silen canlı senkronizasyon
   - Uygulama içi manuel `TR / EN` dil seçici
3. **Play Store Yayına Hazırlık:** Release `keystore` imzalama, imzalı `.aab` (`bundleRelease`) üretimi, Play App Signing SHA-1'i Firebase'e ekleme, gizlilik politikası ve Play Console Veri Güvenliği formu.
