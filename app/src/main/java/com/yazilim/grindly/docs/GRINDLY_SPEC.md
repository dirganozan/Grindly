# **Grindly: RPG Alışkanlık ve Odaklanma — Teknik Spesifikasyon ve Mimari Dokümanı**

# **1\. Proje Özeti**

**Grindly**, modern yerel (native) Android mimarisiyle geliştirilen; oyunlaştırılmış alışkanlık takibi, görev yönetimi ve derin odaklanma (Pomodoro) uygulamasıdır. Kullanıcılar günlük alışkanlıklarını, tek seferlik görevlerini ve odaklanma seanslarını tamamlayarak sanal karakterlerine seviye atlatır; XP (Deneyim Puanı), Altın (Gold) kazanır ve dört temel karakter özelliğini (`STR`, `INT`, `DIS`, `FOC`) geliştirir.

Mimari, **Çevrimdışı Öncelikli ve Bulut Senkronizasyonlu (Offline-First with Cloud Sync)** olarak tasarlanmıştır. Bu sayede yerel veritabanı üzerinden anlık ve kesintisiz hız sunarken, kullanıcı girişi, cihazlar arası yedekleme ve gelecekteki abonelik sistemini (`Grindly Pro`) destekler.

# **2\. Teknoloji Yığını ve Bağımlılıklar**

* **Programlama Dili:** Kotlin (%100)  
* **Arayüz Çatısı (UI Framework):** Jetpack Compose (Material 3\)  
* **Mimari:** MVVM \+ Clean Architecture (UI Katmanı \-\> Domain/UseCase Katmanı \-\> Data/Repository Katmanı)  
* **Yerel Veritabanı:** Room Database (Çevrimdışı öncelikli tek doğruluk kaynağı)  
* **Arka Uç ve Kimlik Doğrulama:** Firebase Authentication (E-posta/Şifre \+ Google ile Giriş) ve Cloud Firestore (Kullanıcı profili, istatistikler ve bulut yedekleme)  
* **Asenkron İşlemler:** Kotlin Coroutines & Flow (Reaktif arayüz durumları için `StateFlow`)  
* **Arka Plan Zamanlayıcı:** WorkManager (Gece yarısı günlük alışkanlık sıfırlama, HP kesintisi hesaplama ve akıllı bildirimler)  
* **Bağımlılık Enjeksiyonu:** Hilt (Dagger-Hilt)  
* **Navigasyon:** Jetpack Navigation Compose (4 ana sekmeli Alt Navigasyon Çubuğu)  
* **Abonelik Altyapısına Hazır:** Google Play Billing Library / RevenueCat SDK soyutlama katmanı (`SubscriptionManager`)

# **3\. Görsel Kimlik ve Göz Yormayan Tema ("Midnight Obsidian RPG")**

Uzun süreli günlük ve gece kullanımlarında göz yorgunluğunu önlemek için arayüzde keskin tam siyah (`#000000`) ve aşırı parlak neon renklerden kaçınılmalıdır. Düşük kontrastlı, yumuşak koyu arduvaz (dark slate) paleti ile sıcak ve yumuşatılmış RPG vurgu renkleri kullanılmalıdır.

## **Renk Paleti**

* **Birincil Arka Plan (Derin Arduvaz):** `#12151C`  
* **Yüzey / Kart Arka Planı:** `#1B202B`  
* **Yükseltilmiş Yüzey / Modal:** `#242B38`  
* **Birincil Vurgu (Yumuşak Mistik İndigo/Mor):** `#7C6FF6`  
* **İkincil Vurgu (Sıcak Kehribar / Altın):** `#EAB308` (Metin ve ikonlar için yumuşatılmış altın `#D4A338`)  
* **XP Çubuğu Rengi (Zümrüt Adaçayı):** `#34D399`  
* **HP Çubuğu Rengi (Yumuşak Mercan/Kızıl):** `#F87171`  
* **Birincil Metin (Kırık Beyaz):** `#F1F5F9`  
* **İkincil Metin (Soğuk Gri):** `#94A3B8`  
* **Kenarlık / Ayırıcı Çizgi:** `#2E3748`

