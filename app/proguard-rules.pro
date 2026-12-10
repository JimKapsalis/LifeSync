# LifeSync ProGuard / R8 Rules
# Keeps reflection-accessed Android components and Room database classes while
# letting R8 strip unused Compose, Material Icons, and Kotlin code.

# Keep AndroidManifest-declared BroadcastReceivers & AppWidgetProviders
-keep class com.lifesync.app.widget.SavingsWidgetProvider { *; }
-keep class com.lifesync.app.notifications.ReminderReceiver { *; }

# Keep Room database, DAOs, and entity data models
-keep class com.lifesync.app.data.PulseDayDatabase { *; }
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep class com.lifesync.app.data.** { *; }

# Keep Kotlin metadata needed by Room/coroutines reflection if any
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Silence harmless warnings from optional coroutines/JDK classes
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
