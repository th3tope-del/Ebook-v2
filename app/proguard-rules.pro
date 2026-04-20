# Project specific ProGuard rules.
# Keep Room generated database implementation.
-keep class * extends androidx.room.RoomDatabase
-dontwarn javax.annotation.**
-dontwarn org.slf4j.**
