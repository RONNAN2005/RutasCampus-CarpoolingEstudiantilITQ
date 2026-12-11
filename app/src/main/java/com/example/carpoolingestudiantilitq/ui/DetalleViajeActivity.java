package com.example.carpoolingestudiantilitq.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.adapter.SolicitudesAdapter;
import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.service.NotificationHelper;
import com.example.carpoolingestudiantilitq.viewmodel.ConductorViewModel;
import com.example.carpoolingestudiantilitq.viewmodel.PasajeroViewModel;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

public class DetalleViajeActivity extends AppCompatActivity implements OnMapReadyCallback, SolicitudesAdapter.OnSolicitudAccionListener {

    private PasajeroViewModel pasajeroViewModel;
    private ConductorViewModel conductorViewModel;

    private Viaje viaje;
    private Usuario currentUser;

    private MapView mapView;
    private GoogleMap googleMap;
    private Marker markerAuto;

    private TextView tvRutaTitulo, tvConductorNombre, tvHoraSalidaDetalle, tvAsientosDetalle, tvEstatusViaje, tvHeaderSolicitudes;
    private EditText etPuntoAbordaje;
    private MaterialButton btnSolicitarAsiento, btnIniciarViaje, btnSimularGps, btnFinalizarViaje;
    private MaterialCardView cardAccionPasajero, cardControlesConductor;
    private RecyclerView rvSolicitudes;
    private SolicitudesAdapter solicitudesAdapter;

