# Christmas Ornament Studio

[English](README.md) | [Русский](README.ru.md)

![Баннер Christmas Ornament Studio](docs/screenshots/banner.png)

Интерактивное Android-приложение для создания, вращения, подсветки и сохранения цифровых ёлочных игрушек. Сделано на Kotlin, Jetpack Compose, кастомном 2.5D-рендере на `Canvas` и Room в рамках **Day 22 / 30** челленджа Christmas Coding Challenge.

**Пакет:** `com.nadinee.interactivechristmasornament`

---

## Скриншоты

| Студия | Мои игрушки |
| :---: | :---: |
| <img src="docs/screenshots/studio.png" alt="Экран Christmas Ornament Studio" width="280" /> | <img src="docs/screenshots/my-ornaments.png" alt="Экран My Ornaments" width="280" /> |

---

## Возможности

### Настройка игрушки
- **3 формы:** шар (`Sphere`), капля (`Teardrop`) и колокольчик (`Bell` с золотым язычком; в режиме *Luxury* у шара и капли появляется хрустальная подвеска снизу)
- **6 цветов:** красный, зелёный, золотой, серебряный, синий и белый — каждый со своими оттенками блика, основы, тени и акцента
- **4 финиша:** глянцевое стекло (`Glossy` с преломлением), матовый (`Matte`), иней/матовое стекло (`Frosted`) и блёстки (`Glitter` с мерцающими искрами)
- **5 узоров:** снежинки (`Snowflake`), звёзды (`Stars`), завитки (`Swirls`), полосы (`Stripes`) и без узора (`None`) — с цилиндрической проекцией и масштабированием при вращении
- **3 уровня декора:** минималистичный (`Minimal`), классический (`Classic` — резной колпачок, бархатный бант, золотой пояс и гирлянда) и роскошный (`Luxury` — бант с рубиновым камнем, двойные жемчужно-золотые гирлянды, медальоны по экватору и подвеска снизу)

### Интерактивный 2.5D-движок на Canvas
Процедурная отрисовка в `OrnamentCanvas.kt`:
- Стеклянные блики, мягкий внутренний свет и узор на задней стенке, просвечивающий сквозь стекло (*Glossy* и *Frosted*)
- **Вращение пальцем по горизонтали** с инерцией и плавным затуханием
- **Маятниковое покачивание** на верёвочке
- **Вспышка по тапу** с тёплым золотым ореолом и разлётом искорок
- Отключаемый **падающий снег** и мягкое мерцающее боке на фоне

### Коллекции и действия
- **Random** — случайная комбинация с ускорением вращения и вспышкой искорок
- **Reset** — возврат к классическому изумрудному шару
- **Signature Collections (Presets)** — шторка с готовыми праздничными вариантами и живыми миниатюрами: *Emerald Heritage*, *Royal Burgundy*, *Midnight Star* и *Champagne Frost*
- **Диалог сохранения** с редактируемым автоматически предложенным названием
- **My Ornaments** — локальная коллекция в **Room** с 4 стартовыми игрушками, живыми миниатюрами на `Canvas`, открытием обратно в студию и удалением с отменой (**Undo**) через `Snackbar`

### Адаптивность и доступность
- Edge-to-Edge интерфейс с прозрачными системными панелями
- **Компактные экраны:** плавный анимированный переход между студией и коллекцией с поддержкой системной кнопки «Назад»
- **Широкие экраны (`>= 840.dp`):** двухпанельный режим (студия и коллекция рядом)
- Минимальный размер интерактивных зон `48.dp`, `contentDescription` для доступности и `testTag` на основных элементах
- Кастомная адаптивная иконка в тёмно-изумрудной и золотой гамме

---

## Архитектура стейта и рендеринга

