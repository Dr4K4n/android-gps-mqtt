# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in /sdk/tools/proguard/proguard-android.txt

# Keep model classes
-keep class com.example.locationtracker.model.* { *; }

# Keep database helper
-keep class com.example.locationtracker.db.* { *; }

# Keep service classes
-keep class com.example.locationtracker.service.* { *; }

# Keep activity classes
-keep class com.example.locationtracker.ui.* { *; }

# MQTT
-keep class org.eclipse.paho.** { *; }
-dontwarn org.eclipse.paho.**
