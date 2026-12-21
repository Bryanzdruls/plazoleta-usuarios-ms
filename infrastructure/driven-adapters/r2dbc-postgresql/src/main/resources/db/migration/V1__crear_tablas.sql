
CREATE TABLE roles (
    id          BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre      VARCHAR(30)  NOT NULL,
    descripcion VARCHAR(150),
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_nombre UNIQUE (nombre)
);
CREATE TABLE usuarios (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY,
    nombre              VARCHAR(80)  NOT NULL,
    apellido            VARCHAR(80)  NOT NULL,
    documento_identidad VARCHAR(20)  NOT NULL,
    celular             VARCHAR(13)  NOT NULL,
    fecha_nacimiento    DATE,
    correo              VARCHAR(150) NOT NULL,
    clave               VARCHAR(60)  NOT NULL,
    id_rol              BIGINT       NOT NULL,
    creado_en           TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_documento UNIQUE (documento_identidad),
    CONSTRAINT ck_usuarios_documento CHECK (documento_identidad ~ '^[0-9]+$'),
    CONSTRAINT ck_usuarios_celular CHECK (celular ~ '^\+?[0-9]+$'),
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (id_rol) REFERENCES roles (id)
);

CREATE UNIQUE INDEX uq_usuarios_correo ON usuarios (lower(correo));
