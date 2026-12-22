package brian.plazoleta.usuarios.r2dbc.usuario;

import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;

public final class UsuarioEntityMapper {

    private UsuarioEntityMapper() {
    }

    public static UsuarioEntity aEntidad(Usuario usuario, Long idRol) {
        return UsuarioEntity.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .apellido(usuario.getApellido())
                .documentoIdentidad(usuario.getDocumentoIdentidad().valor())
                .celular(usuario.getCelular().valor())
                .fechaNacimiento(usuario.getFechaNacimiento())
                .correo(usuario.getCorreo().valor())
                .clave(usuario.getClave())
                .idRol(idRol)
                .build();
    }

    public static Usuario aDominio(UsuarioEntity entidad, Rol rol) {
        return Usuario.builder()
                .id(entidad.getId())
                .nombre(entidad.getNombre())
                .apellido(entidad.getApellido())
                .documentoIdentidad(new DocumentoIdentidad(entidad.getDocumentoIdentidad()))
                .celular(new Celular(entidad.getCelular()))
                .fechaNacimiento(entidad.getFechaNacimiento())
                .correo(new Correo(entidad.getCorreo()))
                .clave(entidad.getClave())
                .rol(rol)
                .build();
    }
}
