# WiFi Hacker - Android App

Android приложение для взлома Wi-Fi с режимом "Школа" (упрощённый режим для быстрого взлома).

## 🚀 Features

- **Режим Школа** - упрощённый интерфейс для быстрого взлома WPA-сетей
- **Мониторинг режим** - support for radiotap0 via native C library
- **PMKID атака** - быстрый захват рукопожатий
- **Dictionary attack** - словарная атака паролей
- **Material 3 UI** - современный дизайн
- **Background service** - фоновая работа

## 📋 Requirements

- Android 9.0 (API 28) и выше
- Root права для monitor mode
- WiFi адаптер с monitor mode support

## 🏗️ Architecture

### Backend Layer
- `NetworkAdapter` - управление радиомодулем (radiotap0)
- `WifiScanner` - сканирование сетей
- `WifiAttacker` - атаки (PMKID, dictionary)
- `WifiService` - фоновый сервис

### UI Layer
- `MainActivity` - основной экран со сканированием
- `SchoolMode` - упрощённый режим

### Utils
- `AdvancedLogger` - логгер с callbacks
- `DictionaryLoader` - загрузка словарей
- `PcapParser` - парсинг PCAP

### Native
- C библиотека для управления радиомодулем
- JNI wrappers

## 📁 Project Structure

```
zte_wifi_hacker/
├── wifi_hacker/
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/zte/wifihacker/
│   │   │   │   ├── MainActivity.kt          # UI
│   │   │   │   ├── SchoolMode.kt             # Режим Школа
│   │   │   │   ├── NetworkAdapter.kt         # Backend: radiotap0
│   │   │   │   ├── NetworkScanner.kt         # Backend: сканер
│   │   │   │   ├── WifiService.kt            # Сервис
│   │   │   │   ├── DictionaryAttacker.kt     # Атака
│   │   │   │   ├── interfaces/               # Контракты
│   │   │   │   ├── models/                   # Data classes
│   │   │   │   ├── utils/                    # Утилиты
│   │   │   │   └── *.kt                      # Другие классы
│   │   │   ├── res/
│   │   │   │   ├── layout/                   # Layouts
│   │   │   │   ├── values/                   # Themes, strings
│   │   │   │   └── drawable/                 # Icons
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   └── build.gradle.kts
└── gradle/
```

## 🔧 Build & Run

### Build from command line

```bash
cd wifi_hacker
./gradlew assembleDebug
```

### Run on device

```bash
./gradlew installDebug
```

### Debug via ADB

```bash
adb devices
adb install app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.zte.wifihacker/.MainActivity
```

## 🎯 Usage

1. **Сканирование сетей** - нажмите "Сканировать сети"
2. **Режим Школа**:
   - Выберите сеть из списка
   - Подключитесь к ней
   - Нажмите "Начать"
   - Приложение автоматически взломает WPA-ключ

## 🛠️ Development

### Native Library

C библиотека в `wifi_native/` для работы с radiotap0:
- `handshake.c` - захват рукопожатий
- `monitor.c` - режим мониторинга
- `inject.c` - инъекция пакетов
- `wpa.c` - WPA ключи
- `pcap.c` - чтение PCAP

### Dependencies

- Material 3 components
- Kotlin Coroutines
- Lifecycle components

## 📝 License

MIT

## 📦 APK Output

При успешной сборке: `wifi_hacker/app/build/outputs/apk/debug/app-debug.apk`

## 🐛 Troubleshooting

### Сборка не проходит

1. Проверьте Gradle version (8.5+)
2. Убедитесь что SDK установлен
3. Проверьте `build.gradle.kts` - зависимости

### Runtime ошибки

1. Убедитесь что granted все permissions
2. Для monitor mode нужен root
3. Проверьте logcat: `adb logcat | grep -i wifihacker`

## 📊 CI/CD

GitHub Actions workflow в `.github/workflows/build.yml` собирает на master ветке.

## 👥 Team

- Author: fofankochevnik
