package com.cst.richard.vppassword.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeVariant(val titleEn: String, val titleCn: String) {
    PEBBLE_LIGHT("Pebble Light", "鹅卵石浅色"),
    MIDNIGHT_DARK("Midnight Dark", "午夜极暗"),
    OCEAN_BLUE("Ocean Blue", "深海静谧青"),
    FOREST_GREEN("Forest Green", "迷雾森林绿"),
    ROYAL_NAVY("Royal Navy", "皇家海军蓝"),
    TITANIUM_MATTE("Titanium Matte", "钛晶灰");

    fun getTitle(): String = when (this) {
        PEBBLE_LIGHT -> com.cst.richard.vppassword.ui.AppLanguage.t("Pebble Light", "鹅卵石浅色", "鵝卵石淺色", "ペブルライト", "Pebble Light", "Pebble Light", "조약돌 라이트", "Pebble Light")
        MIDNIGHT_DARK -> com.cst.richard.vppassword.ui.AppLanguage.t("Midnight Dark", "午夜极暗", "午夜極暗", "ミッドナイトダーク", "Minuit sombre", "Mitternachtsdunkel", "미드나잇 다크", "Medianoche oscuro")
        OCEAN_BLUE -> com.cst.richard.vppassword.ui.AppLanguage.t("Ocean Blue", "深海静谧青", "深海靜謐青", "オーシャンブルー", "Bleu océan", "Ozeanblau", "오션 블루", "Azul océano")
        FOREST_GREEN -> com.cst.richard.vppassword.ui.AppLanguage.t("Forest Green", "迷雾森林绿", "迷霧森林綠", "フォレストグリーン", "Vert forêt", "Waldgrün", "포레스트 그린", "Verde bosque")
        ROYAL_NAVY -> com.cst.richard.vppassword.ui.AppLanguage.t("Royal Navy", "皇家海军蓝", "皇家海軍藍", "ロイヤルネイビー", "Royal Navy", "Königliche Marine", "로열 네이비", "Armada real")
        TITANIUM_MATTE -> com.cst.richard.vppassword.ui.AppLanguage.t("Titanium Matte", "钛晶灰", "鈦晶灰", "チタンマット", "Titane mat", "Titanmatt", "티타늄 매트", "Titanio mate")
    }
}

val MidnightColorScheme = darkColorScheme(
    primary = Color(0xFF7DD3FC),
    onPrimary = Color(0xFF082032),
    primaryContainer = Color(0xFF16324A),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = Color(0xFFE5C185),
    onSecondary = Color(0xFF1A140B),
    background = Color(0xFF0B0E14),
    surface = Color(0xFF131822),
    surfaceVariant = Color(0xFF1D2432),
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF475569),
    outlineVariant = Color(0xFF283244)
)

val PebbleColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A5F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7F5),
    onPrimaryContainer = Color(0xFF102A43),
    secondary = Color(0xFFB68D40),
    onSecondary = Color.White,
    background = Color(0xFFF6F5F2),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECEAE4),
    onBackground = Color(0xFF1A1C1E),
    onSurface = Color(0xFF1A1C1E),
    onSurfaceVariant = Color(0xFF5F656D),
    outline = Color(0xFFB8B5AD),
    outlineVariant = Color(0xFFE2DFD7)
)

val OceanColorScheme = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF062925),
    primaryContainer = Color(0xFF133B4E),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFF93C5FD),
    background = Color(0xFF081426),
    surface = Color(0xFF0F2038),
    surfaceVariant = Color(0xFF182D4A),
    onBackground = Color(0xFFEFF6FF),
    onSurface = Color(0xFFEFF6FF),
    onSurfaceVariant = Color(0xFF94B0CB),
    outline = Color(0xFF3A5576),
    outlineVariant = Color(0xFF1F3857)
)

val ForestColorScheme = darkColorScheme(
    primary = Color(0xFF86EFAC),
    onPrimary = Color(0xFF0A2615),
    primaryContainer = Color(0xFF1F3B29),
    onPrimaryContainer = Color(0xFFDCFCE7),
    secondary = Color(0xFFD9C398),
    background = Color(0xFF111813),
    surface = Color(0xFF19231C),
    surfaceVariant = Color(0xFF243228),
    onBackground = Color(0xFFF0F5F1),
    onSurface = Color(0xFFF0F5F1),
    onSurfaceVariant = Color(0xFF9CB0A1),
    outline = Color(0xFF425948),
    outlineVariant = Color(0xFF2A3B2F)
)

val TitaniumColorScheme = darkColorScheme(
    primary = Color(0xFFE2E8F0),
    onPrimary = Color(0xFF18181B),
    primaryContainer = Color(0xFF3F3F46),
    onPrimaryContainer = Color(0xFFF4F4F5),
    secondary = Color(0xFFD4AF37),
    background = Color(0xFF1C1C1E),
    surface = Color(0xFF262629),
    surfaceVariant = Color(0xFF333338),
    onBackground = Color(0xFFFAFAFA),
    onSurface = Color(0xFFFAFAFA),
    onSurfaceVariant = Color(0xFFA1A1AA),
    outline = Color(0xFF52525B),
    outlineVariant = Color(0xFF3A3A40)
)

val RoyalNavyColorScheme = darkColorScheme(
    primary = Color(0xFFE8D3A2),
    onPrimary = Color(0xFF0B192C),
    primaryContainer = Color(0xFF16325B),
    onPrimaryContainer = Color(0xFFF7E7CE),
    secondary = Color(0xFFC5A869),
    background = Color(0xFF071426),
    surface = Color(0xFF0E213C),
    surfaceVariant = Color(0xFF172F52),
    onBackground = Color(0xFFF7E7CE),
    onSurface = Color(0xFFF7E7CE),
    onSurfaceVariant = Color(0xFFB8A98E),
    outline = Color(0xFF4B5D78),
    outlineVariant = Color(0xFF20385B)
)

@Composable
fun VPPasswordTheme(
    themeVariant: ThemeVariant = ThemeVariant.MIDNIGHT_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeVariant) {
        ThemeVariant.PEBBLE_LIGHT -> PebbleColorScheme
        ThemeVariant.MIDNIGHT_DARK -> MidnightColorScheme
        ThemeVariant.OCEAN_BLUE -> OceanColorScheme
        ThemeVariant.FOREST_GREEN -> ForestColorScheme
        ThemeVariant.ROYAL_NAVY -> RoyalNavyColorScheme
        ThemeVariant.TITANIUM_MATTE -> TitaniumColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
