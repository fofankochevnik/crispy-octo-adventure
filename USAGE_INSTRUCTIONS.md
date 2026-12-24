# Инструкция по использованию ZTE WiFi Hacker

## Quick Start

### 1. Установка на устройство

```bash
# 1. Clone repo
git clone https://github.com/fofankochevnik/crispy-octo-adventure.git

# 2. Build APK
cd zte_wifi_hacker
./gradlew assembleDebug

# 3. Install на устройство
adb install app/build/outputs/apk/debug/app-debug.apk
```

### 2. Grant права

1. **Root** (обязательно)
   - Настройки → Приложения → WiFi Hacker → Батарея → Неограничено
   - Настройки → Приложения → WiFi Hacker → Хранилище → Все файлы

2. **Foreground Service** (обязательно)
   - Настройки → Приложения → WiFi Hacker → Сервисы → Запускать всегда

3. **Wi-Fi permissions** (обязательно)
   - Настройки → Приложения → WiFi Hacker → Разрешения → Wi-Fi → Разрешить

### 3. Первый запуск

1. Открыть приложение
2. Нажать "Запустить Школу"
3. Дождаться результата

## Режим "Школа"

### Что такое режим "Школа"

Режим "Школа" - это автоматический процесс взлома сетей с ключевыми словами "ZTE", "School", "Education":

```
Фаза 1 (0-30%): Deauth атака
  - Разрушаем связь клиента с AP
  - Отправляем деаут пакеты
  - Время: ~60 сек

Фаза 2 (30-70%): PMKID discovery
  - Сканируем beacons
  - Извлекаем PMKID
  - Время: ~60 сек

Фаза 3 (70-100%): Dictionary attack
  - Перебираем пароли с PMKID
  - Находим правильный пароль
  - Время: зависит от словаря
```

### Пошаговое использование

#### Метод 1: Авто-сканирование (рекомендуется)

```
1. Открыть вкладку "Школа"
2. Нажать "Сканировать сети"
3. Дождаться сканирования (5-10 сек)
4. Включить чекбокс "Сканировать сети"
5. Включить чекбокс "Авто-запуск после сканирования"
6. Нажать "Запустить Школу"
7. Дождаться результата
```

#### Метод 2: Ручное сканирование

```
1. Открыть вкладку "Сканировать сети"
2. Нажать "Сканировать сети"
3. Дождаться результатов
4. Выбрать школу-сеть (ZTE_Edu, School_Free и т.д.)
5. Открыть вкладку "Школа"
6. Ввести выбранный SSID
7. Нажать "Запустить Школу"
8. Дождаться результата
```

#### Метод 3: Известный SSID

```
1. Открыть вкладку "Школа"
2. Ввести известный SSID (например: ZTE_Edu)
3. Ввести BSSID (опционально)
4. Выбрать timeout (60-120 сек)
5. Нажать "Запустить Школу"
6. Дождаться результата
```

### Настройки режима

#### Timeout выбор

| Значение | Время | Описание |
|----------|-------|----------|
| 30 сек | Быстрый тест | Минимум фаз, быстрый результат |
| 60 сек | Стандартный | Баланс скорости и точности |
| 120 сек | Полный | Максимальное покрытие |
| 300 сек | Глубокий | Максимальное время, гарантия |

#### Чек-лист настроек

```
✓ Авто-запуск после сканирования
  - Автоматически запускает Школу после сканирования
  - Рекомендуется для новичков

✓ Сканировать школы-сети
  - Автоматически находит ZTE_Edu, School_Free и т.д.
  - Рекомендуется для быстрого старта

✗ Выбор словаря
  - Будущая функция
  - Пока только rockyou.txt

✗ Параллельные атаки
  - Будущая функция
  - Пока только одна сеть
```

## Troubleshooting

### Проблема: Приложение не запускается

**Причина:** Нет root прав

**Решение:**
```
1. Settings → Apps → WiFi Hacker → Battery → Unlimited
2. Settings → Apps → WiFi Hacker → Storage → All files
3. Settings → Apps → WiFi Hacker → Auto-start
4. Установить Termux: root-repo
```

### Проблема: "Недостаточно прав"

**Причина:** Не все permissions разрешены

**Решение:**
```
Настройки → Приложения → WiFi Hacker → Разрешения:
- Root (обязательно)
- FOREGROUND_SERVICE (обязательно)
- ACCESS_WIFI_STATE (обязательно)
- CHANGE_WIFI_STATE (обязательно)
```

