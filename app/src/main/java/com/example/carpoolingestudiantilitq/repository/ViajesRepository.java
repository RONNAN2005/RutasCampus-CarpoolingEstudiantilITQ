package com.example.carpoolingestudiantilitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carpoolingestudiantilitq.model.Solicitud;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ViajesRepository {

    private static ViajesRepository instance;

    private final MutableLiveData<List<Viaje>> viajesDisponiblesLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Viaje>> misViajesConductorLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Solicitud>> misSolicitudesPasajeroLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Solicitud>> solicitudesDelViajeLiveData = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Viaje> viajeSeleccionadoLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> operacionStatusLiveData = new MutableLiveData<>();

    // In-memory storage cache & mock fallback
    private final Map<String, Viaje> mockViajesMap = new HashMap<>();
    private final Map<String, Solicitud> mockSolicitudesMap = new HashMap<>();

    private ViajesRepository() {
        seedMockData();
    }

    public static synchronized ViajesRepository getInstance() {
        if (instance == null) {
            instance = new ViajesRepository();
        }
        return instance;
    }

    private void seedMockData() {
        Viaje v1 = new Viaje(
                "viaje_1",
                "user_conductor_1",
                "Carlos Mendoza",
                "Plaza del Parque, Qro.",
                "ITQ Campus Centro",
                20.6135, -100.3846,
                20.5931, -100.3924,
                "07:30 AM",
                4,
                3
        );

        Viaje v2 = new Viaje(
                "viaje_2",
                "user_conductor_1",
                "Carlos Mendoza",
                "Juriquilla Santa Fe",
                "ITQ Campus Norte",
                20.6978, -100.4431,
                20.6554, -100.4042,
                "08:15 AM",
                3,
                2
        );

        Viaje v3 = new Viaje(
                "viaje_3",
                "user_conductor_2",
                "Mariana Ríos",
                "El Pueblito (Corregidora)",
                "ITQ Campus Centro",
                20.5348, -100.4412,
                20.5931, -100.3924,
                "07:15 AM",
                4,
                4
        );

        mockViajesMap.put(v1.getId(), v1);
        mockViajesMap.put(v2.getId(), v2);
        mockViajesMap.put(v3.getId(), v3);

        Solicitud s1 = new Solicitud(
                "sol_1",
                "viaje_1",
                "user_pasajero_1",
                "Ana Sofía Torres",
                "Frente a HEB Bernardo Quintana"
        );
        mockSolicitudesMap.put(s1.getId(), s1);

        actualizarListasLocales();
    }

    private void actualizarListasLocales() {
        List<Viaje> disponibles = new ArrayList<>();
        for (Viaje v : mockViajesMap.values()) {
            if ("programado".equals(v.getEstatus()) || "en_curso".equals(v.getEstatus())) {
                disponibles.add(v);
            }
        }
        viajesDisponiblesLiveData.postValue(disponibles);
    }

    public LiveData<List<Viaje>> getViajesDisponiblesLiveData() {
        cargarViajesDisponiblesFirestore();
        return viajesDisponiblesLiveData;
    }

    public LiveData<List<Viaje>> getMisViajesConductorLiveData(String conductorId) {
        cargarMisViajesConductor(conductorId);
        return misViajesConductorLiveData;
    }

    public LiveData<List<Solicitud>> getMisSolicitudesPasajeroLiveData(String pasajeroId) {
        cargarMisSolicitudesPasajero(pasajeroId);
        return misSolicitudesPasajeroLiveData;
    }

    public LiveData<List<Solicitud>> getSolicitudesDelViajeLiveData(String viajeId) {
        cargarSolicitudesDelViaje(viajeId);
        return solicitudesDelViajeLiveData;
    }

    public LiveData<Viaje> getViajeSeleccionadoLiveData() {
        return viajeSeleccionadoLiveData;
    }

    public LiveData<String> getOperacionStatusLiveData() {
        return operacionStatusLiveData;
    }

    public void seleccionarViaje(Viaje viaje) {
        viajeSeleccionadoLiveData.postValue(viaje);
    }

    public void crearViaje(Viaje nuevoViaje) {
        if (nuevoViaje.getId() == null || nuevoViaje.getId().isEmpty()) {
            nuevoViaje.setId("v_" + UUID.randomUUID().toString().substring(0, 8));
        }

        mockViajesMap.put(nuevoViaje.getId(), nuevoViaje);
        actualizarListasLocales();
        operacionStatusLiveData.postValue("Viaje publicado exitosamente.");

        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("viajes").document(nuevoViaje.getId()).set(nuevoViaje);
        } catch (Exception ignored) {}
    }

    public void solicitarAsiento(String viajeId, String pasajeroId, String pasajeroNombre, String puntoAbordaje) {
        String idSol = "sol_" + UUID.randomUUID().toString().substring(0, 8);
        Solicitud solicitud = new Solicitud(idSol, viajeId, pasajeroId, pasajeroNombre, puntoAbordaje);

        mockSolicitudesMap.put(idSol, solicitud);
        operacionStatusLiveData.postValue("Solicitud enviada al conductor.");

        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("solicitudes").document(idSol).set(solicitud);
        } catch (Exception ignored) {}

        cargarSolicitudesDelViaje(viajeId);
        cargarMisSolicitudesPasajero(pasajeroId);
    }

    public void responderSolicitud(String solicitudId, boolean aceptar) {
        Solicitud sol = mockSolicitudesMap.get(solicitudId);
        if (sol != null) {
            String nuevoEstatus = aceptar ? "aceptada" : "rechazada";
            sol.setEstatus(nuevoEstatus);

            if (aceptar) {
                Viaje v = mockViajesMap.get(sol.getViajeId());
                if (v != null && v.getAsientosDisponibles() > 0) {
                    v.setAsientosDisponibles(v.getAsientosDisponibles() - 1);
                }
            }

            operacionStatusLiveData.postValue(aceptar ? "Solicitud ACEPTADA" : "Solicitud RECHAZADA");
            actualizarListasLocales();
            cargarSolicitudesDelViaje(sol.getViajeId());

            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("solicitudes").document(solicitudId).update("estatus", nuevoEstatus);
                if (aceptar) {
                    Viaje v = mockViajesMap.get(sol.getViajeId());
                    if (v != null) {
                        db.collection("viajes").document(v.getId()).update("asientosDisponibles", v.getAsientosDisponibles());
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    public void actualizarEstatusViaje(String viajeId, String nuevoEstatus) {
        Viaje v = mockViajesMap.get(viajeId);
        if (v != null) {
            v.setEstatus(nuevoEstatus);
            viajeSeleccionadoLiveData.postValue(v);
            actualizarListasLocales();
            operacionStatusLiveData.postValue("Estatus del viaje actualizado a: " + nuevoEstatus.toUpperCase());

            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                db.collection("viajes").document(viajeId).update("estatus", nuevoEstatus);
            } catch (Exception ignored) {}
        }
    }

    public void actualizarUbicacionConductor(String viajeId, double lat, double lng) {
        Viaje v = mockViajesMap.get(viajeId);
        if (v != null) {
            v.setLatitudActual(lat);
            v.setLongitudActual(lng);
            viajeSeleccionadoLiveData.postValue(v);

            try {
                FirebaseFirestore db = FirebaseFirestore.getInstance();
                Map<String, Object> updates = new HashMap<>();
                updates.put("latitudActual", lat);
                updates.put("longitudActual", lng);
                db.collection("viajes").document(viajeId).update(updates);
            } catch (Exception ignored) {}
        }
    }

    private void cargarViajesDisponiblesFirestore() {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("viajes")
                    .whereIn("estatus", List.of("programado", "en_curso"))
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (querySnapshot != null && !querySnapshot.isEmpty()) {
                            List<Viaje> viajes = new ArrayList<>();
                            for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                                Viaje v = doc.toObject(Viaje.class);
                                if (v != null) {
                                    viajes.add(v);
                                    mockViajesMap.put(v.getId(), v);
                                }
                            }
                            viajesDisponiblesLiveData.postValue(viajes);
                        }
                    });
        } catch (Exception e) {
            actualizarListasLocales();
        }
    }

    private void cargarMisViajesConductor(String conductorId) {
        List<Viaje> misViajes = new ArrayList<>();
        for (Viaje v : mockViajesMap.values()) {
            if (v.getConductorId() != null && v.getConductorId().equals(conductorId)) {
                misViajes.add(v);
            }
        }
        misViajesConductorLiveData.postValue(misViajes);
    }

    private void cargarMisSolicitudesPasajero(String pasajeroId) {
        List<Solicitud> misSolicitudes = new ArrayList<>();
        for (Solicitud s : mockSolicitudesMap.values()) {
            if (s.getPasajeroId() != null && s.getPasajeroId().equals(pasajeroId)) {
                misSolicitudes.add(s);
            }
        }
        misSolicitudesPasajeroLiveData.postValue(misSolicitudes);
    }

    private void cargarSolicitudesDelViaje(String viajeId) {
        List<Solicitud> solicitudesViaje = new ArrayList<>();
        for (Solicitud s : mockSolicitudesMap.values()) {
            if (s.getViajeId() != null && s.getViajeId().equals(viajeId)) {
                solicitudesViaje.add(s);
            }
        }
        solicitudesDelViajeLiveData.postValue(solicitudesViaje);
    }
}
