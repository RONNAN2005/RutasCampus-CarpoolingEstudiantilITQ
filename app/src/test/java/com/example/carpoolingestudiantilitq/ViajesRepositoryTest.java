package com.example.carpoolingestudiantilitq;

import static org.junit.Assert.assertNotNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.ViajesRepository;

import org.junit.Rule;
import org.junit.Test;

public class ViajesRepositoryTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    @Test
    public void testCrearViajeRepository() {
        ViajesRepository repository = ViajesRepository.getInstance();

        Viaje nuevo = new Viaje(
                "v_test_99",
                "cond_test",
                "Prof. Rodríguez",
                "Constituyentes",
                "ITQ Campus Centro",
                20.58, -100.37,
                20.59, -100.39,
                "07:00 AM",
                3,
                3
        );

        repository.crearViaje(nuevo);
        assertNotNull(repository.getViajesDisponiblesLiveData().getValue());
    }
}
