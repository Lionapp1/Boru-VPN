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

## Lisans

Apache-2.0. WireGuard Tunnel Library kendi Apache-2.0 lisansına tabidir.
