# BÖRÜ VPN

Açık kaynaklı, Türkçe arayüzlü Android VPN istemcisi. Kotlin, Jetpack Compose ve WireGuard Android Tunnel Library ile geliştirilir.

## Özellikler

- AMOLED odaklı koyu arayüz ve alt gezinme.
- WireGuard `.conf` profilini Android dosya seçicisinden içe aktarma.
- Android VPN izin akışı.
- WireGuard kullanıcı alanı motoruyla gerçek tünel başlatma/durdurma.
- GitHub Actions ile otomatik debug APK derleme.

## Gereksinimler

- Android 8.0 (API 26) veya üzeri.
- Bağlanmak için çalışan bir WireGuard sunucusundan alınmış geçerli `.conf` profili.

> Bu depo hazır, herkese açık bir VPN sunucu ağı sağlamaz. Uygulama içindeki sunucu listesi şu an içe aktarılan profil tabanlıdır. Uygulama, gerçek sunucu adresi ve anahtarları olmadan internete başka bir ülkeden çıkış yapıyormuş gibi davranmaz.

## Derleme

Android Studio ile projeyi açıp `app` yapılandırmasını çalıştırabilirsin. CI tarafında GitHub Actions, Gradle 8.13 ve JDK 17 ile debug APK üretir.

## Güvenlik

- VPN yapılandırma dosyaları özel anahtar içerir. Dosyanı kimseyle paylaşma ve depoya yükleme.
- İmzalama anahtarları ve parolaları GitHub Secrets dışında tut.
- Hata bildirimlerinde özel anahtar veya tam yapılandırma içeriği paylaşma.


## İmzalı sürüm yayımlama

İmzalama anahtarını kendi bilgisayarında üret ve **asla GitHub deposuna yükleme**. GitHub deposunda **Settings → Secrets and variables → Actions** bölümüne şu repository secrets değerlerini ekle:

- `ANDROID_KEYSTORE_BASE64`: JKS dosyasının Base64 içeriği.
- `ANDROID_KEY_ALIAS`: Anahtar takma adı.
- `ANDROID_KEYSTORE_PASSWORD`: Keystore parolası.
- `ANDROID_KEY_PASSWORD`: Anahtar parolası.

Ardından `v0.1.0` gibi bir Git etiketi gönderildiğinde `.github/workflows/release.yml` imzalı APK oluşturup GitHub Release'e ekler. İmzalama anahtarını güvenli bir yerde yedekle; sonraki uygulama güncellemeleri aynı anahtarla imzalanmalıdır.

## Lisans

Apache-2.0. WireGuard Tunnel Library kendi Apache-2.0 lisansına tabidir.
