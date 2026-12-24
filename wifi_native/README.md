# WiFi Native Library

Native C library for ZTE WiFi Hacker with MediaTek MT6631 support.

## Features

- Monitor mode management (radiotap0)
- Frame injection via NL80211
- Handshake parsing and capture
- WPA/WPA2 dictionary attack support
- PMKID extraction from beacons

## Building

```bash
# Build native library
make

# Output: libwifi_native.so
```

## Usage

The native library is loaded by the Android app via JNI.
For CLI usage, see `wifi_captor/` directory.

## Files

- `handshake.c/h` - 4-way handshake parsing
- `monitor.c/h` - Monitor mode management
- `inject.c/h` - NL80211 frame injection
- `wpa.c/h` - WPA parsing and dictionary attack
- `pcap.c/h` - PCAP writer
- `pcap_writer.c` - Full PCAP implementation with radiotap

## Platform Support

- Android ARM (armeabi-v7a, arm64-v8a)
- Linux x86_64 (via Termux)

## Dependencies

- Standard C library
- Linux headers (Linux headers)
- No external dependencies

## Notes

- Requires root access on Android
- Only works with MediaTek MT6631 chip
- Monitor mode requires disconnecting from Wi-Fi network
