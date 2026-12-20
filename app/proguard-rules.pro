# Keep line numbers for crash debugging
-keepattributes SourceFile,LineNumberTable

# Keep Room entities & DAOs
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }

# Keep Moshi adapters & data/network models
-keep @com.squareup.moshi.JsonClass class * { *; }
-keep class com.example.network.** { *; }
-keep class com.example.news.** { *; }
-keep class com.example.data.** { *; }
-keep class com.example.alarm.** { *; }

# Keep widget receiver
-keep class com.example.widget.SmaranHomeWidgetProvider { *; }
