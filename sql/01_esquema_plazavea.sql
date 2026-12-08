CREATE DATABASE IF NOT EXISTS plazavea
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE plazavea;

-- Modelo físico del Avance 2. Nombres de tablas en minúsculas para portabilidad. Motor InnoDB y utf8mb4.

CREATE TABLE IF NOT EXISTS rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(40) NOT NULL,
  PRIMARY KEY (id_rol),
  UNIQUE KEY uq_rol_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS usuario (
  id_usuario BIGINT NOT NULL AUTO_INCREMENT,
  id_rol INT NOT NULL,
  nombres VARCHAR(120) NOT NULL,
  correo VARCHAR(150) NOT NULL,
  clave_hash VARCHAR(255) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id_usuario),
  UNIQUE KEY uq_usuario_correo (correo),
  KEY ix_usuario_rol (id_rol),
  CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol(id_rol)
    ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cliente (
  id_cliente BIGINT NOT NULL AUTO_INCREMENT,
  id_usuario BIGINT NOT NULL,
  telefono VARCHAR(20) NULL,
  PRIMARY KEY (id_cliente),
  UNIQUE KEY uq_cliente_usuario (id_usuario),
  CONSTRAINT fk_cliente_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS producto (
  id_producto BIGINT NOT NULL AUTO_INCREMENT,
  sku VARCHAR(40) NOT NULL,
  nombre VARCHAR(150) NOT NULL,
  precio DECIMAL(10,2) NOT NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  PRIMARY KEY (id_producto),
  UNIQUE KEY uq_producto_sku (sku),
  CONSTRAINT chk_producto_precio CHECK (precio >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pedido (
  id_pedido BIGINT NOT NULL AUTO_INCREMENT,
  codigo VARCHAR(30) NOT NULL,
  id_cliente BIGINT NOT NULL,
  fecha_registro DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  canal VARCHAR(30) NOT NULL,
  modalidad VARCHAR(20) NOT NULL,
  direccion_entrega VARCHAR(250) NULL,
  tienda_recojo VARCHAR(120) NULL,
  PRIMARY KEY (id_pedido),
  UNIQUE KEY uq_pedido_codigo (codigo),
  KEY ix_pedido_cliente (id_cliente),
  CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente(id_cliente)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_pedido_modalidad CHECK (modalidad IN ('DOMICILIO','RECOJO')),
  CONSTRAINT chk_pedido_destino CHECK (
    (modalidad = 'DOMICILIO' AND direccion_entrega IS NOT NULL AND tienda_recojo IS NULL)
    OR
    (modalidad = 'RECOJO' AND tienda_recojo IS NOT NULL AND direccion_entrega IS NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS detallepedido (
  id_detalle BIGINT NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT NOT NULL,
  id_producto BIGINT NOT NULL,
  cantidad INT NOT NULL,
  precio_unitario DECIMAL(10,2) NOT NULL,
  cantidad_preparada INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id_detalle),
  UNIQUE KEY uq_detalle_pedido_producto (id_pedido, id_producto),
  KEY ix_detalle_producto (id_producto),
  CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
  CONSTRAINT chk_detalle_precio CHECK (precio_unitario >= 0),
  CONSTRAINT chk_detalle_preparada CHECK (cantidad_preparada BETWEEN 0 AND cantidad)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS stock (
  id_stock BIGINT NOT NULL AUTO_INCREMENT,
  id_producto BIGINT NOT NULL,
  ubicacion VARCHAR(120) NOT NULL,
  cantidad_disponible INT NOT NULL,
  PRIMARY KEY (id_stock),
  UNIQUE KEY uq_stock_producto_ubicacion (id_producto, ubicacion),
  CONSTRAINT fk_stock_producto FOREIGN KEY (id_producto) REFERENCES producto(id_producto)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_stock_cantidad CHECK (cantidad_disponible >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS verificacionstock (
  id_verificacion BIGINT NOT NULL AUTO_INCREMENT,
  id_detalle BIGINT NOT NULL,
  id_stock BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  fecha DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  cantidad_disponible INT NOT NULL,
  resultado VARCHAR(15) NOT NULL,
  PRIMARY KEY (id_verificacion),
  KEY ix_verificacion_detalle (id_detalle),
  KEY ix_verificacion_stock (id_stock),
  KEY ix_verificacion_usuario (id_usuario),
  CONSTRAINT fk_verificacion_detalle FOREIGN KEY (id_detalle) REFERENCES detallepedido(id_detalle)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_verificacion_stock FOREIGN KEY (id_stock) REFERENCES stock(id_stock)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_verificacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_verificacion_cantidad CHECK (cantidad_disponible >= 0),
  CONSTRAINT chk_verificacion_resultado CHECK (resultado IN ('SUFICIENTE','PARCIAL','SIN_STOCK'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS historialestado (
  id_historial BIGINT NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  estado VARCHAR(30) NOT NULL,
  fecha DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  observacion VARCHAR(250) NULL,
  PRIMARY KEY (id_historial),
  KEY ix_historial_pedido_fecha (id_pedido, fecha, id_historial),
  KEY ix_historial_usuario (id_usuario),
  CONSTRAINT fk_historial_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_historial_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS preparacion (
  id_preparacion BIGINT NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  fecha_inicio DATETIME(6) NOT NULL,
  fecha_fin DATETIME(6) NULL,
  PRIMARY KEY (id_preparacion),
  UNIQUE KEY uq_preparacion_pedido (id_pedido),
  KEY ix_preparacion_usuario (id_usuario),
  CONSTRAINT fk_preparacion_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_preparacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_preparacion_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS entrega (
  id_entrega BIGINT NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT NOT NULL,
  id_transportista BIGINT NULL,
  id_responsable BIGINT NOT NULL,
  fecha_programada DATETIME(6) NOT NULL,
  fecha_resultado DATETIME(6) NULL,
  resultado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
  observacion VARCHAR(250) NULL,
  PRIMARY KEY (id_entrega),
  KEY ix_entrega_pedido (id_pedido),
  KEY ix_entrega_transportista (id_transportista),
  KEY ix_entrega_responsable (id_responsable),
  CONSTRAINT fk_entrega_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_entrega_transportista FOREIGN KEY (id_transportista) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_entrega_responsable FOREIGN KEY (id_responsable) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_entrega_resultado CHECK (resultado IN ('PENDIENTE','ENTREGADO','RECOGIDO','FALLIDO')),
  CONSTRAINT chk_entrega_fecha_resultado CHECK (
    (resultado = 'PENDIENTE' AND fecha_resultado IS NULL)
    OR (resultado <> 'PENDIENTE' AND fecha_resultado IS NOT NULL)
  )
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS reprogramacion (
  id_reprogramacion BIGINT NOT NULL AUTO_INCREMENT,
  id_entrega BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  fecha_registro DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  fecha_anterior DATETIME(6) NOT NULL,
  fecha_nueva DATETIME(6) NOT NULL,
  motivo VARCHAR(250) NOT NULL,
  PRIMARY KEY (id_reprogramacion),
  KEY ix_reprogramacion_entrega_fecha (id_entrega, fecha_registro),
  KEY ix_reprogramacion_usuario (id_usuario),
  CONSTRAINT fk_reprogramacion_entrega FOREIGN KEY (id_entrega) REFERENCES entrega(id_entrega)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_reprogramacion_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_reprogramacion_fecha CHECK (fecha_nueva > fecha_anterior)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS incidencia (
  id_incidencia BIGINT NOT NULL AUTO_INCREMENT,
  id_pedido BIGINT NOT NULL,
  id_usuario BIGINT NOT NULL,
  tipo VARCHAR(50) NOT NULL,
  descripcion TEXT NOT NULL,
  fecha DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  estado VARCHAR(20) NOT NULL DEFAULT 'ABIERTA',
  PRIMARY KEY (id_incidencia),
  KEY ix_incidencia_pedido_fecha (id_pedido, fecha),
  KEY ix_incidencia_usuario (id_usuario),
  CONSTRAINT fk_incidencia_pedido FOREIGN KEY (id_pedido) REFERENCES pedido(id_pedido)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT fk_incidencia_usuario FOREIGN KEY (id_usuario) REFERENCES usuario(id_usuario)
    ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT chk_incidencia_estado CHECK (estado IN ('ABIERTA','EN_ATENCION','CERRADA'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
