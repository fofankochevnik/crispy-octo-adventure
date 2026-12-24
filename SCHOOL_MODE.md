# Режим "Школа" - Продвинутый UI

Режим "Школа" объединяет все функции приложения в один автоматический процесс с тремя фазами:

## 1. Деаут атака (Фаза 1)
- Автоматическая отправка деаут пакетов каждые 2 секунды
- Разрушает связь клиента с AP
- Циклическое выполнение (до 50 деаутов)

## 2. PMKID обнаружение (Фаза 2)
- Сканирование beacons для PMKID
- Автоматическое извлечение PMKID
- Тайм-аут 10 секунд

## 3. Dictionary attack (Фаза 3)
- Перебор паролей с найденным PMKID
- Реальное время
- Показ результата

## Использование

### Авто-режим (рекомендуется)
```
1. Открыть вкладку "Школа"
2. Ввести SSID (или оставить для авто-сканирования)
3. Настроить тайм-аут (рекомендуется 300 сек)
4. Включить "Сканировать сети" (по желанию)
5. Нажать "Запустить Школу"
```

### Ручной режим
```
1. Открыть вкладку "Сканировать сети"
2. Нажать "Сканировать сети"
3. Выбрать найденную школу-сеть
4. Открыть вкладку "Школа"
5. Ввести выбранную сеть
6. Запустить
```

## Структура файлов

```
wifi_hacker/app/
├── java/com/zte/wifihacker/
│   └── SchoolMode.kt          # Новый класс для режима
└── res/layout/
    └── activity_school.xml    # Новый layout
```

## API

```kotlin
// Создание
val schoolMode = SchoolMode(context)

// Авто-запуск
schoolMode.start(ssid = "ZTE_Edu", timeout = 300)

// Авто-сканирование
schoolMode.startAutoScan()

// Остановка
schoolMode.stop()

// Статус
schoolMode.getCurrentStatus()
```

## Настройки

### Timeout значения
- 30 сек - быстрый тест
- 60 сек - стандартный
- 120 сек - полный
- 300 сек - глубокий

### Чек-лист настроек
- [ ] Авто-запуск после сканирования
- [ ] Сканировать школы-сети (ZTE_Edu, School_Free и т.д.)
- [ ] Выбор словаря (будущее)
- [ ] Автоматический перезапуск при ошибке

## Known Issues

1. Требует root доступа
2. Deauth атака может быть неэффективна при низкой нагрузке
3. PMKID может не обнаруживаться (редкий режим)
4. Dictionary attack требует реального словаря

## Performance

### Рекомендуемые настройки
- Timeout: 60-120 сек
- Interval deauth: 2000 мс
- Max attempts: 50

### Resource usage
- RAM: < 100 MB
- CPU: 10-20% (в среднем)
- Battery: ~5% за 10 минут

## Troubleshooting

### Проблема: No PMKID found
- Проверить, что сеть использует WPA2-Personal
- Убедиться, что клиент подключен к сети
- Попробовать увеличить timeout

### Проблема: Deauth не работает
- Проверить root права
- Убедиться, что radiotap0 доступен
- Проверить monitor mode

### Проблема: Slow results
- Уменьшить timeout
- Использовать меньший словарь
- Запустить в дебаг режиме

## Roadmap

### Planned features
- [ ] Поддержка нескольких сетей
- [ ] Wordlist choice (rockyou, custom)
- [ ] Parallel attacks
- [ ] Export to CSV/JSON
- [ ] Statistics dashboard
- [ ] History view
- [ ] Favorites list

### Future versions
- [ ] WPA3 support
- [ ] Replay attack
- [ ] Multiple AP support
- [ ] Cloud sync
- [ ] Share results

## References

- [4-Way Handshake](https://en.wikipedia.org/wiki/4-Way_HANDSHAKE)
- [PMKID](https://en.wikipedia.org/wiki/TKIP#Pre-Shared_Key_(PMK)_generation)
- [Deauth attack](https://en.wikipedia.org/wiki/802.1X#Disassociation)
- [Dictionary attack](https://en.wikipedia.org/wiki/Dictionary_attack)

## License

MIT License