## **Tipografi ve Arayüz Kuralları**

* Okunabilirlik için temiz geometrik sans-serif tipografi (`Inter` veya `Plus Jakarta Sans`) kullanılmalı; XP, HP, Altın ve Odaklanma Sayaçları için rakamların kaymasını önleyen sabit genişlikli rakamlar (`fontFeatureSettings = "tnum"`) tercih edilmelidir.  
* Ağır gölgeler yerine yuvarlatılmış köşeler (kartlar için `16.dp`, buton ve giriş alanları için `12.dp`) ile ince `1.dp` kenarlıklar (`#2E3748`) kullanılmalıdır.  
* XP çubuğu ilerlemesi, görev tamamlama onay kutuları ve seviye atlama kutlamaları için akıcı yay (spring) animasyonları eklenmelidir.

# **4\. Kullanıcı Girişi ve Başlangıç Akışı (Onboarding)**

1. **Açılış ve Oturum Kontrolü:** Uygulama açılışında Firebase Auth oturum durumu kontrol edilir.  
2. **Kimlik Doğrulama Ekranı:**  
   * **Google ile Devam Et** (One-Tap / Credential Manager API).  
   * **E-posta ve Şifre** (Satır içi doğrulama ile Kayıt Ol / Giriş Yap).  
   * **Misafir Modu (Çevrimdışı Devam Et):** Kullanıcının Room DB üzerinden uygulamayı anında kullanmasını sağlar; daha sonra Profil ekranından yerel ilerlemesini kaybetmeden hesap bağlama imkanı sunar.  
3. **Kahraman Oluşturma (İlk Kurulum):**  
   * Kullanıcı Kahraman Adını girer, başlangıç Avatar Amblemini seçer ve ana odak hedefini belirler (ör. *Ders & Yazılım*, *Spor & Sağlık*, *Disiplin & Rutin*).

# **5\. Temel RPG Mekanikleri ve Kuralları**

## **A. Karakter Özellikleri (Statlar)**

Her görev veya alışkanlık dört temel özellikten birine bağlanır:

* **STR (Güç):** Spor, fitness, yürüyüş, fiziksel sağlık.  
* **INT (Zeka):** Ders çalışma, kitap okuma, kodlama, yabancı dil öğrenme.  
* **DIS (Disiplin):** Erken kalkma, kötü alışkanlıkları bırakma, sağlıklı beslenme, ekran süresi sınırları.  
* **FOC (Odak):** Tamamlanan Pomodoro / derin çalışma sayacı seansları.

## **B. XP, Seviye Atlama ve Altın Formülü**

* **Görev Zorluk Dereceleri:**  
  * `EASY` (Kolay): `+15 XP`, `+5 Altın`  
  * `MEDIUM` (Orta): `+30 XP`, `+10 Altın`  
  * `HARD` (Zor): `+50 XP`, `+20 Altın`  
  * **Odaklanma Sayacı Ödülü:** Tamamlanan her `25 dakikalık` seans `+40 XP`, `+15 Altın` ve `+2 FOC` kazandırır. (15, 45 ve 60 dakikalık seçenekler için orantılı olarak ölçeklenir).  
* **Seviye Eğrisi:**  
  * `GerekenXP(seviye) = floor(100 * (1.2 ^ (seviye - 1)))`  
  * `currentXP >= gerekenXP` olduğunda Seviye Atlama penceresi açılır, `+25 HP` can yenilenir ve karakter seviyesi 1 artar.

## **C. Can Puanı (HP) ve Seri (Streak) Sistemi**

* **Maksimum HP:** `100`  
* **Günlük Sıfırlama İşçisi (`WorkManager`):** Yerel saatle her gece `00:00`'da çalışır.  
  * Bir önceki günden tamamlanmayan her `DAILY` (Günlük) alışkanlık için `-15 HP` kesilir.  
  * Eğer `currentHP <= 0` olursa, mevcut seviyedeki `currentXP` ilerlemesi `0`'a sıfırlanır (kullanıcının uygulamayı öfkeyle silmesini önlemek için seviyesi **düşürülmez**) ve `currentHP` değeri `50` olarak yenilenir.  
