# PocketPal ProGuard Rules

# Room Database
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao class *
-dontwarn androidx.room.paging.**

# MPAndroidChart
-keep class com.github.mikephil.charting.** { *; }

# Keep model classes
-keep class com.pocketpal.model.** { *; }

# Keep database classes
-keep class com.pocketpal.database.** { *; }
