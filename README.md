# Proyecto Final Integrador: FastEat - Pedidos Anticipados para Cafetería

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** TecNM Campus Querétaro  
**Periodo:** Agosto - Diciembre 2026  
**PRD Seleccionado:** PRD 4 - FastEat (Pedidos Anticipados sin filas para Cafeterías del Campus)

---

## 1. Visión General y Roles de Usuario

**FastEat** es una solución móvil desarrollada en Android Studio (Java) orientada a optimizar el servicio en las cafeterías del campus mediante pedidos anticipados digitales. El sistema implementa una separación estricta y segura de tres roles de usuario con base en bases de datos distribuidas en **Firebase Cloud Firestore**:

1. **Estudiante / Cliente:**
   - Explora el menú dinámico filtrado por categorías (*Platillos, Bebidas, Snacks*).
   - Añade fotografías de platillos mediante la **Cámara** o la **Galería**.
   - Añade comentarios y notas personalizadas a sus alimentos (ej. *"Sin cebolla, salsa verde aparte"*).
   - Valida su proximidad GPS al campus (**Geofencing < 3 km** mediante GPS nativo).
   - Visualiza la ubicación de la cafetería seleccionada en un **Mapa Interactivo** y traza la ruta peatonal con **Google Maps**.
   - Administra su carrito de compras, realiza comandas y chatear en tiempo real con la cafetería.
2. **Personal de Cafetería (Dividido en 2 Tiendas Independientes):**
   - **Tienda 1 (Campus Centro)** y **Tienda 2 (Campus Norte)** operan con aislamiento total de inventario y comandas (cada personal solo visualiza los platillos y pedidos correspondientes a su tienda).
   - Agrega nuevos platillos especificando nombre, precio ($ MXN), categoría, ingredientes y fotografía (*Cámara / Galería*).
   - Actualiza la disponibilidad de los alimentos (*Disponible / Agotado*) y elimina productos del menú.
   - Recibe comandas en tiempo real, lee notas de los alumnos y actualiza el estatus de preparación (*Recibido -> En Preparación -> Listo para Retirar -> Entregado / Cancelado*).
   - Envía notificaciones push prioritarias (**Firebase Cloud Messaging / FCM**) cuando un pedido está listo para recoger y atiende el **Chat en vivo** con los alumnos.
3. **Administrador General:**
   - Cuenta con un **Panel de Administración de Usuarios** completo.
   - Crea nuevos usuarios (*Estudiantes, Personal de Tienda 1, Personal de Tienda 2, Administradores*).
   - Modifica o cambia credenciales y contraseñas de cualquier usuario.
   - Supervisa todo el sistema, inventarios y comandas.

---

## 2. Matriz de Requisitos Técnicos

| Módulo / Componente | Servicio / API Nativa | Descripción de Implementación |
| :--- | :--- | :--- |
| **Autenticación & Roles** | Firebase Auth / Firestore / Google Sign-In | Validación de credenciales locales o Google OAuth, manejo de sesiones seguras y control estricto de roles (*Estudiante, Personal Tienda 1, Personal Tienda 2, Administrador*). |
| **Menú Dinámico & Fotos** | Cloud Firestore / CameraX & MediaStore | Gestión de platillos con precios, ingredientes, estado de disponibilidad y selección fotográfica desde la cámara o galería del dispositivo. |
| **Carrito & Pedidos** | Estado Local / Firestore Write | Gestión de productos seleccionados, cálculo de totales en vivo y transmisión de comandas con notas de usuario. |
| **Geofencing & Mapas** | GPS Nativo / Google Maps Intent | Verificación de proximidad (< 3 km de la tienda seleccionada) antes de habilitar la orden, con visualización de ruta y distancia. |
| **Alertas & Chat** | FCM / Firestore Realtime | Notificaciones push de alta prioridad cuando el pedido pasa a "Listo para recoger" y chat bidireccional en tiempo real. |

---

## 3. Demostración Visual (Capturas de Pantalla)

A continuación se muestran las capturas del funcionamiento de la aplicación en las distintas vistas:

| Vista Principal / Login | Menú Dinámico | Mapa GPS & Proximidad |
| :---: | :---: | :---: |
| ![Pantalla 1](images/img1.png) | ![Pantalla 2](images/img2.png) | ![Pantalla 3](images/img3.png) |

| Carrito & Notas | Comandas de Cocina | Panel Admin Usuarios |
| :---: | :---: | :---: |
| ![Pantalla 4](images/img4.png) | ![Pantalla 5](images/img5.png) | ![Pantalla 6](images/img6.png) |

| Chat en Vivo | Cámara / Galería | Vista General |
| :---: | :---: | :---: |
| ![Pantalla 7](images/img7.png) | ![Pantalla 8](images/img8.png) | ![Pantalla 9](images/img9.png) |

---

## 4. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
- **Android Studio** (Koala / Jellyfish o superior).
- **JDK 17** o compatible.
- **Android SDK** (API 24 a API 37).
- Dispositivo físico o emulador AVD con Android 8.0 (Oreo) o superior.

### Pasos para Ejecutar:
1. Clonar el repositorio en tu equipo local:
   ```bash
   git clone https://github.com/tu-usuario/fasteat-itq.git
   ```
2. Abrir el proyecto en **Android Studio**.
3. Asegurarse de contar con el archivo de configuración **`google-services.json`** en la ruta `/app/google-services.json`.
4. Sincronizar el proyecto con los archivos **Gradle** (*File > Sync Project with Gradle Files*).
5. Compilar y ejecutar la app en tu emulador o dispositivo físico.

---

## 5. Ejecución de Pruebas

El proyecto cuenta con pruebas unitarias y de instrumentación configuradas:

- **Pruebas Unitarias Locales (JUnit 4):**
  Ejecutar el siguiente comando en la terminal para validar la lógica de negocio (cálculos de subtotal, distancias GPS y aislamiento de tiendas):
  ```bash
  ./gradlew test
  ```
- **Pruebas de Interfaz (Espresso):**
  Ejecutar en un dispositivo o emulador activo:
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```

---

## 6. Cuentas de Prueba (Demo Accounts)

Para facilitar la auditoría y revisión rápida por el docente, el sistema cuenta con cuentas preconfiguradas en la base de datos de Firebase:

* **Administrador General:**
  * **Usuario:** `admin` | **Contraseña:** `admin123`
* **Personal Tienda 1 (Campus Centro):**
  * **Usuario:** `cafeteria1` | **Contraseña:** `1234`
* **Personal Tienda 2 (Campus Norte):**
  * **Usuario:** `cafeteria2` | **Contraseña:** `1234`
* **Estudiante / Alumno:**
  * **Usuario:** `estudiante` | **Contraseña:** `1234` (Carrera: *Ing. Sistemas Computacionales*)

---

## 7. Directorio APK

El ejecutable compilado se encuentra disponible en la ruta:
- `/apk/app-debug.apk` (Lista para instalar y probar en emulador o dispositivo Android).

---
*Este repositorio es un proyecto escolar integrador sin fines comerciales ni vinculación a cuentas con datos confidenciales.*