* **Seriler (Streaks):** En az 1 görevin tamamlandığı ardışık günler `currentStreak` sayacını artırır.

# **6\. Veritabanı Şeması (Room ve Firestore Senkronizasyon Modelleri)**

## **1\. `UserProfileEntity`**

* `uid: String` (Birincil Anahtar \- Firebase UID veya `"local_guest"`)  
* `heroName: String`  
* `email: String?`  
* `avatarId: Int`  
* `selectedTitle: String` (Varsayılan: `"Çaylak Savaşçı"`)  
* `level: Int` (Varsayılan: `1`)  
* `currentXp: Int` (Varsayılan: `0`)  
* `currentHp: Int` (Varsayılan: `100`)  
* `maxHp: Int` (Varsayılan: `100`)  
* `gold: Int` (Varsayılan: `50`)  
* `strPoints: Int`, `intPoints: Int`, `disPoints: Int`, `focPoints: Int`  
* `currentStreak: Int`  
* `isPro: Boolean` (Varsayılan: `false` \- Abonelik yetki bayrağı)  
* `lastSyncTimestamp: Long`

## **2\. `QuestEntity` (Görevler ve Alışkanlıklar)**

* `id: String` (UUID Birincil Anahtar)  
* `userId: String`  
* `title: String`  
* `description: String?`  
* `type: QuestType` (`DAILY`, `ONE_TIME`)  
* `difficulty: Difficulty` (`EASY`, `MEDIUM`, `HARD`)  
* `statCategory: StatCategory` (`STR`, `INT`, `DIS`, `FOC`)  
* `isCompletedToday: Boolean`  
* `streakCount: Int`  
* `reminderTime: String?` (HH:mm formatı)  
* `createdAt: Long`  
* `completedAt: Long?`

## **3\. `FocusSessionEntity`**

* `id: String` (UUID Birincil Anahtar)  
* `userId: String`  
* `durationMinutes: Int`  
* `xpEarned: Int`  
* `goldEarned: Int`  
* `completedAt: Long`

## **4\. `ShopItemEntity`**

* `id: String`  
* `name: String`  
* `description: String`  
* `type: ItemType` (`POTION_HP`, `STREAK_SHIELD`, `AVATAR_FRAME`, `TITLE`)  
* `costGold: Int`  
* `isPurchased: Boolean`  
* `isProOnly: Boolean`

# **7\. Ekran Mimarisi (4 Ana Alt Navigasyon Sekmesi)**

## **Sekme 1: Görevler (Ana Ekran / Quests)**

* **Üst Bilgi Kartı:** Avatar, Kahraman Adı, Seçili Unvan, Seviye Rozeti, animasyonlu XP İlerleme Çubuğu, HP Çubuğu ve Altın Sayacını gösteren kompakt kart.  
* **Filtre Çipleri:** `Tümü`, `Günlük Alışkanlıklar`, `Tek Seferlik`, `Tamamlananlar`.  
* **Görev Listesi:** Stat etiketini (`STR`/`INT`/`DIS`), Zorluk rozetini, kazanılacak XP/Altın bilgisini ve dokunsal titreşimli (haptic feedback) tamamlama kutusunu içeren etkileşimli kartlar.  
* **Ekle Butonu (`+` FAB):** Yeni görev oluşturmak için alt pencere (Bottom Sheet) açar (Başlık, Tür, Zorluk, Stat Kategorisi, İsteğe Bağlı Hatırlatıcı).  
  * *Ücretsiz Sürüm Sınır Mantığı:* Ücretsiz kullanıcılar aynı anda en fazla `5` aktif `DAILY` alışkanlık ekleyebilir; 6\. alışkanlığı eklemeye çalıştıklarında `Grindly Pro` yükseltme ekranı açılır.

