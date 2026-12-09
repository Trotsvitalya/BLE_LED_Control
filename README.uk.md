# BLE LED Control

[🇬🇧 English version](README.md)

[![Build Android APK](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml/badge.svg)](https://github.com/Trotsvitalya/BLE_LED_Control/actions/workflows/build.yml)
![Платформа](https://img.shields.io/badge/Android-7.0%2B-B7F300?style=flat-square&logo=android&logoColor=black)
![Протокол](https://img.shields.io/badge/BLE-100%25%20%D0%9B%D0%BE%D0%BA%D0%B0%D0%BB%D1%8C%D0%BD%D0%BE-0B0D10?style=flat-square)
![Мови](https://img.shields.io/badge/%D0%9C%D0%BE%D0%B2%D0%B8-8%20%D0%90%D0%B2%D1%82%D0%BE-blue?style=flat-square)
![Ліцензія](https://img.shields.io/badge/%D0%9B%D1%96%D1%86%D0%B5%D0%BD%D0%B7%D1%96%D1%8F-MIT-green?style=flat-square)

**BLE LED Control** — швидкий універсальний Android-контролер з відкритим кодом для керування LED-стрічками, гірляндами, піксельними контролерами та розумними лампами по **Bluetooth Low Energy (BLE)**. Додаток працює **100% локально напряму через BLE GATT** — без фірмових програм, без хмарного акаунту, без інтернету та без реклами.

> [!IMPORTANT]
> **Підключайтесь і керуйте тільки своїми LED-стрічками та пристроями.** Не підключайтесь до чужих пристроїв і не надсилайте їм команди.

---

## Підтримувані екосистеми та протоколи

| Сімейство / Додаток | Префікси імен пристроїв | GATT Service / Write UUID | Формат пакетів | Функції |
| :--- | :--- | :--- | :--- | :--- |
| **Govee / ihoment / Minger** | `Govee_*`, `ihoment_*`, `Minger_*`, `GBK_*` (`336+` моделей) | `00010203-...1910` / `2b11` (+ `2b10` notify) та `ffe0` / `ffe1` | 20-байтний XOR (`0x33 ...`) | Живлення, RGB/HSV, Яскравість (`1..100` / `1..255`), Білий (`2000K–9000K`), RGBIC сегменти, Веселка, **Режим камери / Відео (`H6104`, `H6199` — `0x33 0x05 0x00`)**, Музичний режим, Сцени |
| **MELK Symphony (Адресні)** | `MELK*`, `ELBU*`, `SHY-LAMPL`, `BYC-*`, `SXY-*`, `GLX-*`, `HELK*` | `0000fff0` / `0000fff3` (+ `fff4` notify) | 9-байтні фрейми (`0x7E ... 0xEF`) | Живлення, RGB/HSV, Яскравість, Білий, **Швидкість**, 21 Symphony-режим (`0x06`, вкл. **Magic Forward / Magic Back**), 12 сцен (`0x31`), **Керування TV-камерою (Ambilight)** |
| **LotusLamp X / ELK-BLEDOM / JACKYLED** | `ELK-*`, `KS03*`, `BLEDOM*`, `HILIGHT*`, `DUOCO*`, `LOTUS*`, `JACKYLED*`, `LED LIGHT STRIP` | `0000fff0` / `0000fff3` (+ `fff4` notify) та `ffe0` / `ffe1` | 9-байтні фрейми (`0x7E ... 0xEF`) | Живлення, RGB/HSV, Яскравість, Білий, **Швидкість**, 33 точних режими `ELKRGBMode` (`0x87`–`0xE4`) |
| **MohuanLED** | `BJ_LED`, `BJ_LED_M`, `BJ_LED_HC`, `BJ_LED_MHC`, `Mohuan*` | `0000eea0` / `0000ee01` | `0x69 0x96 ...` | Живлення, RGB/HSV, Масштабування яскравості, Білий, **Швидкість**, 9 динамічних сцен |
| **Triones / Magic Home / Zengge / iDeal LED** | `Triones*`, `LEDBlue*`, `LEDBLE*`, `Dream~*`, `QHM-*`, `LEDnet*`, `HappyLighting*`, `Zengge*`, `SurpLife*`, `MagicHue*`, `LED_DMX*`, `DMX-*`, `IDL-*`, `ISP-*` | `ff01`, `ffd5`, `ffd9`, `ffe9`, `ffe5` | `CC 23/24 33`, `56 R G B 00 F0 AA`, `BB [mode] [speed] 44` | Живлення, RGB/HSV, Масштабування яскравості, Білий, **Швидкість**, 20 точних режимів (`0x25`–`0x38`) |
| **SP1xx (Піксельні контролери)** | `SP110E`, `SP105E`, `SP107E`, `SP108E` | `0000ffe0` / `0000ffe1` | 4 байти `[p1, p2, p3, cmd]` | Живлення (`AA`/`AB`), RGB/HSV (`1E`), Яскравість (`2A`), **Швидкість** (`03`), Ефекти (`2C`) |
| **BanlanX (SP6xx)** | `SP611E`, `SP601E`, `SP630E`, `SP511E`, `SP621E`, `BanlanX*` | `0000ffe0` / `0000ffe1` | `0xA0` + CRC-16/MODBUS (LE) | Живлення (`0x11`), Яскравість (`0x13`), RGB/HSV (`0x15`), Білий |
| **MiPow Playbulb** | `PLAYBULB*` | `0000fffc` | 4 байти `[W, R, G, B]` / 8-байт ефект | Живлення, RGB/HSV, Яскравість, Білий, **Швидкість**, Ефекти |

---

## Основні можливості

- **Сучасний темний інтерфейс (`#0B0D10` + неоновий лайм `#B7F300`):** рівні однорядкові кнопки без переносу тексту, індикатор сигналу RSSI, швидкі кружечки кольорів та лог BLE-підключень.
- **Подвійний вибір кольору (`HSV` та `RGB`):**
  - Широка 7-колірна спектральна шкала **Hue (`0–360°`)** та динамічні градієнтні смуги **Saturation** і **Value** з вертикальною рискою-повзунком.
  - Миттєва двостороння синхронізація з **RGB (`0–255`)** та `#HEX`.
- **Адаптивні елементи керування:**
  - **Яскравість** (`1–100%` або `1–255` апаратно / програмне масштабування RGB).
  - **Температура білого** (`2000K–9000K`).
  - **Швидкість ефектів (`Effect Speed`)** — з'являється автоматично на контролерах, які підтримують швидкість (`MohuanLED`, `LotusLamp X`, `Triones`, `SP1xx`, `Playbulb`).
  - **Керування TV-камерою** (для камерних стрічок `MELK-TVLed` / `SXY-TVled`: режим Ambilight Picker, запит синхронізації камери, напрямок CW/CCW).
  - **Масове керування:** ввімкнути / вимкнути / червоний / веселка одразу для всіх знайдених стрічок.
- **Надійний BLE-рушій для Android:**
  - Автоматично зупиняє активне сканування перед `connectGatt`, щоб уникнути помилок `status=147/133`.
  - Підписується на notify-характеристики (`2b10` / `fff4`), як того вимагають нові контролери (`H70D2`, `MELK`).
  - Автоматично робить до **3 спроб** перепідключення з паузою та watchdog-таймаутом `10 с`.
- **Автоматична багатомовність (8 мов):**
  - Основна мова — **English** (`values/strings.xml`), автоматично перемикається на **Українську**, **Іспанську**, **Німецьку**, **Французьку**, **Польську**, **Португальську** або **Китайську** залежно від мови телефону.

---

## Де завантажити APK

1. Перейдіть у вкладку [**Actions**](https://github.com/Trotsvitalya/BLE_LED_Control/actions) цього репозиторію.
2. Відкрийте останній успішний запуск **Build Android APK**.
3. Внизу у розділі **Artifacts** завантажте **`BLE-LED-Control-debug`**.
4. Розпакуйте архів і встановіть `app-debug.apk` на телефон (Android 7.0+).

---

## Локальна збірка

Потрібно: **JDK 17+**, **Android SDK (API 34)**, **Gradle 8.7+**.

```bash
gradle assembleDebug --no-daemon
```

Готовий файл з'явиться за шляхом `app/build/outputs/apk/debug/app-debug.apk`.
