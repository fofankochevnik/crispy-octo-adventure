# Changelog

All notable changes to ZTE WiFi Hacker will be documented in this file.

## [1.0.0] - 2024-12-24

### Initial Release

#### Features
- ✅ Monitor mode (radiotap0) для MediaTek MT6631
- ✅ 4-Way Handshake захват и парсинг
- ✅ RSN IE парсинг (WPA/WPA2 capabilities)
- ✅ Deauth frame injection via NL80211
- ✅ PMKID discovery от beacons/probe response
- ✅ Dictionary attack support
- ✅ PCAP writer с radiotap header
- ✅ Android приложение (Material Design 3)
- ✅ CLI утилита (wifi_captor)

#### Native Library
- ✅ handshake.c - Handshake parsing
- ✅ monitor.c - Monitor mode management
- ✅ inject.c - NL80211 frame injection
- ✅ wpa.c - WPA/WPA2 attack
- ✅ pcap.c - PCAP file writing

#### Android
- ✅ MainActivity - UI
- ✅ WifiService - Foreground service
- ✅ Captor - Packet handler
- ✅ DeauthAttacker - Deauth controller
- ✅ DictionaryAttacker - Password brute force
- ✅ PmkidScanner - PMKID discovery

#### Documentation
- ✅ README.md - Quick start guide
- ✅ TESTING.md - Test procedures
- ✅ GUIDE.md - Full development guide

### Known Issues
- Monitor mode reset by Android Wi-Fi scanner every 2 seconds
- Limited TX injection capabilities (passive RX only)
- Dictionary attack speed limited by CPU

## [0.1.0] - Planned

### Future Features
- WPA3 support
- Replay attack (aireplay-style)
- 5GHz DFS channel support
- P2P-GO AP mode
- GUI improvements
- Performance optimizations
