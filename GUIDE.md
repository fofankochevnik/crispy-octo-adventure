# ZTE WiFi Hacker - Development Guide

## Архитектура приложения

```
zte_wifi_hacker/
├── wifi_native/              # Native C библиотека
│   ├── handshake.c/h         # Парсинг 4-х Way Handshake
│   ├── monitor.c/h           # Управление monitor mode
│   ├── inject.c/h            # NL80211 frame injection
│   ├── wpa.c/h               # WPA/WPA2 парсинг
│   ├── pcap.c/h              # PCAP writer
│   └── Makefile
│
├── wifi_captor/              # CLI утилита
│   ├── main.c                # Основной CLI
│   └── Makefile
│
├── wifi_hacker/              # Android приложение
│   ├── app/build.gradle.kts
│   ├── app/src/main/
│   │   ├── AndroidManifest.xml
│   │   ├── java/com/zte/wifihacker/
│   │   │   ├── MainActivity.kt          # UI
│   │   │   ├── WifiService.kt           # Foreground service
│   │   │   ├── Captor.kt                # Обработчик пакетов
│   │   │   ├── DeauthAttacker.kt        # Deauth атаки
│   │   │   ├── DictionaryAttacker.kt    # Dictionary attack
│   │   │   ├── PmkidScanner.kt          # PMKID обнаружение
│   │   │   └── HandshakeParser.kt       # Парсинг handshake
│   │   └── res/                         # Ресурсы
│   └── build.gradle
│
└── README.md, TESTING.md, GUIDE.md
```

## Стек технологий

### Native часть (C)
- Стандартный C99
- Netlink sockets (NL80211)
- Packet sockets (AF_PACKET)
- MediaTek priv cmd (SIOCDEVPRIVATE)

### Android часть (Kotlin)
- Android 24+ (API 26+)
- Material Design 3
- Native libraries (JNI)
- Foreground services

## Ключевые компоненты

### 1. Monitor Mode (monitor.c)

**Команда MediaTek:**
```c
MONITOR 1 <channel> <width_mhz> 0
// Пример: MONITOR 1 6 20 0
```

**Формат:**
- char buf[512] - строка команды
- int used_len - длина использованной части
- int total_len - общая длина (1-512)

### 2. Handshake Parser (handshake.c)

**Парсит:**
- RSN IE (WPA/WPA2 capabilities)
- PMKID information
- 4-way handshake packets
- EAPOL frames (0x888E)

**Структура handshake:**
```c
typedef struct {
    wifi_handshake_state_t state;
    uint8_t anonce[32];
    uint8_t snonce[32];
    uint8_t ssid[33];
    wifi_rsn_info_t rsn_info;
    uint8_t *pmk;
    int key_verified;
} wifi_handshake_t;
```

### 3. Frame Injection (inject.c)

**Metethod:** NL80211_CMD_FRAME via Netlink

**Поддерживаемые frame types:**
- Probe Request (0x40)
- Deauth (0xC0)
- Auth (0x00)
- Association Request (0x00)

**Пример:**
```c
int wifi_send_probe_request(const char* iface, const char* ssid,
                            int channel, uint8_t* bssid);
```

### 4. Dictionary Attack (wpa.c)

**Метод:** EAPOL packet injection

**Алгоритм:**
1. Отправляем EAPOL пакет с пробным ключом
2. Роутер отвечает (или нет)
3. Сравниваем с правильным ключом

**Оптимизация:**
- Параллельный запуск с несколькими потоками
- Использование wordlist (rockyou.txt)
- PMKID-based атака

## Настройка устройства

### Требования
- MediaTek CONSYS_6771 (MT6631)
- Root доступ (tsu)
- iw, tcpdump в Termux или /system/bin

### Установка на устройство

```bash
# Native library
adb push libwifi_native.so /data/local/
adb shell chmod 755 /data/local/libwifi_native.so

# CLI tool
adb push wifi_captor /data/local/
adb shell chmod 755 /data/local/wifi_captor
```

### Терминал команды

```bash
# Root
tsu

# Запустить утилиту
cd /data/local/
wifi_captor start
wifi_captor deauth AA:BB:CC:DD:EE:FF
wifi_captor pmkid
wifi_captor crack WPA2 "TestNetwork"
```

