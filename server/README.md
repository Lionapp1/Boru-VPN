# BÖRÜ VPN — WireGuard sunucu kurulumu

Bu klasör, kendi kontrolünüzdeki bir Ubuntu/Debian VPS üzerinde tek bir gerçek WireGuard çıkış sunucusu kurmak için başlangıç şablonudur. Bu dosyalar VPS kiralamaz veya otomatik olarak internete sunucu açmaz.

## Gereksinimler
- Genel IPv4 adresli, root/sudo erişimli Ubuntu veya Debian VPS
- UDP 51820 portunu açabilen sağlayıcı güvenlik duvarı
- Docker Engine ve Docker Compose eklentisi

## Kurulum
1. Bu klasörü VPS'ye kopyalayın.
2. `.env.example` dosyasını `.env` olarak kopyalayın ve `SERVERURL` değerini VPS'nin genel IP adresi veya DNS adıyla değiştirin.
3. Sağlayıcı panelinde UDP 51820'yi açın. UFW kullanıyorsanız `sudo ufw allow 51820/udp` çalıştırın.
4. Docker Engine ve Docker Compose eklentisini kurun.
5. Bu klasörde `docker compose up -d` çalıştırın ve `docker compose logs -f wireguard` ile günlükleri kontrol edin.
6. İstemci profili ilk başlatmadan sonra `config/peer_boru-android/peer_boru-android.conf` altında oluşturulur. Bu dosya özel anahtar içerir; güvenli biçimde telefona aktarın ve GitHub'a/sohbete yüklemeyin.
7. BÖRÜ VPN içinden profili içe aktarın ve Android VPN iznini onaylayın.

## Çok bölgeli gerçek sunucu ağı
Bu şablon yalnızca tek VPS ve tek lokasyon içindir. Türkiye, Avrupa ve diğer bölgelerde ayrı çıkış noktaları için her bölgede ayrı VPS, ayrı WireGuard anahtarları, ayrı güvenlik duvarı ve ayrı istemci profilleri gerekir. Uygulamaya yalnızca gerçekten kurulmuş ve test edilmiş sunucular eklenmelidir.

## Güvenlik
- `.env`, `config/` ve üretilen `.conf` dosyalarını asla Git'e eklemeyin.
- VPS işletim sistemini, Docker imajını ve WireGuard'ı düzenli güncelleyin.
- Sunucu erişimlerini ve trafik maliyetlerini izleyin.
- Dış ağdan UDP erişimini ve gerçek tünel üzerinden DNS/IP çıkışını test edin.
- Bu başlangıç şablonu merkezi hesap sistemi, otomatik bölge seçimi, kullanıcı kotası veya yüksek erişilebilirlik sağlamaz.