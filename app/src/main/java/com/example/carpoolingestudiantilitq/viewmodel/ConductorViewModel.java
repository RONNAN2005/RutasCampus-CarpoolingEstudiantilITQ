package com.example.carpoolingestudiantilitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.carpoolingestudiantilitq.model.Solicitud;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.ViajesRepository;

import java.util.List;

public class ConductorViewModel extends ViewModel {

    private final ViajesRepository viajesRepository;

    public ConductorViewModel() {
        this.viajesRepository = ViajesRepository.getInstance();
    }

    public LiveData<List<Viaje>> getMisViajesLiveData(String conductorId) {
        return viajesRepository.getMisViajesConductorLiveData(conductorId);
    }

    public LiveData<List<Solicitud>> getSolicitudesDelViajeLiveData(String viajeId) {
        return viajesRepository.getSolicitudesDelViajeLiveData(viajeId);
    }

    public LiveData<String> getOperacionStatusLiveData() {
        return viajesRepository.getOperacionStatusLiveData();
    }

    public void crearViaje(Viaje viaje) {
        viajesRepository.crearViaje(viaje);
    }

    public void responderSolicitud(String solicitudId, boolean aceptar) {
        viajesRepository.responderSolicitud(solicitudId, aceptar);
    }

    public void iniciarViaje(String viajeId) {
        viajesRepository.actualizarEstatusViaje(viajeId, "en_curso");
    }

    public void finalizarViaje(String viajeId) {
        viajesRepository.actualizarEstatusViaje(viajeId, "completado");
    }

    public void cancelarViaje(String viajeId) {
        viajesRepository.actualizarEstatusViaje(viajeId, "cancelado");
    }

    public void actualizarUbicacionConductor(String viajeId, double lat, double lng) {
        viajesRepository.actualizarUbicacionConductor(viajeId, lat, lng);
    }
}
