# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html


# ==============================
# Configuración ProGuard/R8 moderna para Kotlin + Retrofit + ViewModel
# ==============================

# Mantener modelos de datos (POJOs)
-keep class cl.unab.adopcionresponsable.data.db.entity.** { *; }

# Mantener DAOs de Room
-keep interface cl.unab.adopcionresponsable.data.db.dao.** { *; }

# Reglas internas de Room
-keep public class * extends androidx.room.PrimaryKey
-keep public class * extends androidx.room.Index
-keep public class * extends androidx.room.Ignore
-keep public class * extends androidx.room.Dao

# Mantener ViewModels (usados con Reflection)
-keep class * extends androidx.lifecycle.ViewModel { *; }

# Mantener clases de AndroidX Navigation y Fragments
-keep class androidx.navigation.** { *; }
-keep class androidx.fragment.app.** { *; }

# Evitar eliminar anotaciones
-keepattributes *Annotation*

# Reglas para el runtime de Kotlin
-keep class kotlin.Metadata { *; }
-keep class kotlin.coroutines.Continuation
-keep class kotlinx.coroutines.flow.** { *; }

# Evitar warnings innecesarios
-dontwarn kotlinx.coroutines.**