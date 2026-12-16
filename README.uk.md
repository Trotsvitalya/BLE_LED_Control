<div align="center">

<img src="docs/assets/banner.svg" width="100%" alt="BLE LED Control — Your lights. Your control.">

# BLE LED Control

**Твоє світло. Твій контроль.**
*Локально. Приватно. Відкритий код.*

[![Android](https://img.shields.io/badge/Android-7.0%2B-3DDC84?logo=android&logoColor=white)](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)](app/)
[![Build](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml/badge.svg)](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/Trotsvitalya/BLE_LED_Control?color=B7F300&label=Release)](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest)
[![BLE](https://img.shields.io/badge/BLE-Supported-0082FC?logo=bluetooth&logoColor=white)](docs/protocols/README.md)
[![Cloud](https://img.shields.io/badge/Cloud-Not%20Required-22C55E)](SECURITY.md)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

[English](README.md) · **Українська**

[**Завантажити APK**](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest) · [**Підтримувані пристрої**](docs/SUPPORTED_DEVICES.md) · [**Специфікації BLE**](docs/protocols/README.md) · [**Повідомити про помилку**](https://github.com/Trotsvitalya/BLE_LED_Control/issues) · [**Запропонувати пристрій**](https://github.com/Trotsvitalya/BLE_LED_Control/issues)

</div>

---

## Огляд

**BLE LED Control** — це універсальний відкритий Android-застосунок для прямого керування LED-стрічками, гірляндами та лампами через **Bluetooth Low Energy (BLE)** безпосередньо зі смартфона.

Жодних фірмових застосунків. Жодних хмарних сервісів. Жодних акаунтів чи телеметрії.
Тільки ви і ваше освітлення.

---

## Скриншоти інтерфейсу

<div align="center">

| Пошук пристроїв | Вибір кольору (HSV / RGB) | Сцени та RGBIC-ефекти |
|:---:|:---:|:---:|
| <img src="docs/screenshots/discovery.svg" width="250" alt="Пошук BLE-пристроїв"> | <img src="docs/screenshots/color-control.svg" width="250" alt="Керування кольором HSV та RGB"> | <img src="docs/screenshots/effects.svg" width="250" alt="Світлові ефекти та RGBIC"> |

</div>

---

## Основні можливості

- **100% локальне керування через BLE** — прямий обмін GATT-пакетами без доступу до Інтернету (дозвіл `INTERNET` повністю відсутній у маніфесті).
- **8 екосистем освітлення в одному додатку** — підтримка **392 моделей Govee** (включно із зашифрованими сесіями `0xE7` `AES-ECB + RC4`), **LotusLamp X / ELK-BLEDOM**, **MELK Symphony**, **MohuanLED**, **Triones / HappyLighting**, **SP1xx**, **BanlanX (`SP6xxE`)** та **MiPow Playbulb**.
- **Точний вибір кольору HSV та RGB** — живий спектр відтінку (Hue), динамічні градієнтні повзунки насиченості й яскравості та 8 швидких пресетів кольору.
- **Яскравість і колірна температура** — плавне димування з урахуванням апаратних діапазонів та регулювання білого світла `2000K–9000K`.
- **Динамічні ефекти, швидкість та RGBIC-сегменти** — посегментні RGBIC-веселки й двоколірні зони, адресні Symphony-ефекти, регулювання швидкості, реакція на мікрофон та режими TV-камери Ambilight.
- **Надійний BLE-рушій** — автоматична зупинка сканування перед підключенням, пауза `1.15 с` між сесіями, послідовна черга пакетів і 3 спроби автоповтору.
- **8 мов інтерфейсу + вибір мови в додатку** — автоматичне визначення системної мови або миттєве перемикання у верхній панелі (**English**, **Українська**, **Deutsch**, **Español**, **Français**, **Polski**, **Português**, **中文**).
- **Темний дизайн Obsidian & Neon Lime** — контрастна палітра `#0B0D10` / `#181C22` / `#B7F300`, зручна для керування світлом у темряві.

---

## Завантаження

### Android (`7.0+`, API 24–34)

1. Перейдіть на сторінку [**GitHub Releases**](https://github.com/Trotsvitalya/BLE_LED_Control/releases/latest) та завантажте **`BLE-LED-Control-v1.5.0.apk`**.
2. Відкрийте `.apk` на смартфоні та встановіть застосунок.
3. Найсвіжіші тестові збірки з кожного коміту також доступні у [**GitHub Actions**](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml).

> **Експериментальна версія для iOS 15+:** Автоматично збирається також непідписаний `.ipa` (SwiftUI + CoreBluetooth) для встановлення через AltStore, SideStore, Sideloadly або TrollStore. Детальніше — у [**docs/IOS.md**](docs/IOS.md).

---

## Підтримувані пристрої

| Екосистема / Бренд | Приклади моделей та BLE-префіксів | Статус |
|---|---|---|
| **Govee / ihoment / Minger** (RGB та Камера) | `H6104`, `H6127`, `H6159`, `H6199`, `Minger_*` | **Tested** (Перевірено) |
| **Govee Encrypted & RGBIC** (`AES-ECB + RC4`) | `H70D2`, `H6076`, `H617A`, `H60A6` | **Tested** (Перевірено) |
| **LotusLamp X / ELK-BLEDOM** | `ELK-BLEDOM`, `ELBU-*`, `JACKYLED`, `KS03`, `BLEDOM`, `duoCo` | **Tested** (Перевірено) |
| **MELK Symphony & TVLED** | `MELK-OA*`, `ELK-BLEDDM`, `SXY-*`, `MELK-TVLED` | **Tested** (Перевірено) |
| **MohuanLED** | `BJ_LED`, `BJ_LED_M` | **Tested** (Перевірено) |
| **Розширений каталог Govee (392 SKU)** | `H6006`, `H6188`, `H61A8`, `H6061` (Hexa), `H70BC` (`0xA3`), `B708x`, `R617x` | **Experimental** |
| **Triones / HappyLighting / Magic Home BLE** | `Triones*`, `LEDBlue*`, `QHM-*`, `Dream~*`, `Zengge`, `SurpLife` | **Experimental** |
| **Піксельні контролери SP1xx** | `SP110E`, `SP105E`, `SP107E`, `SP108E` | **Experimental** |
| **Контролери BanlanX** | `SP611E`, `SP601E`, `SP602E`, `SP608E`, `SP621E`, `SP630E`, `SP511E` | **Experimental** |
| **MiPow Playbulb** | `PLAYBULB*`, `MIPOW*` | **Experimental** |

Доступні функції залежать від моделі контролера та прошивки. Повна таблиця сумісності — у [**docs/SUPPORTED_DEVICES.md**](docs/SUPPORTED_DEVICES.md).

---

## Початок роботи

1. Увімкніть живлення LED-стрічки або гірлянди (закрийте фірмовий додаток, якщо він утримує активне BLE-з'єднання).
2. Увімкніть **Bluetooth** на смартфоні та натисніть **Сканувати BLE**.
3. Керуйте всіма знайденими пристроями одночасно через блок **Швидке керування всіма** або налаштовуйте кожну стрічку окремо (**Увімк / Вимк**, **Сцени**, **Колір**, **Яскравість**, **Температура**, **Швидкість ефекту**).
4. Натисніть кнопку **🌐** у верхньому правому куті, щоб у будь-який момент змінити мову інтерфейсу.

> **Важливо щодо безпеки та етики:** Більшість BLE-контролерів не мають PIN-коду спарювання. **Підключайтеся виключно до власних LED-стрічок та освітлювальних пристроїв**, якими ви володієте або маєте явний дозвіл керувати.

---

## Збірка з вихідного коду

Вимоги:
- **JDK 17+**
- **Android SDK API 34**

```bash
git clone https://github.com/Trotsvitalya/BLE_LED_Control.git
cd BLE_LED_Control

# Запуск unit-тестів BLE-протоколів та збірка Debug APK
./gradlew testDebugUnitTest assembleDebug --no-daemon
```

Готовий файл APK створюється за шляхом `app/build/outputs/apk/debug/app-debug.apk`.

---

## Плани розвитку (Roadmap)

- [x] Мультипротокольний BLE-рушій для 8 екосистем та 392 моделей Govee
- [x] Зашифроване рукостискання Govee `0xE7` (`AES-ECB + RC4`)
- [x] 8 мов інтерфейсу з перемикачем безпосередньо в додатку
- [x] Автоматичні unit-тести протоколів та публікація GitHub Releases
- [ ] Обрані пристрої, власні назви кімнат та закріплення своїх стрічок
- [ ] Візуальний посегментний редактор RGBIC-зон
- [ ] Плитка швидких налаштувань Android та віджети головного екрана

Детальний план — у [**ROADMAP.md**](ROADMAP.md).

---

## Технічна документація

| Документ | Опис |
|---|---|
| [**Підтримувані пристрої**](docs/SUPPORTED_DEVICES.md) | Статуси сумісності `Tested`, `Experimental` та `Planned` |
| [**Специфікації BLE-протоколів**](docs/protocols/README.md) | GATT UUID, формати пакетів, контрольні суми та шифрування `AES-ECB + RC4` |
| [**Архітектура проєкту**](docs/ARCHITECTURE.md) | Черга BLE-команд, механізм повторів та система локалізації |
| [**Документація iOS 15+**](docs/IOS.md) | Збірка та встановлення непідписаного `.ipa` на iPhone |
| [**Історія змін**](CHANGELOG.md) | Хронологія релізів та оновлень протоколів |
| [**Політика безпеки**](SECURITY.md) | Гарантії офлайн-приватності та відповідальне використання BLE |

---

## Приватність

Уся взаємодія з освітленням відбувається **виключно локально через Bluetooth Low Energy**. Застосунок не запитує мережевих дозволів, не передає жодних даних і продовжує працювати незалежно від серверів виробників.

---

## Участь у розробці

Будемо раді вашим Pull Request-ам, звітам про тестування нових моделей стрічок та реалізації додаткових BLE-протоколів! Перед внеском ознайомтеся з [**CONTRIBUTING.md**](CONTRIBUTING.md) та [**CODE_OF_CONDUCT.md**](CODE_OF_CONDUCT.md).

---

## Ліцензія

Проєкт поширюється на умовах ліцензії [**MIT License**](LICENSE).

---

<div align="center">

Створено з ❤️ для спільноти відкритого коду.
**Локально. Приватно. Відкритий код.**

</div>
