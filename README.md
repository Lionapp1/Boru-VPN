# BÖRÜ VPN

Açık kaynaklı, Türkçe arayüzlü Android VPN istemcisi. Kotlin, Jetpack Compose ve WireGuard Android Tunnel Library ile geliştirilir.

## Özellikler

- AMOLED odaklı koyu arayüz ve alt gezinme.
- WireGuard `.conf` profilini Android dosya seçicisinden içe aktarma.
- İçe aktarılan profilin Android Keystore korumalı AES-GCM şifreli yerel depoda saklanması.
- Uygulama açıldığında kayıtlı profilin ve mevcut tünel durumunun geri yüklenmesi.
- `server/` altında kendi VPS'nde gerçek WireGuard sunucusu kurmak için Docker Compose başlangıç şablonu.
- Android VPN izin akışı.
- WireGuard kullanıcı alanı motoruyla gerçek tünel başlatma/durdurma.
- GitHub Actions ile otomatik debug APK derleme.

## Gereksinimler

- Android 8.0 (API 26) veya üzeri.
- Bağlanmak için çalışan bir WireGuard sunucusundan alınmış geçerli `.conf` profili.

> Bu depo henüz herkese açık, işletilen bir VPN sunucu ağı sağlamaz. `server/` klasörü tek VPS üzerinde kendi WireGuard sunucunu kurman için başlangıç şablonudur. Birden fazla ülke için ayrı VPS'ler ve ayrı profiller gerekir. Gerçek sunucu adresi ve anahtarları olmadan uygulama bağlantı varmış gibi davranmaz.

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

## Kendi VPN sunucunu kurma

`server/README.md` dosyasındaki adımları izleyerek kendi VPS'nde WireGuard sunucusu kurabilirsin. Sunucudan üretilen `.conf` dosyasını gizli tut ve uygulamaya doğrudan telefondan aktar. Üretilen `server/config/` klasörü ve `.env` Git tarafından yok sayılır.
