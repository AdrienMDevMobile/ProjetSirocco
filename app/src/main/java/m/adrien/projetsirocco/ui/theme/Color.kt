package m.adrien.projetsirocco.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

// Replay screen colors (fixed dark palette from the mockup, independent of dynamic color)
val ReplayBackground = Color(0xFF0B0E14)
val ReplayPanel = Color(0xFF121620)
val ReplaySurface = Color(0xFF151A23)
val ReplaySurface2 = Color(0xFF1A202B)
val ReplaySurface3 = Color(0xFF1E2530)
val ReplayBorder = Color(0xFF262E3B)
val ReplayText = Color(0xFFE8ECF3)
val ReplayText2 = Color(0xFFAEB6C6)
val ReplayMuted = Color(0xFF8A93A6)
val ReplayAccent = Color(0xFF2F6FEB)
val ReplayAccentSoftBackground = Color(0xFF1E2A40)
val ReplayAccentBorder = Color(0xFF3A5A99)
val ReplayAccentText = Color(0xFF8AB4FF)
val ReplayAutoBackground = Color(0xFF151D2C)
val ReplayGradientTop = Color(0xFF121826)
// Gold is reserved for the favorite state.
val ReplayFavoriteGold = Color(0xFFF5B83D)
val ReplayFavoriteBackground = Color(0xFF2A2414)
val ReplayFavoriteBorder = Color(0xFF5A4A1E)
val ReplayToastBackground = Color(0xF0121620)

// Home and History colors: dark design, built on the replay palette above.
val HistoryScreenBackground = ReplayBackground
val HistorySurface = ReplayPanel
val HistoryCardBorder = ReplaySurface3
val HistoryRowDivider = ReplaySurface3
val HistoryControlBackground = ReplaySurface2
val HistoryControlBorder = ReplayBorder
val HistoryTableHeaderBackground = Color(0xFF161B25)
val HistoryTableHeaderText = ReplayMuted
val HistoryTextPrimary = ReplayText
val HistoryTextSecondary = ReplayText2
val HistoryTextTertiary = ReplayMuted
val HistoryDateText = ReplayText
val HistoryFavoriteAccent = Color(0xFFF0B429)
val HistoryDeletePressedBackground = Color(0xFF2A1517)
val HistoryDeletePressedBorder = Color(0xFF5C2328)
val HistoryDeletePressedIcon = Color(0xFFF97066)
val HistoryLink = ReplayAccentText
val HistoryEmptyIconBackground = ReplayAccentSoftBackground
val UrlSearchFocus = ReplayAccent
val UrlSearchError = Color(0xFFF97066)

// Previous light design of Home and History, kept for a future light theme.
val HistoryLightScreenBackground = Color(0xFFF4F5F7)
val HistoryLightSurface = Color(0xFFFFFFFF)
val HistoryLightCardBorder = Color(0xFFE2E4E9)
val HistoryLightRowDivider = Color(0xFFECEEF2)
val HistoryLightControlBorder = Color(0xFFD5D8DE)
val HistoryLightTableHeaderBackground = Color(0xFF15171C)
val HistoryLightTableHeaderText = Color(0xFFFFFFFF)
val HistoryLightTextPrimary = Color(0xFF15171C)
val HistoryLightTextSecondary = Color(0xFF4A505A)
val HistoryLightTextTertiary = Color(0xFF5A606B)
val HistoryLightDateText = Color(0xFF2E323A)
val HistoryLightFavoriteAccent = Color(0xFFC77700)
val HistoryLightDeletePressedBackground = Color(0xFFFDECEC)
val HistoryLightDeletePressedBorder = Color(0xFFF3C2C2)
val HistoryLightDeletePressedIcon = Color(0xFFB42318)
val UrlSearchLightFocus = Color(0xFF3B4BD8)
val UrlSearchLightError = Color(0xFFB42318)