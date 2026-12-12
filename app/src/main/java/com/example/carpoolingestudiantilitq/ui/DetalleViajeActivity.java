package com.example.carpoolingestudiantilitq.ui;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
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
import com.example.carpoolingestudiantilitq.model.Solicitud;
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
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.mapbox.geojson.Point;
import com.mapbox.maps.CameraOptions;
import com.mapbox.maps.MapView;
import com.mapbox.maps.Style;
import com.mapbox.maps.plugin.annotation.AnnotationConfig;
import com.mapbox.maps.plugin.annotation.AnnotationPlugin;
import com.mapbox.maps.plugin.annotation.AnnotationsUtils;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotation;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManager;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationManagerKt;
import com.mapbox.maps.plugin.annotation.generated.PointAnnotationOptions;

import java.util.List;

public class DetalleViajeActivity extends AppCompatActivity implements SolicitudesAdapter.OnSolicitudAccionListener {

    private PasajeroViewModel pasajeroViewModel;
    private ConductorViewModel conductorViewModel;

    private Viaje viaje;
    private Usuario currentUser;

    private MapView mapView;
    private PointAnnotationManager pointAnnotationManager;
    private PointAnnotation markerAuto;

    private TextView tvRutaTitulo, tvConductorNombre, tvHoraSalidaDetalle, tvAsientosDetalle, tvEstatusViaje, tvHeaderSolicitudes;
    private EditText etPuntoAbordaje;
    private MaterialButton btnSolicitarAsiento, btnIniciarViaje, btnSimularGps, btnFinalizarViaje;
    private MaterialCardView cardAccionPasajero, cardControlesConductor;
    private RecyclerView rvSolicitudes;
    private SolicitudesAdapter solicitudesAdapter;

    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;
    private boolean transmitiendoGpsReal = false;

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

        initViews();
        setupMapbox();
        setupRecyclerView();
        setupLocationCallback();
        updateUiData();
        setupObservers();
        setupListeners();
    }

    private void initViews() {
        mapView = findViewById(R.id.mapView);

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

    private void setupMapbox() {
        AnnotationPlugin annotationPlugin = AnnotationsUtils.getAnnotations(mapView);
        pointAnnotationManager = PointAnnotationManagerKt.createPointAnnotationManager(annotationPlugin, new AnnotationConfig());

        mapView.getMapboxMap().loadStyle(Style.MAPBOX_STREETS, style -> {
            if (viaje != null) {
                Point origen = Point.fromLngLat(viaje.getOrigenLng(), viaje.getOrigenLat());
                Point destino = Point.fromLngLat(viaje.getDestinoLng(), viaje.getDestinoLat());
                Point actual = Point.fromLngLat(viaje.getLongitudActual(), viaje.getLatitudActual());

                pointAnnotationManager.create(new PointAnnotationOptions()
                        .withPoint(origen)
                        .withIconImage(crearPinBitmap(Color.parseColor("#2E7D32"))));

                pointAnnotationManager.create(new PointAnnotationOptions()
                        .withPoint(destino)
                        .withIconImage(crearPinBitmap(Color.parseColor("#C62828"))));

                markerAuto = pointAnnotationManager.create(new PointAnnotationOptions()
                        .withPoint(actual)
                        .withIconImage(crearPinBitmap(Color.parseColor("#1565C0"))));

                mapView.getMapboxMap().setCamera(new CameraOptions.Builder()
                        .center(actual)
                        .zoom(13.0)
                        .build());
            }
        });
    }

    private Bitmap crearPinBitmap(int color) {
        int size = 56;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        canvas.drawCircle(size / 2f, size / 2f, size / 2.2f, paint);
        paint.setColor(color);
        canvas.drawCircle(size / 2f, size / 2f, size / 2.8f, paint);
        return bitmap;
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
                    conductorViewModel.actualizarUbicacionConductor(viaje.getId(), location.getLatitude(), location.getLongitude());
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

    private void actualizarEstadoSolicitudPasajero(List<Solicitud> solicitudes) {
        if (solicitudes == null || currentUser == null || viaje == null) return;
        if (currentUser.getUid().equals(viaje.getConductorId())) return;

        Solicitud solicitudUsuario = null;
        for (Solicitud s : solicitudes) {
            if (s.getPasajeroId() != null && s.getPasajeroId().equals(currentUser.getUid())) {
                solicitudUsuario = s;
                if ("aceptada".equalsIgnoreCase(s.getEstatus())) {
                    break;
                }
            }
        }

        if (solicitudUsuario != null) {
            String estatus = solicitudUsuario.getEstatus() != null ? solicitudUsuario.getEstatus().toLowerCase() : "pendiente";

            if (solicitudUsuario.getPuntoAbordaje() != null && !solicitudUsuario.getPuntoAbordaje().isEmpty()) {
                etPuntoAbordaje.setText(solicitudUsuario.getPuntoAbordaje());
            }
            etPuntoAbordaje.setEnabled(false);
            btnSolicitarAsiento.setEnabled(false);

            if ("aceptada".equals(estatus)) {
                btnSolicitarAsiento.setText("Solicitud ACEPTADA (Lugar Confirmado)");
                btnSolicitarAsiento.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(this, R.color.status_green))
                );
            } else if ("rechazada".equals(estatus)) {
                btnSolicitarAsiento.setText("Solicitud RECHAZADA");
                btnSolicitarAsiento.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(this, R.color.itq_btn_neutral))
                );
            } else {
                btnSolicitarAsiento.setText("Solicitud Enviada (Pendiente)");
                btnSolicitarAsiento.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(this, R.color.itq_btn_neutral))
                );
            }
        }
    }

    private void actualizarMarcadorVehiculo(double lat, double lng) {
        if (mapView == null || pointAnnotationManager == null || viaje == null) return;
        Point pos = Point.fromLngLat(lng, lat);
        if (markerAuto != null) {
            markerAuto.setPoint(pos);
            pointAnnotationManager.update(markerAuto);
        } else {
            markerAuto = pointAnnotationManager.create(new PointAnnotationOptions()
                    .withPoint(pos)
                    .withIconImage(crearPinBitmap(Color.parseColor("#1565C0"))));
        }
        mapView.getMapboxMap().setCamera(new CameraOptions.Builder()
                .center(pos)
                .build());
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
                actualizarEstadoSolicitudPasajero(solicitudes);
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

            btnSolicitarAsiento.setEnabled(false);
            etPuntoAbordaje.setEnabled(false);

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
    public void onResponder(String solicitudId, boolean aceptar) {
        conductorViewModel.responderSolicitud(solicitudId, aceptar);
    }

    @Override
    protected void onDestroy() {
        detenerTransmisionGpsReal();
        detenerSimulacionGps();
        super.onDestroy();
    }
}