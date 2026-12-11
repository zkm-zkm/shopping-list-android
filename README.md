# 🛒 Shopping List — Android app

[English](#english) · [Русский](#русский) · [Қазақша](#қазақша)

<p align="center">
  <img src="docs/screenshots/19_list_en.png" width="220">
  <img src="docs/screenshots/21_add_en.png" width="220">
  <img src="docs/screenshots/20_stats_en.png" width="220">
</p>

**Stack:** Kotlin · Android SDK (min 24, target 37) · Material Components · SharedPreferences + JSON · JUnit

📦 **Download APK:** see [Releases](../../releases)

---

## English

A native Android shopping list application with three interface languages (Kazakh, Russian, English).

### Features
- Add, edit and delete items (name, quantity, price, category with emoji)
- Form validation with clear error messages
- Mark items as bought, filter *All / To buy / Bought*
- Swipe-to-delete with confirmation dialog
- Statistics screen: total cost, spent vs. remaining, breakdown by category
- Settings: in-app language switch (kk / ru / en) without restart
- Data persists between launches (JSON in SharedPreferences)
- Edge-to-edge layout with proper window insets
- Unit tests for the statistics logic

### Architecture
`MainActivity` (list + filters) → `AddEditItemActivity` (form) → `StatsActivity` / `SettingsActivity`.
Data layer: `ShoppingRepository` (CRUD over JSON), `ShoppingItem` (model), `ShoppingStats` (pure calculation logic, covered by tests).

<p align="center"><img src="docs/diagrams/diagram_architecture.png" width="600"></p>

### Run
1. Open the project in **Android Studio** (Ladybug or newer).
2. Let Gradle sync, then press **Run** on an emulator or device (Android 7.0+).
3. Tests: `./gradlew test`

---

## Русский

Нативное Android-приложение «Список покупок» с тремя языками интерфейса (казахский, русский, английский).

### Возможности
- Добавление, редактирование и удаление товаров (название, количество, цена, категория с эмодзи)
- Валидация формы с понятными сообщениями об ошибках
- Отметка «куплено», фильтр *Все / Купить / Куплено*
- Удаление свайпом с подтверждением
- Экран статистики: общая сумма, потрачено / осталось, разбивка по категориям
- Настройки: смена языка (kk / ru / en) прямо в приложении
- Данные сохраняются между запусками (JSON в SharedPreferences)
- Unit-тесты для логики статистики

### Запуск
Откройте проект в **Android Studio**, дождитесь синхронизации Gradle и нажмите **Run**. Тесты: `./gradlew test`.

---

## Қазақша

Үш тілді (қазақ, орыс, ағылшын) интерфейсі бар «Сатып алу тізімі» Android қосымшасы.

### Мүмкіндіктері
- Тауарды қосу, өңдеу және өшіру (атауы, саны, бағасы, эмодзи бар санат)
- Форманы тексеру және түсінікті қате хабарламалары
- «Сатып алынды» белгісі, *Барлығы / Алу керек / Алынды* сүзгісі
- Свайп арқылы өшіру (растаумен)
- Статистика: жалпы сома, жұмсалғаны / қалғаны, санаттар бойынша бөлу
- Баптаулар: тілді қосымша ішінде ауыстыру (kk / ru / en)
- Деректер қосымша жабылса да сақталады (SharedPreferences ішінде JSON)
- Статистика логикасына арналған unit-тесттер

### Іске қосу
Жобаны **Android Studio**-да ашып, Gradle синхрондалғанын күтіңіз де, **Run** батырмасын басыңыз. Тесттер: `./gradlew test`.

---

<details>
<summary>📸 More screenshots</summary>

| | | |
|---|---|---|
| <img src="docs/screenshots/02_list_kk.png" width="200"> | <img src="docs/screenshots/03_validation_kk.png" width="200"> | <img src="docs/screenshots/08_swipe_delete_kk.png" width="200"> |
| <img src="docs/screenshots/11_stats_kk.png" width="200"> | <img src="docs/screenshots/13_settings_kk.png" width="200"> | <img src="docs/screenshots/15_list_ru.png" width="200"> |

</details>
