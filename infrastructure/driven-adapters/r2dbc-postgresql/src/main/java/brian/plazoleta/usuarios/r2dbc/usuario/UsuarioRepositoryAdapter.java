package brian.plazoleta.usuarios.r2dbc.usuario;

import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import brian.plazoleta.usuarios.model.usuario.Correo;
import brian.plazoleta.usuarios.model.usuario.DocumentoIdentidad;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private static final String RESTRICCION_CORREO = "uq_usuarios_correo";
    private static final String RESTRICCION_DOCUMENTO = "uq_usuarios_documento";

    private final UsuarioReactiveRepository repository;

    @Override
    public Mono<Usuario> guardar(Usuario usuario) {
        return repository.buscarIdRolPorNombre(usuario.getRol().name())
                .switchIfEmpty(Mono.error(() ->
                        new IllegalStateException("El rol " + usuario.getRol() + " no está registrado")))
                .map(idRol -> UsuarioEntityMapper.aEntidad(usuario, idRol))
                .flatMap(repository::save)
                .map(entidad -> UsuarioEntityMapper.aDominio(entidad, usuario.getRol()))
                .onErrorMap(DuplicateKeyException.class, this::aUsuarioYaExiste);
    }

    @Override
    public Mono<Usuario> buscarPorId(Long id) {
        return repository.findById(id)
                .flatMap(this::aDominioConRol);
    }

    @Override
    public Mono<Usuario> buscarPorCorreo(Correo correo) {
        return repository.buscarPorCorreo(correo.valor())
                .flatMap(this::aDominioConRol);
    }

    private Mono<Usuario> aDominioConRol(UsuarioEntity entidad) {
        return repository.buscarNombreRolPorId(entidad.getIdRol())
                .map(nombreRol -> UsuarioEntityMapper.aDominio(entidad, Rol.valueOf(nombreRol)));
    }

    @Override
    public Mono<Boolean> existePorDocumento(DocumentoIdentidad documentoIdentidad) {
        return repository.existeDocumento(documentoIdentidad.valor());
    }

    @Override
    public Mono<Boolean> existePorCorreo(Correo correo) {
        return repository.existeCorreo(correo.valor());
    }

    private UsuarioYaExisteException aUsuarioYaExiste(DuplicateKeyException error) {
        String detalle = String.valueOf(NestedExceptionUtils.getMostSpecificCause(error).getMessage());
        if (detalle.contains(RESTRICCION_CORREO)) {
            return new UsuarioYaExisteException("Ya existe un usuario con ese correo");
        }
        if (detalle.contains(RESTRICCION_DOCUMENTO)) {
            return new UsuarioYaExisteException("Ya existe un usuario con ese documento de identidad");
        }
        return new UsuarioYaExisteException("Ya existe un usuario con esos datos");
    }
}