## **Sekme 2: Odaklanma Arenası (Pomodoro Sayacı)**

* **Sayaç Ekranı:** Sabit genişlikli geri sayım rakamlarına sahip dairesel animasyonlu ilerleme halkası (`15:00`, `25:00`, `45:00`, `60:00` hazır seçenekleri).  
* **Ödül Önizlemesi:** Seans tamamlandığında kazanılacak net `+XP`, `+Altın` ve `+FOC` miktarını gösterir.  
* **Odak Kilidi Modu:** Kullanıcı seans ortasında çıkmaya çalışırsa ödüllerin yanacağını bildiren uyarı penceresi gösterir. Sayaç çalışırken ekran açık tutulur (`FLAG_KEEP_SCREEN_ON`).

## **Sekme 3: Kahraman Profili ve Analizler**

* **Özellik Dağılımı:** `STR`, `INT`, `DIS` ve `FOC` dağılımını gösteren görsel stat çubukları veya Radar Grafiği.  
* **İstikrar Isı Haritası:** Günlük görev tamamlama yoğunluğunu gösteren 30 günlük GitHub tarzı aktivite tablosu.  
* **Kuşanılan Kozmetikler:** Kilidi açılmış Unvanları ve Avatar Çerçevelerini değiştirme imkanı.  
* **Hesap ve Senkronizasyon:** Firebase hesabı bağlama/giriş yapma, manuel bulut senkronizasyonu tetikleme veya çıkış yapma butonları.

## **Sekme 4: Mağaza ve Grindly Pro**

* **Altın Hanı (Oyun İçi Para Birimi):**  
  * *Can İksiri (+30 HP)* — `40 Altın`  
  * *Seri Kalkanı (1 kaçırılan günü korur)* — `100 Altın`  
  * *Açılabilir Unvanlar ve Çerçeveler* — `150 - 500 Altın`  
* **Grindly Pro Abonelik Kartı (Abonelik Altyapısına Hazır):**  
  * Pro avantajlarını net şekilde öne çıkaran arayüz kartı:  
    1. Sınırsız Günlük Alışkanlık (Ücretsiz sürümde 5 adet)  
    2. Özel Koyu Temalar ve Animasyonlu Avatar Çerçeveleri  
    3. Gelişmiş Haftalık ve Aylık RPG İstatistik Raporları  
    4. Hafta Sonu 2 Kat XP Desteği ve Çoklu Cihaz Bulut Senkronizasyonu  
    5. Google Play Console abonelik ürün kodlarına (`grindly_pro_monthly`, `grindly_pro_yearly`) bağlanmaya hazır sahte/test `BillingRepository` arayüzüne bağlıdır.

# **8\. Antigravity Uygulama Geliştirme Aşamaları (Milestones)**

1. **Aşama 1 (Temel ve Tema):** Gradle bağımlılıklarını (Compose, Room, Hilt, Navigation, Firebase Auth/Firestore, WorkManager) kur; `Midnight Obsidian` renk şemasını ve tipografisini yapılandır.  
2. **Aşama 2 (Veritabanı ve Çekirdek Motor):** Room Entity sınıflarını, DAO'ları, `RpgEngine` (XP/Seviye/HP hesaplama mantığı) ve Repository katmanını oluştur.  
3. **Aşama 3 (Kimlik Doğrulama ve Başlangıç):** Firebase Auth entegrasyonunu (Google \+ E-posta \+ Misafir modu) ve Kahraman Oluşturma akışını kodla.  
4. **Aşama 4 (Ana Ekranlar):** Reaktif `ViewModel` yapılarıyla `QuestsScreen`, `FocusArenaScreen`, `HeroProfileScreen` ve `ShopScreen` ekranlarını inşa et.  
5. **Aşama 5 (Arka Plan İşçileri ve Abonelik Altyapısı):** WorkManager ile `MidnightResetWorker` yapısını ve gelecekteki Google Play Billing entegrasyonu için `SubscriptionManager` arayüzünü ekle.

