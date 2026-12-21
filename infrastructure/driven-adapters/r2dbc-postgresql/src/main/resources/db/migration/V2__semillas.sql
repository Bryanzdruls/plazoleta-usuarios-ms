INSERT INTO roles (nombre, descripcion) VALUES ('ADMINISTRADOR','Administra la plazoleta: crea propietarios y restaurantes'),
                                               ('PROPIETARIO', 'Dueño de un restaurante: gestiona platos y empleados'),
                                               ('EMPLEADO', 'Trabaja en un restaurante: atiende los pedidos'),
                                               ('CLIENTE', 'Consulta restaurantes y realiza pedidos');

INSERT INTO usuarios (nombre, apellido, documento_identidad, celular,
                      fecha_nacimiento, correo, clave, id_rol)
VALUES (
           'Admin',
           'Plazoleta',
           '1000000001',
           '+573000000001',
           DATE '1990-01-01',
           'admin@plazoleta.com',
           '$2y$10$QuZWidLQD579SHSSF61cyeIVNz7NOgW8ne08LWV9hRMeqDe2zxaai',
           (SELECT id FROM roles WHERE nombre = 'ADMINISTRADOR')
       );