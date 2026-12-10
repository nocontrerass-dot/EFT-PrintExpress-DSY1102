# PrintExpress — Sistema de Gestión de Órdenes de Impresión (DSY1102)

Aplicación de escritorio desarrollada en **Java 17**, **JavaFX 21 (FXML + CSS)** y **MySQL 8.0 (JDBC)** bajo arquitectura **MVC + DAO + Repository** para la Evaluación Final Transversal de **Desarrollo Orientado a Objetos II (DSY1102 - Sección 005D)**.

## Integrantes y Docente
* **Integrantes:** Noelia Contreras y Alan Uribe
* **Docente:** Eduardo Baeza
* **Sección:** 005D

## Instrucciones de Ejecución
1. Ejecutar el script `database/printexpress_db.sql` en MySQL 8.0+.
2. Verificar credenciales en `src/main/java/cl/duoc/printexpress/persistence/DatabaseConnection.java` (`USER = "root"`, `PASSWORD = ""`).
3. Compilar y ejecutar con Maven:
   ```bash
   mvn clean javafx:run
   ```
