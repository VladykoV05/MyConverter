# MyConverter

Android-приложение для поиска отделений Беларусбанка с актуальными курсами валют, фильтрацией и встроенным калькулятором обмена.

## Возможности

- Загрузка курсов валют из API Беларусбанка
- Оффлайн-режим через кэш в Room Database
- Поиск по городу, улице и названию отделения
- Фильтры по типу населённого пункта и городу
- Топ-10 лучших курсов для покупки или продажи валюты
- Избранные отделения
- Калькулятор обмена на экране деталей отделения

## Стек технологий

- **Kotlin** + **Android SDK**
- **Retrofit** + **OkHttp** — сетевые запросы
- **Room** — локальное хранение
- **Coroutines** + **Flow** — асинхронность
- **ViewModel** + **Repository** — архитектура
- **ViewBinding** + **RecyclerView** + **DiffUtil**
- **Material Design 3**

## Архитектура

```
UI (Activity) → ViewModel → Repository → API / Room DAO
```

## Требования

- Android Studio Ladybug или новее
- JDK 11+
- Android SDK 36
- minSdk 24

## Сборка

```bash
git clone <your-repo-url>
cd MyConverter
./gradlew assembleDebug
```

APK будет в `app/build/outputs/apk/debug/`.

## API

Данные загружаются с [API Беларусбанка](https://belarusbank.by/api/kursExchange).

## Структура проекта

```
app/src/main/java/com/vladykoivan/myconverter/
├── data/           # Room entities, DAO, Database
├── network/        # Retrofit API client
├── repository/     # Единая точка доступа к данным
├── ui/             # ViewModels
├── util/           # Бизнес-логика (фильтрация курсов)
├── MainActivity.kt
├── BranchDetailsActivity.kt
└── BranchAdapter.kt
```

## Тесты

```bash
./gradlew test
```

Unit-тесты покрывают парсинг курсов, фильтрацию и логику калькулятора.

## Лицензия

MIT — см. [LICENSE](LICENSE).
