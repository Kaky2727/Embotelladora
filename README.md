# 🏭 Sistema de Gestión de Embotelladora

Aplicación de escritorio desarrollada en **Java** con interfaz gráfica **JavaFX** y persistencia en **Oracle Cloud Autonomous Database**, estructurada bajo arquitectura por capas (**MVC + DAO + Service + Repository**).

---

## 📋 Funcionalidades Principales.

* **Gestión de Inventario y Productos:** Registro, edición, consulta y control de stock de bebidas diferenciadas por tipo (`BebidaCarbonatada`, `BebidaNatural` y `AguaEmbotellada`).
* **Gestión de Clientes:** Creación, actualización y validación de clientes mediante identificador único (RUT).
* **Gestión de Despachos:** Creación de órdenes de despacho en estado `PENDIENTE`, agregación de ítems y confirmación atómica (`CONFIRMADO`) con descuento automático de stock o anulación (`CANCELADO`).

---

## 🏗️ Arquitectura del Proyecto.

* `controller` — Controladores de eventos de la interfaz JavaFX
* `dao` — Acceso a datos y consultas SQL parametrizadas (JDBC)
* `exception` — Excepciones personalizadas del dominio (`StockInsuficiente`, `DespachoInvalido`)
* `model` — Entidades, herencia, polimorfismo, enumeraciones e interfaces
* `repository` — Capa intermedia de abstracción de datos
* `service` — Lógica de negocio, validaciones y control transaccional
* `util` — Gestión centralizada de conexión a Oracle Cloud (Wallet)
* `view` — Vistas visuales en formato FXML (`resources/cl/duoc/embotelladora/view`)

---

## 🛠️ Tecnologías Utilizadas.

* **Lenguaje:** Java (JDK 17+)
* **Interfaz Gráfica:** JavaFX + FXML
* **Base de Datos:** Oracle Cloud Autonomous Database (JDBC `ojdbc` + Wallet `TNS_ADMIN`)
* **Gestor de Dependencias:** Maven (`pom.xml`)
* **Control de Versiones:** Git / GitHub

---

## ⚙️ Requisitos y Ejecución.

1. Contar con **JDK 17** (o superior) y **Maven** configurados.
2. Descomprimir el **Wallet de Oracle Cloud** en una ruta local segura y verificar la ruta `TNS_ADMIN` en `OracleConnectionManager.java`. *(Los archivos del Wallet están excluidos en `.gitignore`)*.
3. Ejecutar el proyecto desde `App.java` o mediante Maven con `mvn clean javafx:run`.

---

## 📚 Documentación.

Para revisar el detalle de la arquitectura, pilares de POO, manejo de transacciones y guía de preguntas técnicas, visita la **[Wiki del repositorio](../../wiki)**.

---



