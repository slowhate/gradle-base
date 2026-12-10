package myapps.icons

data class AppIcon(
    val key: String,          // "A", "B", "C" — стабильно между версиями
    val title: String,        // человеческое название стиля
    val aliasName: String,    // полное имя компонента: "com.slowhate.cyclecalendar.LauncherStyleA"
    val iconRes: Int          // R.mipmap.ic_launcher_style_a — превью и фактическая иконка
)