    private Handler gpsSimulationHandler = new Handler(Looper.getMainLooper());
    private Runnable gpsRunnable;
    private double simLat, simLng;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_viaje);

        if (getIntent().hasExtra("viaje")) {
            viaje = (Viaje) getIntent().getSerializableExtra("viaje");
        }
        if (getIntent().hasExtra("user")) {
            currentUser = (Usuario) getIntent().getSerializableExtra("user");
        }

        pasajeroViewModel = new ViewModelProvider(this).get(PasajeroViewModel.class);
        conductorViewModel = new ViewModelProvider(this).get(ConductorViewModel.class);

        initViews(savedInstanceState);
        setupRecyclerView();
        updateUiData();
        setupObservers();
        setupListeners();
    }

    private void initViews(Bundle savedInstanceState) {
        mapView = findViewById(R.id.mapView);
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        tvRutaTitulo = findViewById(R.id.tvRutaTitulo);
        tvConductorNombre = findViewById(R.id.tvConductorNombre);
        tvHoraSalidaDetalle = findViewById(R.id.tvHoraSalidaDetalle);
        tvAsientosDetalle = findViewById(R.id.tvAsientosDetalle);
        tvEstatusViaje = findViewById(R.id.tvEstatusViaje);
        tvHeaderSolicitudes = findViewById(R.id.tvHeaderSolicitudes);

        etPuntoAbordaje = findViewById(R.id.etPuntoAbordaje);
        btnSolicitarAsiento = findViewById(R.id.btnSolicitarAsiento);
        btnIniciarViaje = findViewById(R.id.btnIniciarViaje);
        btnSimularGps = findViewById(R.id.btnSimularGps);
        btnFinalizarViaje = findViewById(R.id.btnFinalizarViaje);

        cardAccionPasajero = findViewById(R.id.cardAccionPasajero);
        cardControlesConductor = findViewById(R.id.cardControlesConductor);
        rvSolicitudes = findViewById(R.id.rvSolicitudes);
    }

    private void setupRecyclerView() {
        solicitudesAdapter = new SolicitudesAdapter(this);
        rvSolicitudes.setLayoutManager(new LinearLayoutManager(this));
        rvSolicitudes.setAdapter(solicitudesAdapter);
    }

    private void updateUiData() {
        if (viaje == null) return;

        tvRutaTitulo.setText(viaje.getOrigenNombre() + " ➔ " + viaje.getDestinoNombre());
        tvConductorNombre.setText("Conductor: " + viaje.getConductorNombre());
        tvHoraSalidaDetalle.setText("Hora de Salida: " + viaje.getHoraSalida());
        tvAsientosDetalle.setText("Asientos Disponibles: " + viaje.getAsientosDisponibles() + " / " + viaje.getAsientosTotales());
        tvEstatusViaje.setText("Estatus: " + viaje.getEstatus().toUpperCase());

        boolean isDriver = currentUser != null && currentUser.getUid().equals(viaje.getConductorId());
        if (isDriver) {
            cardControlesConductor.setVisibility(View.VISIBLE);
            cardAccionPasajero.setVisibility(View.GONE);
            tvHeaderSolicitudes.setVisibility(View.VISIBLE);
            rvSolicitudes.setVisibility(View.VISIBLE);
        } else {
            cardControlesConductor.setVisibility(View.GONE);
            cardAccionPasajero.setVisibility(View.VISIBLE);
            tvHeaderSolicitudes.setVisibility(View.GONE);
            rvSolicitudes.setVisibility(View.GONE);
        }
    }

    private void setupObservers() {
        pasajeroViewModel.getOperacionStatusLiveData().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                NotificationHelper.mostrarNotificacion(this, "Ruta Campus ITQ", msg);
            }
        });

        conductorViewModel.getOperacionStatusLiveData().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                NotificationHelper.mostrarNotificacion(this, "Ruta Campus ITQ - Conductor", msg);
            }
        });

        if (viaje != null) {
            conductorViewModel.getSolicitudesDelViajeLiveData(viaje.getId()).observe(this, solicitudes -> {
                solicitudesAdapter.setSolicitudes(solicitudes);
            });
        }
    }

    private void setupListeners() {
        btnSolicitarAsiento.setOnClickListener(v -> {
            if (viaje == null) return;

            String punto = etPuntoAbordaje.getText() != null ? etPuntoAbordaje.getText().toString().trim() : "";
            if (punto.isEmpty()) {
                Toast.makeText(this, "Por favor ingresa tu punto de abordaje.", Toast.LENGTH_SHORT).show();
                return;
            }

            String pasId = currentUser != null ? currentUser.getUid() : "user_pasajero_1";
            String pasNombre = currentUser != null ? currentUser.getNombre() : "Pasajero ITQ";

            pasajeroViewModel.solicitarAsiento(viaje.getId(), pasId, pasNombre, punto);
        });

        btnIniciarViaje.setOnClickListener(v -> {
            if (viaje != null) {
                conductorViewModel.iniciarViaje(viaje.getId());
                viaje.setEstatus("en_curso");
                tvEstatusViaje.setText("Estatus: EN_CURSO");
                Toast.makeText(this, "¡Trayecto iniciado hacia el ITQ!", Toast.LENGTH_SHORT).show();
            }
        });

        btnSimularGps.setOnClickListener(v -> {
            iniciarSimulacionGps();
        });

        btnFinalizarViaje.setOnClickListener(v -> {
            if (viaje != null) {
                detenerSimulacionGps();
                conductorViewModel.finalizarViaje(viaje.getId());
                viaje.setEstatus("completado");
                tvEstatusViaje.setText("Estatus: COMPLETADO");
                Toast.makeText(this, "Llegada al Campus ITQ confirmada. Trayecto completado.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void iniciarSimulacionGps() {
        if (viaje == null) return;

        simLat = viaje.getOrigenLat();
        simLng = viaje.getOrigenLng();
        final double destLat = viaje.getDestinoLat();
        final double destLng = viaje.getDestinoLng();

        Toast.makeText(this, "Simulando avance GPS del vehículo en vivo...", Toast.LENGTH_SHORT).show();

        gpsRunnable = new Runnable() {
            @Override
            public void run() {
                // Move 10% closer to destination every 2 seconds
                simLat += (destLat - simLat) * 0.15;
                simLng += (destLng - simLng) * 0.15;

                viaje.setLatitudActual(simLat);
                viaje.setLongitudActual(simLng);

                conductorViewModel.actualizarUbicacionConductor(viaje.getId(), simLat, simLng);

                if (googleMap != null) {
                    LatLng currentPos = new LatLng(simLat, simLng);
                    if (markerAuto != null) {
                        markerAuto.setPosition(currentPos);
                    } else {
                        markerAuto = googleMap.addMarker(new MarkerOptions()
                                .position(currentPos)
                                .title("Vehículo ITQ (" + viaje.getConductorNombre() + ")")
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
                    }
                    googleMap.animateCamera(CameraUpdateFactory.newLatLng(currentPos));
                }

                if (Math.abs(simLat - destLat) > 0.0005) {
                    gpsSimulationHandler.postDelayed(this, 2000);
                } else {
                    Toast.makeText(DetalleViajeActivity.this, "¡El vehículo ha llegado al Campus ITQ!", Toast.LENGTH_LONG).show();
                    NotificationHelper.mostrarNotificacion(DetalleViajeActivity.this, "Ruta Campus ITQ", "El conductor " + viaje.getConductorNombre() + " ha llegado al Campus ITQ.");
                }
            }
        };

        gpsSimulationHandler.post(gpsRunnable);
    }

    private void detenerSimulacionGps() {
        if (gpsRunnable != null) {
            gpsSimulationHandler.removeCallbacks(gpsRunnable);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap map) {
        this.googleMap = map;

        if (viaje != null) {
            LatLng origen = new LatLng(viaje.getOrigenLat(), viaje.getOrigenLng());
            LatLng destino = new LatLng(viaje.getDestinoLat(), viaje.getDestinoLng());

            googleMap.addMarker(new MarkerOptions()
                    .position(origen)
                    .title("Origen: " + viaje.getOrigenNombre())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

            googleMap.addMarker(new MarkerOptions()
                    .position(destino)
                    .title("Destino: " + viaje.getDestinoNombre())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

            LatLng actual = new LatLng(viaje.getLatitudActual(), viaje.getLongitudActual());
            markerAuto = googleMap.addMarker(new MarkerOptions()
                    .position(actual)
                    .title("Vehículo: " + viaje.getConductorNombre())
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(actual, 13f));
        }
    }

    @Override
    public void onResponder(String solicitudId, boolean aceptar) {
        conductorViewModel.responderSolicitud(solicitudId, aceptar);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        detenerSimulacionGps();
        if (mapView != null) mapView.onDestroy();
        super.onDestroy();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }
}