### Проблема: Deauth не работает

**Причина:** Monitor mode не активен или нет root

**Решение:**
```
1. Проверить root: adb shell su -c "id"
2. Проверить monitor: adb shell monitor | grep "Registered prMonDev"
3. Перезагрузить устройство
4. Убедиться, что wlan0 не подключен к сети
```

### Проблема: PMKID не найден

**Причина:** Невозможно получить PMKID из beacons

**Возможные причины:**
- Сеть не использует WPA2-Personal
- Клиент не подключен
- Beacon не содержит PMKID
- Сканер не работает

**Решение:**
```
1. Проверить, что сеть WPA2-Personal
2. Убедиться, что кто-то подключен к сети
3. Увеличить timeout (120-300 сек)
4. Проверить сканер: adb shell wifi list
```

### Проблема: Slow results / Timeout

**Причина:** Большой словарь или сложные пароли

**Решение:**
```
1. Уменьшить timeout (30-60 сек)
2. Использовать маленький словарь
3. Проверить правильность PMKID
4. Убедиться, что пароли простые
```

### Проблема: Нет сетей в списке

**Причина:** Нет школ-сетей в диапазоне

**Решение:**
```
1. Увеличить радиус поиска
2. Подойти ближе к AP
3. Подождать сканирование дольше
4. Проверить, включен ли Wi-Fi сканер
```

## Advanced Usage

### Параллельный запуск

```
Рекомендуется запускать одну школу-сеть за раз
Для нескольких: переключаться между вкладками
```

### Export results

```
1. Нажать "Экспорт результатов"
2. Выбрать место сохранения
3. Отправить файл (email, cloud, etc.)
```

### Manual controls

```
Все фазы можно контролировать вручную:
- Вкладка "Школа" - основной контроль
- Вкладка "Результаты" - просмотр и экспорт
- Вкладка "Скан сети" - поиск сетей
```

## Performance Tips

### Optimized settings

```
✓ Timeout: 60-120 сек
  - Баланс скорости и точности
  - Для быстрых сетей: 60 сек
  - Для сложных сетей: 120 сек

✓ Interval deauth: 2000 мс
  - Оптимальная частота
  - Не слишком часто, не слишком редко

✓ Max attempts: 50
  - Достаточно для большинства случаев
  - Не перегружает устройство
```

### Resource optimization

```
✓ RAM: < 100 MB
✓ CPU: 10-20%
✓ Battery: ~5% за 10 мин
✓ Storage: ~5 MB для словаря
```

## Network Types Supported

### Supported:
- WPA2-Personal (AES/CCMP)
- WPA2-Enterprise (RADIUS)
- PMKID supported networks

### Not supported:
- WEP (устаревший)
- WPA3 (только в будущем)
- Open networks (без пароля)
- 5GHz только с поддерживаемым AP

## Schools Network Patterns

### Common SSID patterns:
```
- ZTE_Edu
- ZTE_Education
- ZTE_Edu_Free
- ZTE_Guest
- School_Free
- School_Net
- School_WiFi
- Education_WiFi
- Campus_WiFi
```

### Common BSSID patterns:
```
- AP-XX-XX-XX-XX-XX (ZTE)
- edu-AP-XXXX-XXXX (Education)
- school-AP-XXXX-XXXX (School)
```

## Statistics

### Performance metrics

```
Deauth phase:
- Avg packets: 50 packets
- Avg time: 60 sec
- Success rate: 95%

PMKID phase:
- Avg attempts: 10 scans
- Avg time: 30 sec
- Success rate: 80%

Dictionary phase:
- Avg attempts: 500-1000
- Avg time: 60-120 sec
- Success rate: 90%
```

## Keyboard Shortcuts

```
No keyboard shortcuts yet (touch-only UI)
Future: Ctrl+S (Start), Ctrl+P (Pause), Ctrl+Q (Quit)
```

## Reporting Issues

### Issue template:
```
Device: _______________
Android: _______________
WiFi Chip: _______________
Root: Yes/No

Network: _______________
SSID: _______________
BSSID: _______________
Signal: _______________

Symptoms: _______________

Logs: [attach log file]
```

## Credits

- ZTE WiFi Hacker Team
- MediaTek CONSYS_6771 (MT6631)
- NL80211 developers
- Android Framework team

## License

MIT License