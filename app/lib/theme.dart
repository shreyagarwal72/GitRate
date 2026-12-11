import 'package:flutter/material.dart';

class GitRateColors {
  static const paper = Color(0xFF0A0B0D);
  static const surface = Color(0xFF141519);
  static const surface2 = Color(0xFF1C1E23);
  static const line = Color(0xFF26282E);
  static const ink = Color(0xFFEDEDEA);
  static const muted = Color(0xFF8E9096);
  static const accent = Color(0xFFD4FF3A);
}

ThemeData buildGitRateTheme() {
  return ThemeData.dark().copyWith(
    scaffoldBackgroundColor: GitRateColors.paper,
    appBarTheme: const AppBarTheme(
      backgroundColor: GitRateColors.paper,
      foregroundColor: GitRateColors.ink,
      elevation: 0,
      surfaceTintColor: Colors.transparent,
    ),
    cardColor: GitRateColors.surface,
    dividerColor: GitRateColors.line,
    colorScheme: const ColorScheme.dark(
      primary: GitRateColors.accent,
      onPrimary: GitRateColors.paper,
      surface: GitRateColors.surface,
      onSurface: GitRateColors.ink,
    ),
    navigationBarTheme: NavigationBarThemeData(
      backgroundColor: GitRateColors.paper,
      indicatorColor: GitRateColors.surface2,
      labelTextStyle: WidgetStateProperty.all(
        const TextStyle(fontSize: 12, color: GitRateColors.muted),
      ),
    ),
  );
}
