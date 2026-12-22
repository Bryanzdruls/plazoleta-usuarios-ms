package brian.plazoleta.usuarios.usecase.crearpropietario;

import brian.plazoleta.usuarios.model.exception.DatosInvalidosException;
import brian.plazoleta.usuarios.model.exception.UsuarioYaExisteException;
import brian.plazoleta.usuarios.model.usuario.Rol;
import brian.plazoleta.usuarios.model.usuario.Usuario;
import brian.plazoleta.usuarios.model.usuario.gateways.CifradorClave;
import brian.plazoleta.usuarios.model.usuario.gateways.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.time.LocalDate;
import java.time.Period;

@RequiredArgsConstructor
public class CrearPropietarioUseCase {

    private static final int EDAD_MINIMA = 18;

    private final UsuarioRepository usuarioRepository;
    private final CifradorClave cifradorClave;

    public Mono<Usuario> crear(Usuario usuario) {
        return Mono.fromCallable(() -> validar(usuario))
                .flatMap(this::validarDocumentoDisponible)
                .flatMap(this::validarCorreoDisponible)
                .flatMap(this::cifrarClaveYAsignarRol)
                .flatMap(usuarioRepository::guardar);
    }

    private Usuario validar(Usuario usuario) {
        if (usuario == null) {
            throw new DatosInvalidosException("Los datos del propietario son obligatorios");
        }
        exigirTexto(usuario.getNombre(), "El nombre es obligatorio");
        exigirTexto(usuario.getApellido(), "El apellido es obligatorio");
        exigirValor(usuario.getDocumentoIdentidad(), "El documento de identidad es obligatorio");
        exigirValor(usuario.getCelular(), "El celular es obligatorio");
        exigirValor(usuario.getFechaNacimiento(), "La fecha de nacimiento es obligatoria");
        exigirValor(usuario.getCorreo(), "El correo es obligatorio");
        exigirTexto(usuario.getClave(), "La clave es obligatoria");
        validarMayoriaDeEdad(usuario.getFechaNacimiento());
        return usuario;
    }

    private void exigirTexto(String valor, String mensaje) {
        if (valor == null || valor.isBlank()) {
            throw new DatosInvalidosException(mensaje);
        }
    }

    private void exigirValor(Object valor, String mensaje) {
        if (valor == null) {
            throw new DatosInvalidosException(mensaje);
        }
    }

    private void validarMayoriaDeEdad(LocalDate fechaNacimiento) {
        LocalDate hoy = LocalDate.now();
        if (fechaNacimiento.isAfter(hoy) || Period.between(fechaNacimiento, hoy).getYears() < EDAD_MINIMA) {
            throw new DatosInvalidosException("El propietario debe ser mayor de edad");
        }
    }

    private Mono<Usuario> validarDocumentoDisponible(Usuario usuario) {
        return usuarioRepository.existePorDocumento(usuario.getDocumentoIdentidad())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.error(new UsuarioYaExisteException("Ya existe un usuario con ese documento de identidad"))
                        : Mono.just(usuario));
    }

    private Mono<Usuario> validarCorreoDisponible(Usuario usuario) {
        return usuarioRepository.existePorCorreo(usuario.getCorreo())
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.error(new UsuarioYaExisteException("Ya existe un usuario con ese correo"))
                        : Mono.just(usuario));
    }

    private Mono<Usuario> cifrarClaveYAsignarRol(Usuario usuario) {
        return cifradorClave.cifrar(usuario.getClave())
                .map(claveCifrada -> usuario.toBuilder()
                        .id(null)
                        .clave(claveCifrada)
                        .rol(Rol.PROPIETARIO)
                        .build());
    }
}