## Android приложение

### Запуск

```bash
cd wifi_hacker
./gradlew assembleDebug
adb install app-debug.apk
```

### Управления права

1. Grant ROOT permission (Termux: root-repo)
2. Grant FOREGROUND_SERVICE permission
3. Grant ACCESS_WIFI_STATE permission
4. Grant CHANGE_WIFI_STATE permission

### Основные функции

- **Start/Stop Capture** - Включить/выключить мониторинг
- **Deauth Attack** - Циклическая деаут атака
- **Dictionary Attack** - Перебор ключей
- **PMKID Discovery** - Поиск PMKID в beacons

## API Reference

### Native API (libwifi_native.so)

```c
// Monitor mode
int wifi_enable_monitor(const char* iface, int channel, int width_mhz);
int wifi_disable_monitor(const char* iface, int channel, int width_mhz);
int wifi_open_radiotap(const char* iface, struct pcap_file_header* pcap);

// Frame injection
int wifi_send_probe_request(const char* iface, const char* ssid,
                            int channel, uint8_t* bssid);
int wifi_send_deauth(const char* iface, uint8_t* target_bssid,
                     uint8_t* src_bssid);

// Handshake
wifi_handshake_t* wifi_handshake_create(void);
void wifi_handshake_free(wifi_handshake_t* hs);
wifi_rsn_info_t* wifi_parse_rsn_ie(const uint8_t* frame, size_t len);

// Dictionary attack
void wifi_dictionary_attack(const char* ssid, const char* password,
                           const char* pmk_id_hex, int timeout);
```

### Kotlin API

```kotlin
// WiFiService
wifiService.startCapture()
wifiService.stopCapture()
wifiService.sendDeauth()
wifiService.findPmkids()

// DeauthAttacker
deauthAttacker.start(bssid = "AA:BB:CC:DD:EE:FF")
deauthAttacker.stop()

// DictionaryAttacker
dictionaryAttacker.loadDictionary("wordlist.txt")
dictionaryAttacker.startAttack(ssid = "Test", pmkid = "pmkid_hex")

// PmkidScanner
pmkidScanner.scanBeacons()
pmkidScanner.getPmkid(ssid = "TestNetwork")
```

## Performance Tips

### Оптимизация захвата
- Использовать фиксированный канал (-c)
- Отключить Wi-Fi сканер в Android
- Использовать radiotap0 вместо wlan0

### Оптимизация атак
- Параллельный запуск потоков
- Использовать частые словаря
- Ограничивать timeout для быстрого теста

### Memory
- Release native buffers после использования
- Использовать mmap для pcap файлов
- Очистить cache после долгих сессий

## Troubleshooting

### Проблема: radiotap0 не появляется

**Решение:**
```bash
# 1. Проверить monitor mode
adb shell monitor | grep "Registered prMonDev"

# 2. Отключиться от сети
adb shell wifi list
adb shell wifi disconnect

# 3. Включить monitor
adb shell monitor
```

### Проблема: Медленный injection

**Решение:**
- Уменьшить количество parallel threads
- Использовать single-channel mode
- Отключить DFS channels

### Проблема: PMKID не обнаруживается

**Решение:**
- Проверить country code (iw reg set RU)
- Убедиться в правильном сканировании
- Использовать больше probe requests

## Next Steps

1. Добавить поддержку WPA3
2. Добавить реплей атаку (aireplay-style)
3. Добавить поддержку 5GHz DFS channels
4. Добавить графический интерфейс
5. Добавить поддержку P2P-GO для AP режима

## References

- [MediaTek wlan_drv_gen3.ko source](https://github.com/mdr092/mtk_wifi)
- [NL80211 documentation](https://www.kernel.org/doc/Documentation/netlink/specs/nl80211.txt)
- [PCAP format](https://www.tcpdump.org/linktype.html#LINKTYPE_IEEE802_11_RADIOTAP)
- [WPA2 handshake protocol](https://www.wifi.org/documentation/wifi-certification/wifi-certification-process/overview/wpa2-personal)
