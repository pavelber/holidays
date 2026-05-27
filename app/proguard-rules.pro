# Keep KosherJava calendar classes readable to R8. The app calls these APIs directly,
# but keeping them avoids surprises if the library uses reflective access internally.
-keep class com.kosherjava.zmanim.hebrewcalendar.** { *; }
-keep class com.kosherjava.zmanim.util.** { *; }

# Keep Kotlin metadata for better crash reports and Play Console diagnostics.
-keep class kotlin.Metadata { *; }
