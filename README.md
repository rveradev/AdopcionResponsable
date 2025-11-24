# AdopcionResponsable

[![Android Studio Shield](https://img.shields.io/badge/Android_Studio-3DDC84?style=for-the-badge&logo=android-studio&logoColor=white)](https://developer.android.com/studio)
[![Kotlin Shield](https://img.shields.io/badge/Kotlin-0095D5?&style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose Shield](https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=google&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room Shield](https://img.shields.io/badge/Room-DB-orange?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/topic/libraries/architecture/room)
[![Android Nougat Shield](https://img.shields.io/badge/API_24_Nougat-33B5E5?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/about/versions/nougat)
[![Licencia](https://img.shields.io/badge/License-MIT-green?style=for-the-badge)](https://opensource.org/licenses/MIT)

-----

## Descripción del Proyecto

**AdopcionResponsable** es una aplicación de Android desarrollada en **Kotlin** enfocada en abordar el problema de la sobrepoblación y el abandono de animales de compañía en Chile, buscando promover la **Tenencia Responsable** en línea con la **Ley Cholito**.

El objetivo central del proyecto es establecer un canal eficiente que conecte a los animales que buscan hogar con **adoptantes responsables**, facilitando la gestión de mascotas ingresadas por los usuarios y simplificando el proceso de solicitud de visitas para adopción.

### Funcionalidades Clave

* **Autenticación (Demo):** Implementación de una autenticación básica para la demostración de acceso.
* **Base de Datos Local (Room):** Persistencia de datos de mascotas utilizando la base de datos local **Room** (SQLite).
* **Ingreso de Mascotas:** Los usuarios pueden registrar nuevas mascotas disponibles para adopción.
* **Visualización de Mascotas:** Exploración de todas las mascotas disponibles para adopción ingresadas en la aplicación.
* **Gestión de Adopciones:** Ver y administrar las mascotas propias ingresadas para el proceso de adopción.
* **Solicitud de Visita:** Funcionalidad para que los interesados puedan solicitar una visita para conocer a una mascota de otro dueño.

-----

## Tecnologías Clave

Este proyecto está construido con la arquitectura y las herramientas modernas de desarrollo de Android:

| Categoría | Tecnología | Uso |
| :--- | :--- | :--- |
| **Lenguaje** | **Kotlin (v2.0.21)** | Lenguaje principal de desarrollo. |
| **Persistencia** | **Android Room (v2.6.1)** | Gestión de la base de datos local (SQLite) para guardar información de mascotas y usuarios. |
| **Arquitectura** | **Kotlin Coroutines (v2.6.1)** | Soporte para operaciones de base de datos asíncronas (`room-ktx`). |
| **Plugins** | **KSP** | Procesador de anotaciones para Room (`com.google.devtools.ksp`). |
| **Plugins** | **Parcelize** | Simplificación de la serialización de objetos (`org.jetbrains.kotlin.plugin.parcelize`). |
| **Plugins** | **Safe Args** | Navegación segura entre fragmentos (`androidx.navigation.safeargs.kotlin`). |
| **Pruebas** | **JUnit, Mockito/Mockito-Kotlin, Robolectric** | Conjunto de herramientas para pruebas unitarias e instrumentadas. |
| **Pruebas** | **AndroidX Test** | Componentes de prueba para Android (`androidx.test.ext`, `espresso`). |

-----

## Requisitos del Sistema y Ejecución Local

### Requisitos Previos

Para desarrollar y ejecutar la aplicación, necesitas:

* **Android Studio** (versión reciente recomendada).
* **SDK de Android** (con la plataforma de destino instalada).
* **Android API Nivel 24 (Nougat)** como mínimo.
* Conexión a internet para la descarga de dependencias de Gradle.

### 1\. Clonar el Repositorio

Abre tu terminal o Git Bash y clona el proyecto:

```bash
git clone <URL_DE_ESTE_REPOSITORIO>
cd AdopcionResponsable
```

### 2\. Abrir y Sincronizar en Android Studio

1.  Abre **Android Studio**.
2.  Selecciona **File** \> **Open** y navega hasta la carpeta `AdopcionResponsable`.
3.  Espera a que **Gradle** sincronice y descargue todas las dependencias listadas en los archivos `build.gradle.kts`. Esto puede tardar unos minutos la primera vez.

### 3\. Ejecutar la Aplicación

1.  Selecciona un **dispositivo de destino** (emulador o dispositivo físico con **API 24 o superior**).
2.  Haz clic en el botón **Run** (el ícono del triángulo verde).
3.  La aplicación se instalará y se iniciará en el dispositivo seleccionado.

> **Nota:** Este proyecto utiliza solo una base de datos local **Room** para la persistencia de datos de la demo, por lo que no se requiere ninguna clave de API externa o configuración especial.

-----

## Estructura de Pruebas

El proyecto incluye un conjunto de pruebas para asegurar la calidad y el funcionamiento de sus componentes:

### 🔬 Pruebas Unitarias (`test/`)

Se enfocan en validar la lógica de las clases individuales sin necesidad de un dispositivo Android, utilizando las siguientes librerías:

* `junit` y `kotlin("test")`
* `androidx.arch.core:core-testing` para reglas de arquitectura.
* `org.robolectric:robolectric` para pruebas que necesitan simular componentes de Android.
* `mockito:mockito-core` y `mockito.kotlin:mockito-kotlin` para simulación de dependencias (mocks).

### 📱 Pruebas Instrumentadas (`androidTest/`)

Diseñadas para ejecutarse en un dispositivo o emulador Android real, verificando la interacción de los componentes de la interfaz de usuario:

* `androidx.test.ext:junit-ktx` y `androidx.test.espresso:espresso-core`
* `mockito:mockito-android` y `mockito.kotlin:mockito-kotlin`
* `androidx.fragment:fragment-testing` para probar los Fragmentos de forma aislada.
=