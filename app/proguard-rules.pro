# Keep WireGuard backend entry points used by Android's VPN service.
-keep class com.wireguard.android.backend.GoBackend$VpnService { *; }
-keep class com.wireguard.** { *; }
