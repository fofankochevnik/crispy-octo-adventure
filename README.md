# ZTE WiFi Hacker

Wi-Fi хакер для устройств MediaTek (CONSYS_6771 / MT6631)

## 🚀 New Features (v2.0)

- **Режим "Школа"** - автоматическая 3-х фазная атака:
  1. Deauth attack - разрушаем связь клиента
  2. PMKID discovery - получаем PMKID из beacon
  3. Dictionary attack - перебор паролей
- **Tabbed UI** - Material 3 дизайн
- **Advanced logging** - real-time статус и логи

## Возможности

- **Monitor mode** через radiotap0 (полный захват кадров)
- **Deauth attack** - принудительное отключение клиентов
- **4-Way Handshake** захват и парсинг
- **PMKID attack** - вытягивание PMKID из beacon/probe response
- **Dictionary attack** - перебор ключей
- **Passive monitoring** - захват всех сетей

## Требования

- Device with MediaTek MT6631 (wlan0 + radiotap0)
- Root access (tsu)
- iw, tcpdump в /system/bin или Termux

## Быстрый старт

```bash
# 1. Мониторинг
$ ./wifi_captor start

# 2. Поиск хендшейков (дефолт: last-24h)
$ ./wifi_captor list-hashes

# 3. Атака по ключу
$ ./wifi_captor crack WPA2 "test-key" --target "TestNetwork"

# 4. PMKID атака
$ ./wifi_captor pmkid
```

## Атака на хендшейк

```bash
# 1. Включить деаут атаку (бесконечный цикл)
$ ./wifi_captor deauth --continuous --bssid AA:BB:CC:DD:EE:FF

# 2. Открыть мониторинг в другом термине
$ ./wifi_captor start

# 3. Записать хендшейки в pcap
$ ./wifi_captor save --output handshake.pcap

# 4. Взломать ключ (в другом термине)
$ ./wifi_captor crack WPA2 "password" --ssid "TestNetwork"
```

## Файлы

- `wifi_captor/main.c` - CLI утилита
- `wifi_hacker/app/src/main/` - Android приложение

## Примечания

- Работает только с устройствами MediaTek MT6631
- Требует root доступа
- Для 5GHz нужен Country код (RU/US/etc)
