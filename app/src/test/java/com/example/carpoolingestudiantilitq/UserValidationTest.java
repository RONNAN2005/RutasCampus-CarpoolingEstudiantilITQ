package com.example.carpoolingestudiantilitq;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.AuthRepository;

import org.junit.Test;

public class UserValidationTest {

    @Test
    public void testValidarCorreoInstitucionalITQ() {
        AuthRepository authRepository = AuthRepository.getInstance();

        // Valid institutional emails
        assertTrue(authRepository.validarCorreoITQ("carlos.mendoza@queretaro.tecnm.mx"));
        assertTrue(authRepository.validarCorreoITQ("21140922@queretaro.tecnm.mx"));
        assertTrue(authRepository.validarCorreoITQ("alumno@queretaro.tecnm.mx"));

        // Invalid non-ITQ emails
        assertFalse(authRepository.validarCorreoITQ("usuario@gmail.com"));
        assertFalse(authRepository.validarCorreoITQ("estudiante@outlook.com"));
        assertFalse(authRepository.validarCorreoITQ(null));
        assertFalse(authRepository.validarCorreoITQ(""));
    }

    @Test
    public void testUsuarioRolConductor() {
        Usuario uConductor = new Usuario("u1", "Juan", "juan@queretaro.tecnm.mx", "conductor", "4421112233", "Versa Azul", System.currentTimeMillis());
        Usuario uPasajero = new Usuario("u2", "Ana", "ana@queretaro.tecnm.mx", "pasajero", "4423334455", "", System.currentTimeMillis());
        Usuario uAmbos = new Usuario("u3", "Pedro", "pedro@queretaro.tecnm.mx", "ambos", "4425556677", "March Blanco", System.currentTimeMillis());

        assertTrue(uConductor.isConductor());
        assertFalse(uPasajero.isConductor());
        assertTrue(uAmbos.isConductor());
    }

    @Test
    public void testViajeAsientosDisponibles() {
        Viaje v = new Viaje("v1", "cond1", "Carlos", "Plaza del Parque", "ITQ Campus Centro", 20.61, -100.38, 20.59, -100.39, "07:30 AM", 4, 4);
        assertEquals(4, v.getAsientosDisponibles());

        v.setAsientosDisponibles(v.getAsientosDisponibles() - 1);
        assertEquals(3, v.getAsientosDisponibles());
    }
}
