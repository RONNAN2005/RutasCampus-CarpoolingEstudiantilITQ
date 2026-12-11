package com.example.carpoolingestudiantilitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.carpoolingestudiantilitq.model.Solicitud;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.ViajesRepository;

import java.util.List;

public class PasajeroViewModel extends ViewModel {

    private final ViajesRepository viajesRepository;

    public PasajeroViewModel() {
        this.viajesRepository = ViajesRepository.getInstance();
    }

    public LiveData<List<Viaje>> getViajesDisponiblesLiveData() {
        return viajesRepository.getViajesDisponiblesLiveData();
    }

    public LiveData<List<Solicitud>> getMisSolicitudesLiveData(String pasajeroId) {
        return viajesRepository.getMisSolicitudesPasajeroLiveData(pasajeroId);
    }

    public LiveData<Viaje> getViajeSeleccionadoLiveData() {
        return viajesRepository.getViajeSeleccionadoLiveData();
    }

    public LiveData<String> getOperacionStatusLiveData() {
        return viajesRepository.getOperacionStatusLiveData();
    }

    public void seleccionarViaje(Viaje viaje) {
        viajesRepository.seleccionarViaje(viaje);
    }

    public void solicitarAsiento(String viajeId, String pasajeroId, String pasajeroNombre, String puntoAbordaje) {
        viajesRepository.solicitarAsiento(viajeId, pasajeroId, pasajeroNombre, puntoAbordaje);
    }
}
