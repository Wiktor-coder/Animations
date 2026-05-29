# Animations Demo App

Приложение для демонстрации различных типов анимаций на Android. Проект показывает разницу между View-анимациями (твинами) и Property-анимациями, а также содержит кастомный компонент для визуализации статистики с анимированным круговым графиком.

## Скриншоты

*(добавьте скриншоты приложения, если есть)*

## Возможности

- 📊 **StatsView** — кастомный View для отображения круговой диаграммы:
    - Анимированное заполнение сегментов
    - Поворот графика в процессе анимации
    - Появление точки-индикатора по завершении
    - Отображение суммарного процента в центре

- 🎬 **Виды анимаций**:
    1. **Translate** — перемещение (XML-анимация)
    2. **Alpha** — изменение прозрачности (XML)
    3. **Scale** — масштабирование (XML)
    4. **Rotate** — вращение (XML)
    5. **Combined** — комбинированная (XML)
    6. **ObjectAnimator** — Property-анимация прозрачности + вращения
    7. **ViewPropertyAnimator** — цепочка анимаций с возвратом
    8. **AnimatorSet** — сложная последовательная анимация

- 🎨 **Кастомизация**: цвета, толщина линии, размер текста через XML-атрибуты

## Технологии

- Kotlin
- View Animation (XML)
- Property Animation (ObjectAnimator, ViewPropertyAnimator, AnimatorSet)
- Кастомные View с Canvas
- ValueAnimator
- Data Binding

## Структура проекта

app/

├── src/main/

│ ├── java/ru/netology/animations/

│ │ ├── ui/

│ │ │ ├── AppActivity.kt # Главная активность с кнопками

│ │ │ └── StatsView.kt # Кастомный график

│ │ └── util/

│ │ └── AndroidUtils.kt # Вспомогательные функции

│ └── res/

│ ├── anim/ # XML-анимации

│ ├── layout/ # Layout-файлы

│ └── values/ # Ресурсы (цвета, атрибуты)


## XML-анимации

Проект использует следующие XML-анимации:

- `translate_animation.xml` — перемещение по X и Y
- `alpha_animation.xml` — изменение прозрачности
- `scale_animation.xml` — увеличение/уменьшение
- `view_animation.xml` — вращение
- `combined_set.xml` — комбинация нескольких эффектов

## StatsView API

### XML-атрибуты

```xml
<ru.netology.animations.ui.StatsView
    android:layout_width="300dp"
    android:layout_height="300dp"
    app:lineWidth="5dp"
    app:fontSize="40sp"
    app:colors="@array/chart_colors" />
```

### Программное использование

```
val statsView = findViewById<StatsView>(R.id.stats)
statsView.data = listOf(0.30f, 0.25f, 0.25f, 0.20f)
```

## Ключевые особенности реализации

### Анимация в StatsView
```
valueAnimator = ValueAnimator.ofFloat(0F, 1F).apply {
addUpdateListener { anim ->
progress = anim.animatedValue as Float
currentRotation = fraction * 360F  // Плавный поворот
invalidate()
}
duration = 2500
interpolator = LinearInterpolator()
}
```

### Property Animation пример
```agsl
// Анимация прозрачности и поворота одновременно
val alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0.3f, 1f)
val rotation = ObjectAnimator.ofFloat(view, View.ROTATION, 0f, 720f)

AnimatorSet().apply {
    playTogether(alpha, rotation)
    duration = 1500
    start()
}
```
## Запуск проекта
1. Клонируйте репозиторий
2. Откройте проект в Android Studio
3. Соберите и запустите на эмуляторе или устройстве (API 21+)

## Системные требования

* minSdk: 21 (Android 5.0)
* compileSdk: последняя стабильная версия
* Kotlin: 1.9+

## Демонстрация различий

|Тип анимации|Особенности|Применение|
|------------|-----------|----------|
|View Animation|Меняет только визуал, не свойства View|Простые эффекты|
|Property Animation|Меняет реальные свойства View|Интерактив, сложные сценарии|

## Планы по развитию

* Добавить Interpolator-ы для разнообразия
* Реализовать анимацию пульсации
* Добавить кастомные кривые анимации (PathInterpolator)
* Анимировать появление текста в центре

## Контакты

По вопросам сотрудничества и консультациям обращайтесь через GitHub Issues.
Также [Почта](apostal333@gmail.com)

```
Этот README:
- Описывает функциональность приложения
- Объясняет технические решения
- Содержит примеры кода
- Помогает новым разработчикам быстро разобраться в проекте
```
