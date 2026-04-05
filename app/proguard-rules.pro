# ProGuard rules for the Affectation app
-keep class com.affectation.app.ProductionLine { *; }
-keep class com.affectation.app.Shift { *; }
-keep class com.affectation.app.HistoryEntry { *; }

# Basic Android rules
-keepattributes Signature
-keepattributes *Annotation*
-dontwarn androidx.**
-dontwarn com.google.android.material.**
