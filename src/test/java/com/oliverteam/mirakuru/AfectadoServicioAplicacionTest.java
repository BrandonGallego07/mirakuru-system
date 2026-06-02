package com.oliverteam.mirakuru;

import com.oliverteam.mirakuru.application.dto.AfectadoRespuesta;
import com.oliverteam.mirakuru.application.dto.RegistrarAfectadoComando;
import com.oliverteam.mirakuru.application.usecases.AfectadoServicioAplicacion;
import com.oliverteam.mirakuru.domain.exceptions.AfectadoNoEncontradoException;
import com.oliverteam.mirakuru.domain.model.Afectado;
import com.oliverteam.mirakuru.domain.ports.AfectadoRepositorioPuerto;
import com.oliverteam.mirakuru.domain.valueobjects.NivelRiesgo;
import com.oliverteam.mirakuru.domain.valueobjects.Ubicacion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios del servicio de aplicación.
 *
 * Se usa Mockito para simular el repositorio (puerto), demostrando que
 * el servicio de aplicación puede testearse SIN base de datos real.
 * Esto es uno de los grandes beneficios de la Arquitectura Hexagonal.
 *
 * Principio aplicado: el servicio depende de la interfaz (puerto),
 * entonces en test podemos inyectar un mock sin cambiar nada del código de producción.
 */
@ExtendWith(MockitoExtension.class)
class AfectadoServicioAplicacionTest {

    @Mock
    private AfectadoRepositorioPuerto repositorio;

    private AfectadoServicioAplicacion servicio;

    @BeforeEach
    void setUp() {
        servicio = new AfectadoServicioAplicacion(repositorio);
    }

    @Test
    @DisplayName("Registrar un afectado válido debe retornar la respuesta con ID y estado ACTIVO")
    void registrarAfectado_valido_retornaRespuesta() {
        // Arrange
        RegistrarAfectadoComando comando = new RegistrarAfectadoComando(
                "John Doe", "El Bruto", 35, "ALTO",
                "Glades", "Star City", 40.71, -74.00,
                "Hombre corpulento, ojos rojos, cicatrices faciales", 2
        );

        // Simulamos que el repositorio retorna lo que guardamos
        when(repositorio.guardar(any(Afectado.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        AfectadoRespuesta respuesta = servicio.registrarAfectado(comando);

        // Assert
        assertNotNull(respuesta.id());
        assertEquals("John Doe", respuesta.nombre());
        assertEquals("ACTIVO", respuesta.estado());
        assertEquals("ALTO", respuesta.nivelRiesgo());
        assertTrue(respuesta.esPrioritario()); // ALTO + ACTIVO = prioritario
        verify(repositorio, times(1)).guardar(any(Afectado.class));
    }

    @Test
    @DisplayName("Consultar afectado inexistente debe lanzar AfectadoNoEncontradoException")
    void consultarAfectado_noExiste_lanzaExcepcion() {
        // Arrange
        String idInexistente = "id-que-no-existe";
        when(repositorio.buscarPorId(any())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(AfectadoNoEncontradoException.class,
                () -> servicio.consultarAfectado(idInexistente));
    }

    @Test
    @DisplayName("Consultar todos cuando no hay afectados debe retornar lista vacía")
    void consultarTodos_sinDatos_retornaListaVacia() {
        // Arrange
        when(repositorio.buscarTodos()).thenReturn(List.of());

        // Act
        var resultado = servicio.consultarTodos();

        // Assert
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("Nivel de riesgo inválido debe lanzar IllegalArgumentException")
    void registrarAfectado_nivelRiesgoInvalido_lanzaExcepcion() {
        // Arrange
        RegistrarAfectadoComando comando = new RegistrarAfectadoComando(
                "Test", null, 30, "ULTRA_MEGA_ALTO",
                "Sector A", "Ciudad B", 0.0, 0.0, null, 1
        );

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> servicio.registrarAfectado(comando));
    }

    @Test
    @DisplayName("Un afectado con nivel CRITICO debe ser prioritario")
    void afectado_nivelCritico_esPrioritario() {
        // Arrange: creamos directamente desde el dominio para testear la regla de negocio
        Afectado afectadoCritico = Afectado.registrar(
                "Slade Wilson Clone", "Deathstroke Jr", 40,
                NivelRiesgo.CRITICO,
                new Ubicacion("Puerto Industrial", "Star City", 34.05, -118.24),
                "Igual que el original, aún más inestable", 3
        );

        // Assert
        assertTrue(afectadoCritico.esPrioritario());
        assertEquals(NivelRiesgo.CRITICO, afectadoCritico.getNivelRiesgo());
    }

    @Test
    @DisplayName("Escalar riesgo a un nivel menor debe lanzar excepción de dominio")
    void escalarRiesgo_aNivelMenor_lanzaExcepcion() {
        // Arrange
        Afectado afectado = Afectado.registrar(
                "Test", null, 25, NivelRiesgo.ALTO,
                new Ubicacion("Sector X", "City", 0.0, 0.0),
                "descripcion", 2
        );

        // Act & Assert - regla de negocio: no se puede bajar el nivel con escalarRiesgo
        assertThrows(com.oliverteam.mirakuru.domain.exceptions.AfectadoException.class,
                () -> afectado.escalarRiesgo(NivelRiesgo.BAJO));
    }
}
