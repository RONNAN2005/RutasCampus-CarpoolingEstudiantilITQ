package com.example.carpoolingestudiantilitq.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.adapter.SolicitudesAdapter;
import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.model.Viaje;
import com.example.carpoolingestudiantilitq.repository.ViajesRepository;
import com.example.carpoolingestudiantilitq.service.NotificationHelper;
import com.example.carpoolingestudiantilitq.viewmodel.ConductorViewModel;
import com.example.carpoolingestudiantilitq.viewmodel.PasajeroViewModel;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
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

    // GPS Nativo en tiempo real
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private boolean transmitiendoGpsReal = false;

    // Simulación GPS opcional
    private final Handler gpsSimulationHandler = new Handler(Looper.getMainLooper());
    private Runnable gpsRunnable;
    private double simLat, simLng;

    private final ActivityResultLauncher<String> requestLocationPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    iniciarTransmisionGpsReal();
                } else {
                    Toast.makeText(this, "Permiso GPS denegado. Puedes usar 'Simular GPS' para pruebas.", Toast.LENGTH_LONG).show();
                }
            });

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
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initViews(savedInstanceState);
        setupRecyclerView();
        setupLocationCallback();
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

    private void setupLocationCallback() {
        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (viaje == null) return;
                Location location = locationResult.getLastLocation();
                if (location != null) {
                    double lat = location.getLatitude();
                    double lng = location.getLongitude();
                    conductorViewModel.actualizarUbicacionConductor(viaje.getId(), lat, lng);
                }
            }
        };
    }

    private void updateUiData() {
        if (viaje == null) return;

        tvRutaTitulo.setText(viaje.getOrigenNombre() + " ➔ " + viaje.getDestinoNombre());
        tvConductorNombre.setText("Conductor: " + viaje.getConductorNombre());
        tvHoraSalidaDetalle.setText("Hora de Salida: " + viaje.getHoraSalida());
        tvAsientosDetalle.setText("Asientos Disponibles: " + viaje.getAsientosDisponibles() + " / " + viaje.getAsientosTotales());
        tvEstatusViaje.setText("Estatus: " + (viaje.getEstatus() != null ? viaje.getEstatus().toUpperCase() : "PROGRAMADO"));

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

    private void actualizarMarcadorVehiculo(double lat, double lng) {
        if (googleMap == null || viaje == null) return;
        LatLng pos = new LatLng(lat, lng);
        if (markerAuto != null) {
            markerAuto.setPosition(pos);
        } else {
            markerAuto = googleMap.addMarker(new MarkerOptions()
                    .position(pos)
                    .title("Vehículo ITQ (" + viaje.getConductorNombre() + ")")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
        }
        googleMap.animateCamera(CameraUpdateFactory.newLatLng(pos));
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
            // Escuchar cambios en tiempo real del viaje desde Firestore (GPS, estatus y asientos)
            ViajesRepository.getInstance().escucharViajeEnTiempoReal(viaje.getId())
                    .observe(this, viajeActualizado -> {
                        if (viajeActualizado != null) {
                            this.viaje = viajeActualizado;
                            updateUiData();
                            actualizarMarcadorVehiculo(
                                    viajeActualizado.getLatitudActual(),
                                    viajeActualizado.getLongitudActual()
                            );
                        }
                    });

            conductorViewModel.getSolicitudesDelViajeLiveData(viaje.getId()).observe(this, solicitudes -> {
                solicitudesAdapter.setSolicitudes(solicitudes);
            });
        }
    }

    private void setupListeners() {
        btnSolicitarAsiento.setOnClickListener(v -> {
            if (viaje == null) return;

            if (viaje.getAsientosDisponibles() <= 0) {
                Toast.makeText(this, "Ya no hay asientos disponibles en este viaje.", Toast.LENGTH_SHORT).show();
                return;
            }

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
                verificarPermisoYTransmitirGps();
            }
        });

        btnSimularGps.setOnClickListener(v -> {
            detenerTransmisionGpsReal();
            iniciarSimulacionGps();
        });

        btnFinalizarViaje.setOnClickListener(v -> {
            if (viaje != null) {
                detenerTransmisionGpsReal();
                detenerSimulacionGps();
                conductorViewModel.finalizarViaje(viaje.getId());
                NotificationHelper.mostrarNotificacion(this, "Ruta Campus ITQ", "Llegada al Campus ITQ confirmada.");
            }
        });
    }

    private void verificarPermisoYTransmitirGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            iniciarTransmisionGpsReal();
        } else {
            requestLocationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    @SuppressLint("MissingPermission")
    private void iniciarTransmisionGpsReal() {
        if (transmitiendoGpsReal) return;

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateIntervalMillis(2000L)
                .build();

        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper());
        transmitiendoGpsReal = true;
        Toast.makeText(this, "Transmitiendo GPS real en vivo hacia Firestore...", Toast.LENGTH_SHORT).show();
    }

    private void detenerTransmisionGpsReal() {
        if (transmitiendoGpsReal && fusedLocationClient != null && locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
            transmitiendoGpsReal = false;
        }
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
                simLat += (destLat - simLat) * 0.15;
                simLng += (destLng - simLng) * 0.15;

                conductorViewModel.actualizarUbicacionConductor(viaje.getId(), simLat, simLng);

                if (Math.abs(simLat - destLat) > 0.0005) {
                    gpsSimulationHandler.postDelayed(this, 2000);
                } else {
                    Toast.makeText(DetalleViajeActivity.this, "¡El vehículo ha llegado al Campus ITQ!", Toast.LENGTH_LONG).show();
                    NotificationHelper.mostrarNotificacion(DetalleViajeActivity.this, "Ruta Campus ITQ",
                            "El conductor " + viaje.getConductorNombre() + " ha llegado al Campus ITQ.");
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
        detenerTransmisionGpsReal();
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