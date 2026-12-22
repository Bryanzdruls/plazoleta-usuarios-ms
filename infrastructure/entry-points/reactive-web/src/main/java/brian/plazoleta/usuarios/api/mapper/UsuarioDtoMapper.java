package brian.plazoleta.usuarios.api.mapper;

import brian.plazoleta.usuarios.api.dto.CrearPropietarioRequest;
import brian.plazoleta.usuarios.api.dto.UsuarioResponse;
import brian.plazoleta.usuarios.model.usuario.Celular;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Usuario;

public final class UsuarioDtoMapper {

    private UsuarioDtoMapper() {
    }

    public static Usuario aDominio(CrearPropietarioRequest solicitud) {
        return Usuario.builder()
                .nombre(solicitud.nombre())
                .apellido(solicitud.apellido())
                .documentoIdentidad(new DocumentoIdentidad(solicitud.documentoIdentidad()))
                .celular(new Celular(solicitud.celular()))
                .fechaNacimiento(solicitud.fechaNacimiento())
                .correo(new Correo(solicitud.correo()))
                .clave(solicitud.clave())
                .build();
    }

    public static UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getDocumentoIdentidad().valor(),
                usuario.getCelular().valor(),
                usuario.getFechaNacimiento(),
                usuario.getCorreo().valor(),
                usuario.getRol().name());
    }
}
