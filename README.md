# 🎨 PixelStudio

Aplicación de escritorio desarrollada en **Java 17** con **Maven** y **SQLite** para la captura, gestión y pixelado de imágenes.

## ✨ Características principales
* **Captura con cámara web:** Toma fotografías directamente desde la aplicación (`webcam-capture`).
* **Procesamiento Pixel Art:** Convierte imágenes y genera vistas previas pixeladas.
* **Persistencia local:** Guarda registros y configuraciones en base de datos **SQLite** (`pixelstudio.db`).

## 📸 Capturas de pantalla
<img width="1452" height="937" alt="Captura de pantalla 2026-12-09 084400" src="https://github.com/user-attachments/assets/c0796f2a-110e-4fb7-82af-ec8f3ab698c0" />
<img width="1452" height="937" alt="Captura de pantalla 2026-12-09 084527" src="https://github.com/user-attachments/assets/c2bae936-6337-4e45-977a-34dbaed1fa4a" />
<img width="1461" height="935" alt="Captura de pantalla 2026-12-09 205827" src="https://github.com/user-attachments/assets/4b58e657-8392-4963-8b58-b6d1ca854a3e" />
<img width="1447" height="935" alt="Captura de pantalla 2026-12-09 205934" src="https://github.com/user-attachments/assets/e33cd7f7-8916-4fd8-b4fe-1cd50fdb0789" />
<img width="1443" height="932" alt="Captura de pantalla 2026-12-09 205956" src="https://github.com/user-attachments/assets/10a68461-ebe4-4f38-9011-c1c821586314" />
<img width="1447" height="933" alt="Captura de pantalla 2026-12-09 210100" src="https://github.com/user-attachments/assets/bf349dd9-3f3b-4693-9885-b95ea6bb1c06" />

## 📥 Cómo descargar y ejecutar

### Opción 1: Usar el ejecutable en Windows (Recomendado - No requiere instalar Java)
1. En la columna derecha de este repositorio, haz clic en [**Releases**](../../releases) (o entra directamente a **PixelStudio v1.0 - Ejecutable para Windows**).
2. Despliega la sección **Assets** y descarga el archivo **`PixelStudio_Ejecutable.zip`**.
3. Descomprime el archivo `.zip` en cualquier carpeta de tu computadora.
4. Abre la carpeta extraída y haz doble clic en **`PixelStudio.exe`**.

### Opción 2: Ejecutar desde el código fuente (Eclipse / VS Code / IntelliJ)
1. Haz clic en el botón verde **`<> Code`** arriba a la derecha y selecciona **Download ZIP**.
2. Descomprime el archivo descargado en tu computadora.
3. Asegúrate de tener instalado **Java JDK 17** o superior.
4. Importa el proyecto en tu IDE:
   * **En Eclipse:** `File` > `Import...` > `Maven` > `Existing Maven Projects` y selecciona la carpeta descomprimida.
   * **En VS Code:** `File` > `Open Folder...` y selecciona la carpeta descomprimida.
5. Ejecuta la clase principal: `com.pixelstudio.aplicacion.PixelStudioApp`.

## 🛠️ Tecnologías utilizadas
* **Java 17** (Swing / AWT)
* **Apache Maven**
* **SQLite JDBC**
* **Sarxos Webcam Capture**
