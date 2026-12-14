# AGENTS.md - Project Summary & Status

This document summarizes the work completed on the **yakult** Android application.

## 1. Cetak PDF Year Update
- **CetakPdfScreen.kt**: Removed the hardcoded month ("Oktober 2026") from the summary card header. It now dynamically displays **only the year** starting from the first inputted receipt's year (or the current year if no receipts have been added yet).

## 2. Recent Features
- Local persistence via `ReceiptManager` (`SharedPreferences`).
- Session authentication via `SessionManager` & `LoginActivity`.
- Real-time reactive totals and history across `DashboardScreen` and `RiwayatPenerimaanScreen`.
- Native PDF rekapitulasi export (`PdfGenerator.kt` & `CetakPdfScreen.kt`) with auto-open `FileProvider` intent viewer.

## 3. Verification
- Successfully built and tested the app (`app:assembleDebug` completed with 0 errors and 0 warnings).
