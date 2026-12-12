package com.example.carpoolingestudiantilitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carpoolingestudiantilitq.model.Solicitud;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.Arrays;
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

    private ListenerRegistration viajeDetalleListener;
    private ListenerRegistration viajesDisponiblesListener;
    private ListenerRegistration solicitudesViajeListener;

    private ViajesRepository() {
    }

    public static synchronized ViajesRepository getInstance() {
        if (instance == null) {
            instance = new ViajesRepository();
        }
        return instance;
    }

    private FirebaseFirestore getDb() {
        return FirebaseFirestore.getInstance();
    }

    public LiveData<List<Viaje>> getViajesDisponiblesLiveData() {
        escucharViajesDisponiblesFirestore();
        return viajesDisponiblesLiveData;
    }

    public LiveData<List<Viaje>> getMisViajesConductorLiveData(String conductorId) {
        cargarMisViajesConductorFirestore(conductorId);
        return misViajesConductorLiveData;
    }

    public LiveData<List<Solicitud>> getMisSolicitudesPasajeroLiveData(String pasajeroId) {
        cargarMisSolicitudesPasajeroFirestore(pasajeroId);
        return misSolicitudesPasajeroLiveData;
    }

    public LiveData<List<Solicitud>> getSolicitudesDelViajeLiveData(String viajeId) {
        escucharSolicitudesDelViajeFirestore(viajeId);
        return solicitudesDelViajeLiveData;
    }

    public LiveData<Viaje> getViajeSeleccionadoLiveData() {
        return viajeSeleccionadoLiveData;
    }

    public LiveData<String> getOperacionStatusLiveData() {
        return operacionStatusLiveData;
    }

    public void limpiarEstadoOperacion(){
        operacionStatusLiveData.setValue(null);
    }

    public void seleccionarViaje(Viaje viaje) {
        viajeSeleccionadoLiveData.postValue(viaje);
    }

    /**
     * Escucha en tiempo real cualquier cambio de ubicación (latitudActual, longitudActual),
     * asientosDisponibles o estatus de un viaje específico en Firestore.
     */
    public LiveData<Viaje> escucharViajeEnTiempoReal(String viajeId) {
        if (viajeDetalleListener != null) {
            viajeDetalleListener.remove();
        }
        try {
            viajeDetalleListener = getDb().collection("viajes").document(viajeId)
                    .addSnapshotListener((snapshot, error) -> {
                        if (error != null) {
                            operacionStatusLiveData.postValue("Error de sincronización GPS: " + error.getMessage());
                            return;
                        }
                        if (snapshot != null && snapshot.exists()) {
                            Viaje viajeActualizado = snapshot.toObject(Viaje.class);
                            if (viajeActualizado != null) {
                                viajeSeleccionadoLiveData.postValue(viajeActualizado);
                            }
                        }
                    });
        } catch (Exception e) {
            operacionStatusLiveData.postValue("Firestore no inicializado: " + e.getMessage());
        }
        return viajeSeleccionadoLiveData;
    }

    public void crearViaje(Viaje nuevoViaje) {
        if (nuevoViaje.getId() == null || nuevoViaje.getId().isEmpty()) {
            nuevoViaje.setId("v_" + UUID.randomUUID().toString().substring(0, 8));
        }

        try {
            getDb().collection("viajes").document(nuevoViaje.getId())
                    .set(nuevoViaje)
                    .addOnSuccessListener(unused ->
                            operacionStatusLiveData.postValue("Viaje publicado en Firestore exitosamente."))
                    .addOnFailureListener(e ->
                            operacionStatusLiveData.postValue("Error al publicar viaje: " + e.getMessage()));
        } catch (Exception e) {
            operacionStatusLiveData.postValue("Error de conexión: " + e.getMessage());
        }
    }

    public void solicitarAsiento(String viajeId, String pasajeroId, String pasajeroNombre, String puntoAbordaje) {
        String idSol = "sol_" + UUID.randomUUID().toString().substring(0, 8);
        Solicitud solicitud = new Solicitud(idSol, viajeId, pasajeroId, pasajeroNombre, puntoAbordaje);

        try {
            getDb().collection("solicitudes").document(idSol)
                    .set(solicitud)
                    .addOnSuccessListener(unused ->
                            operacionStatusLiveData.postValue("Solicitud enviada al conductor."))
                    .addOnFailureListener(e ->
                            operacionStatusLiveData.postValue("Error al enviar solicitud: " + e.getMessage()));
        } catch (Exception e) {
            operacionStatusLiveData.postValue("Error de conexión: " + e.getMessage());
        }
    }

    public void responderSolicitud(String solicitudId, boolean aceptar) {
        String nuevoEstatus = aceptar ? "aceptada" : "rechazada";

        try {
            getDb().collection("solicitudes").document(solicitudId)
                    .get()
                    .addOnSuccessListener(doc -> {
                        if (doc.exists()) {
                            String viajeId = doc.getString("viajeId");
                            getDb().collection("solicitudes").document(solicitudId)
                                    .update("estatus", nuevoEstatus)
                                    .addOnSuccessListener(unused -> {
                                        operacionStatusLiveData.postValue(aceptar ? "Solicitud ACEPTADA" : "Solicitud RECHAZADA");
                                        if (aceptar && viajeId != null) {
                                            getDb().collection("viajes").document(viajeId)
                                                    .update("asientosDisponibles", FieldValue.increment(-1));
                                        }
                                    });
                        }
                    })
                    .addOnFailureListener(e ->
                            operacionStatusLiveData.postValue("Error al responder solicitud: " + e.getMessage()));
        } catch (Exception e) {
            operacionStatusLiveData.postValue("Error de conexión: " + e.getMessage());
        }
    }

    public void actualizarEstatusViaje(String viajeId, String nuevoEstatus) {
        try {
            getDb().collection("viajes").document(viajeId)
                    .update("estatus", nuevoEstatus)
                    .addOnSuccessListener(unused ->
                            operacionStatusLiveData.postValue("Estatus del viaje actualizado a: " + nuevoEstatus.toUpperCase()))
                    .addOnFailureListener(e ->
                            operacionStatusLiveData.postValue("Error al actualizar estatus: " + e.getMessage()));
        } catch (Exception e) {
            operacionStatusLiveData.postValue("Error de conexión: " + e.getMessage());
        }
    }

    public void actualizarUbicacionConductor(String viajeId, double lat, double lng) {
        try {
            Map<String, Object> updates = new HashMap<>();
            updates.put("latitudActual", lat);
            updates.put("longitudActual", lng);
            getDb().collection("viajes").document(viajeId).update(updates);
        } catch (Exception ignored) {
        }
    }

    private void escucharViajesDisponiblesFirestore() {
        if (viajesDisponiblesListener != null) {
            viajesDisponiblesListener.remove();
        }
        try {
            viajesDisponiblesListener = getDb().collection("viajes")
                    .whereIn("estatus", Arrays.asList("programado", "en_curso"))
                    .addSnapshotListener((querySnapshot, error) -> {
                        if (error != null || querySnapshot == null) return;
                        List<Viaje> viajes = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Viaje v = doc.toObject(Viaje.class);
                            if (v != null) {
                                viajes.add(v);
                            }
                        }
                        viajesDisponiblesLiveData.postValue(viajes);
                    });
        } catch (Exception ignored) {
        }
    }

    private void cargarMisViajesConductorFirestore(String conductorId) {
        try {
            getDb().collection("viajes")
                    .whereEqualTo("conductorId", conductorId)
                    .addSnapshotListener((querySnapshot, error) -> {
                        if (error != null || querySnapshot == null) return;
                        List<Viaje> misViajes = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Viaje v = doc.toObject(Viaje.class);
                            if (v != null) {
                                misViajes.add(v);
                            }
                        }
                        misViajesConductorLiveData.postValue(misViajes);
                    });
        } catch (Exception ignored) {
        }
    }

    private void cargarMisSolicitudesPasajeroFirestore(String pasajeroId) {
        try {
            getDb().collection("solicitudes")
                    .whereEqualTo("pasajeroId", pasajeroId)
                    .addSnapshotListener((querySnapshot, error) -> {
                        if (error != null || querySnapshot == null) return;
                        List<Solicitud> misSolicitudes = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Solicitud s = doc.toObject(Solicitud.class);
                            if (s != null) {
                                misSolicitudes.add(s);
                            }
                        }
                        misSolicitudesPasajeroLiveData.postValue(misSolicitudes);
                    });
        } catch (Exception ignored) {
        }
    }

    private void escucharSolicitudesDelViajeFirestore(String viajeId) {
        if (solicitudesViajeListener != null) {
            solicitudesViajeListener.remove();
        }
        try {
            solicitudesViajeListener = getDb().collection("solicitudes")
                    .whereEqualTo("viajeId", viajeId)
                    .addSnapshotListener((querySnapshot, error) -> {
                        if (error != null || querySnapshot == null) return;
                        List<Solicitud> solicitudesViaje = new ArrayList<>();
                        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                            Solicitud s = doc.toObject(Solicitud.class);
                            if (s != null) {
                                solicitudesViaje.add(s);
                            }
                        }
                        solicitudesDelViajeLiveData.postValue(solicitudesViaje);
                    });
        } catch (Exception ignored) {
        }
    }
}