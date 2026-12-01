# Security Policy

## Reporting a vulnerability

Please do not publish VPN configuration files, private keys, or credentials in an issue.
Report security concerns privately through GitHub's **Report a vulnerability** feature.

## Handling VPN profiles

WireGuard configuration files contain private key material. Keep them out of source control,
screenshots, crash reports, and public issue comments. BÖRÜ VPN does not provide a managed
VPN server network in this repository; users must supply a profile from a server they trust.

## Release signing

The Android signing keystore and all passwords must be stored only as GitHub Actions secrets.
Never commit keystores or signing credentials to this repository.
