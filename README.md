# PlazaVea - Gestión y seguimiento de pedidos

Aplicación de escritorio Java Swing + JDBC + MySQL, organizada con DAO.

## Requisitos
- JDK 21
- MySQL 8.x con la base de datos `plazavea` creada usando `sql/01_esquema_plazavea.sql`
- Apache Maven 3.9 o superior

## Configuración
En CMD, desde esta carpeta, configura las variables de conexión:

```bat
set DB_USER=root
set DB_PASSWORD=TU_CLAVE_MYSQL
```

Opcionalmente configura `DB_URL` si tu servidor no usa `localhost:3306/plazavea`.

## Ejecutar

```bat
ejecutar.bat
```

El script detecta Maven desde `PATH`, `MAVEN_HOME` o la ubicación habitual de descarga de Maven 3.10.2.

## Operaciones disponibles
Los módulos de la interfaz permiten listar, crear, editar y eliminar registros. Los formularios se generan usando los metadatos de MySQL: las claves foráneas se muestran como listas de selección y los campos autoincrementales o con valores predeterminados se gestionan automáticamente. Las restricciones de integridad de MySQL se mantienen activas.

Algunos procesos de negocio tienen reglas adicionales en la base de datos. Por ejemplo, un pedido requiere un cliente previamente registrado; un cliente requiere un usuario; y los detalles requieren un pedido y un producto existentes. Si una operación viola una clave foránea, restricción CHECK o índice UNIQUE, la aplicación muestra el mensaje devuelto por MySQL.

## Notas
- No se incluye la contraseña de la base de datos en el proyecto.
- No se deben borrar tablas ni desactivar claves foráneas para evitar errores de integridad.