Состояние разделено, чтобы анимация плавно работала в 60fps:
- **`StudioViewModel`** (`StateFlow<StudioUiState>`) хранит конфигурацию игрушки (форма, цвет, финиш, узор, декор), активную вкладку, состояние снега, список сохранённых игрушек из Room, видимость диалогов/шторки и лёгкие одноразовые триггеры импульсов (`pulseToken`, `pulseStrength`, `spinBoost`).
- **`OrnamentCanvas.kt`** хранит высокочастотное состояние физики локально в `OrnamentPhysicsState`, обновляя его через `LaunchedEffect` + `withFrameNanos` с ограничением `delta time`. Вращение, затухание инерции, покачивание, свечение, искорки и снег перерисовываются по лёгкому `frameTick`, не перегружая `ViewModel` 60 раз в секунду.
- **`OrnamentRepository`** объединяет работу с Room, однократное добавление стартовых игрушек и сохранение текущей конфигурации / настройки снега в `SharedPreferences`.

---

## Структура проекта

```text
app/src/main/
├── java/com/nadinee/interactivechristmasornament/
│   ├── MainActivity.kt              # Edge-to-Edge настройка и адаптивная навигация
│   ├── data/
│   │   ├── OrnamentDao.kt           # Room DAO (реактивный Flow и suspend-методы)
│   │   ├── OrnamentDatabase.kt      # Singleton база Room (ornament_studio.db)
│   │   ├── OrnamentEntity.kt        # Entity и мапперы в доменную модель
│   │   └── OrnamentRepository.kt    # Репозиторий Room, сидинг и SharedPreferences
│   ├── model/
│   │   └── OrnamentModels.kt        # Enum'ы, OrnamentConfig, пресеты и SavedOrnament
│   └── ui/
│       ├── OrnamentCanvas.kt        # 2.5D-движок на Canvas и миниатюры
│       ├── StudioScreen.kt          # Студия, действия, вкладки, пресеты и диалог сохранения
│       ├── MyOrnamentsScreen.kt     # Коллекция, пустое состояние и Snackbar с Undo
│       ├── StudioViewModel.kt       # MVVM-стейт и обработчики действий
│       └── theme/
│           ├── Color.kt             # Палитра тёмной изумрудной мастерской и золота
│           ├── Theme.kt             # Material 3 цветовые схемы и скругления
│           └── Type.kt              # Локальные Playfair Display, Raleway и Red Hat Mono
└── res/
    ├── drawable/                    # Адаптивная иконка (foreground и background)
    ├── font/                        # playfair_display.ttf, raleway.ttf, red_hat_mono.ttf
    └── values/                      # strings.xml, colors.xml, themes.xml
```

---

## Стек и дизайн-система

- **Язык:** Kotlin
- **UI:** Jetpack Compose и Material 3
- **Графика и анимация:** Compose `Canvas`, `withFrameNanos`, `pointerInput`, spring и fade-анимации
- **Локальное хранилище:** Room (через KSP) и `SharedPreferences`
- **Асинхронность:** Kotlin Coroutines и `Flow` / `StateFlow`
- **Иконки:** Material Icons Extended
- **Шрифты** (встроены локально в `res/font/`):
  - Заголовки: *Playfair Display*
  - Текст и подписи: *Raleway*
  - Метаданные и счётчики: *Red Hat Mono*
- **Цвета:** глубокий изумрудный фон (`#041610`), хвойные поверхности (`#0D2B20` / `#14372A`), тёплое золото (`#D4AF37` / `#E9C349`) и кремовый текст (`#F5EDE0`)

---

## Сборка и запуск

1. Откройте проект в Android Studio.
2. Дождитесь синхронизации Gradle (минимальный SDK — `24`).
3. Запустите конфигурацию `app` на эмуляторе или реальном Android-устройстве.

> **Примечание о версиях:** этот проект настроен под **Gradle 9.3.1 / AGP 9.1.1 / compileSdk 37**. Если открываете исходники в более старой версии Android Studio (например, Narwhal 3 / 2025.1.3), оставьте свои локальные **Gradle 8.13 / AGP 8.13.2 / Kotlin 2.0.21 / KSP 2.0.21-1.0.28 / compileSdk 36** и подключите `material-icons-extended`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` и Room `2.7.0`.

---

## Лицензия

Личный проект в рамках челленджа Christmas Coding Challenge.
