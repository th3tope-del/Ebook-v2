# E-Book Library (Android, Java, XML, MVVM)

Полноценное Android-приложение "Электронная библиотека" на **Java** для **Android Studio**.

## Что реализовано

- Welcome Screen с кнопкой **Get Started**
- Локальная авторизация (**Room Database**) с экранами **Login / Register**
- Главный экран библиотеки с:
  - `SearchView`
  - фильтром по жанрам
  - списком книг через `RecyclerView`
  - карточками `CardView`
- Экран деталей книги:
  - большая обложка
  - название
  - автор
  - жанр
  - рейтинг
  - описание
  - кнопка **Read Now**
- Поддержка **EPUB**:
  - автоматическое чтение всех `.epub` из `app/src/main/assets/books/`
  - парсинг EPUB-метаданных (title, author, genre, description, cover)
  - открытие книги через **FolioReader**
- Избранное:
  - добавление / удаление книги
  - отдельная вкладка **Favorites**
- Профиль:
  - имя пользователя
  - email
  - **Account Settings**
  - **Reading Activity**
  - **Logout**
- Нижняя навигация:
  - **Home**
  - **Favorites**
  - **Profile**
- Тёмная тема:
  - переключатель **Dark Mode**
  - сохранение выбора в `SharedPreferences`
  - применение через `AppCompatDelegate`
- Обработка поворота экрана:
  - выбор вкладки сохраняется в `MainActivity`
  - логика поиска/фильтра и данные хранятся во `ViewModel`

## Технологии

- **Language:** Java
- **UI:** XML layouts
- **Architecture:** MVVM
- **Database:** Room
- **Reader:** FolioReader
- **Min SDK:** 21
- **Compile SDK / Target SDK:** 35
- **Material Design:** `MaterialComponents.DayNight`

## Структура проекта

```text
EBookLibrary/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── assets/books/
│       │   ├── android_fundamentals.epub
│       │   ├── curious_planets.epub
│       │   ├── midnight_in_the_library.epub
│       │   └── mindful_reading.epub
│       ├── java/com/example/ebooklibrary/
│       │   ├── EBookLibraryApp.java
│       │   ├── activities/
│       │   │   ├── WelcomeActivity.java
│       │   │   ├── AuthActivity.java
│       │   │   ├── MainActivity.java
│       │   │   ├── BookDetailActivity.java
│       │   │   └── ReaderActivity.java
│       │   ├── adapters/
│       │   │   └── BookAdapter.java
│       │   ├── database/
│       │   │   ├── AppDatabase.java
│       │   │   ├── dao/
│       │   │   │   ├── BookDao.java
│       │   │   │   ├── UserDao.java
│       │   │   │   ├── FavoriteDao.java
│       │   │   │   └── ReadingActivityDao.java
│       │   │   └── entities/
│       │   │       ├── BookEntity.java
│       │   │       ├── UserEntity.java
│       │   │       ├── FavoriteEntity.java
│       │   │       └── ReadingActivityEntity.java
│       │   ├── model/
│       │   │   ├── Event.java
│       │   │   ├── AuthResult.java
│       │   │   ├── OperationResult.java
│       │   │   └── ReadingStats.java
│       │   ├── repository/
│       │   │   ├── RepositoryCallback.java
│       │   │   ├── UserRepository.java
│       │   │   └── BookRepository.java
│       │   ├── ui/
│       │   │   ├── HomeFragment.java
│       │   │   ├── FavoritesFragment.java
│       │   │   └── ProfileFragment.java
│       │   ├── utils/
│       │   │   ├── AppExecutors.java
│       │   │   ├── AssetSeeder.java
│       │   │   ├── Constants.java
│       │   │   ├── EpubMetadataParser.java
│       │   │   ├── FileUtils.java
│       │   │   ├── PasswordUtils.java
│       │   │   ├── SessionManager.java
│       │   │   ├── ThemeHelper.java
│       │   │   └── ValidationUtils.java
│       │   └── viewmodel/
│       │       ├── AuthViewModel.java
│       │       ├── HomeViewModel.java
│       │       ├── FavoritesViewModel.java
│       │       ├── ProfileViewModel.java
│       │       └── BookDetailViewModel.java
│       └── res/
│           ├── layout/
│           ├── drawable/
│           ├── menu/
│           ├── values/
│           └── values-night/
├── build.gradle
├── settings.gradle
├── gradlew
├── gradlew.bat
└── gradle/wrapper/
```

## Как это работает

### 1) Загрузка EPUB из assets
При запуске приложения класс `EBookLibraryApp` вызывает `AssetSeeder.seedBooksIfNeeded(...)`.

`AssetSeeder`:
- читает все файлы из `assets/books`
- оставляет только `.epub`
- парсит метаданные через `EpubMetadataParser`
- сохраняет книги в `Room`

### 2) Парсинг EPUB
`EpubMetadataParser` работает напрямую с ZIP-структурой EPUB:
- ищет `META-INF/container.xml`
- находит `.opf`
- достаёт:
  - `dc:title`
  - `dc:creator`
  - `dc:subject`
  - `dc:description`
  - cover image

### 3) Архитектура MVVM
- `Activity/Fragment` отвечают только за UI
- `ViewModel` держит состояние экрана
- `Repository` работает с Room и фоновой логикой
- `Room` хранит пользователей, книги, избранное и историю чтения

### 4) Избранное
Связь пользователя и книги хранится в таблице `favorites`.

### 5) Reading Activity
Каждое открытие EPUB создаёт запись в таблице `reading_activity`.
По этим данным формируется статистика на экране профиля.

### 6) Dark Mode
Класс `ThemeHelper`:
- сохраняет значение в `SharedPreferences`
- переключает `AppCompatDelegate.MODE_NIGHT_YES / NO`
- тема применяется ко всему приложению

## Основные зависимости

Смотри `app/build.gradle`.

Ключевые библиотеки:
- `androidx.appcompat:appcompat:1.7.1`
- `com.google.android.material:material:1.13.0`
- `androidx.room:room-runtime:2.7.2`
- `com.github.FolioReader:FolioReader-Android:0.5.4`

## Как запустить

1. Открой папку проекта в **Android Studio**.
2. Дождись Gradle Sync.
3. Установи Android SDK Platform 35.
4. Запусти приложение на эмуляторе или устройстве.

## Важная заметка по Gradle Wrapper

В архиве добавлены `gradlew` и `gradlew.bat` со встроенным авто-получением `gradle-wrapper.jar`, если файла нет локально.

Это сделано, чтобы проект можно было открыть даже без заранее сохранённого бинарного wrapper jar. Если интернет на машине отключён, нужно один раз добавить `gradle/wrapper/gradle-wrapper.jar` вручную или выполнить `gradle wrapper` на машине с установленным Gradle.

## Что можно улучшить дальше

- добавить реальный экран настроек аккаунта с изменением email и пароля
- заменить локальную авторизацию на Firebase Authentication
- вынести reader-конфигурацию FolioReader в отдельный helper
- добавить unit/instrumentation tests
- добавить пагинацию или категории по авторам

