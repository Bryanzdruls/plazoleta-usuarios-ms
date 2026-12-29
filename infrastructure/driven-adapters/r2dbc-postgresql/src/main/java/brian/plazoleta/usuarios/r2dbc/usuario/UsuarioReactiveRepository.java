package brian.plazoleta.usuarios.r2dbc.usuario;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UsuarioReactiveRepository extends ReactiveCrudRepository<UsuarioEntity, Long> {

    @Query("SELECT EXISTS (SELECT 1 FROM usuarios WHERE documento_identidad = :documento)")
    Mono<Boolean> existeDocumento(@Param("documento") String documento);

    @Query("SELECT EXISTS (SELECT 1 FROM usuarios WHERE lower(correo) = :correo)")
    Mono<Boolean> existeCorreo(@Param("correo") String correo);

    @Query("SELECT * FROM usuarios WHERE lower(correo) = :correo")
    Mono<UsuarioEntity> buscarPorCorreo(@Param("correo") String correo);

    @Query("SELECT id FROM roles WHERE nombre = :nombre")
    Mono<Long> buscarIdRolPorNombre(@Param("nombre") String nombre);

    @Query("SELECT nombre FROM roles WHERE id = :id")
    Mono<String> buscarNombreRolPorId(@Param("id") Long id);
}
