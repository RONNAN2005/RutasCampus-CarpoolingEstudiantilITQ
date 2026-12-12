package com.example.carpoolingestudiantilitq.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carpoolingestudiantilitq.model.Usuario;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthRepository {

    private static AuthRepository instance;
    private final MutableLiveData<Usuario> currentUserLiveData = new MutableLiveData<>();
    private final MutableLiveData<String> authErrorLiveData = new MutableLiveData<>();

    private AuthRepository() {
        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            FirebaseUser firebaseUser = auth.getCurrentUser();
            if (firebaseUser != null && firebaseUser.getEmail() != null) {
                cargarUsuarioFirestore(firebaseUser.getUid(), firebaseUser.getEmail());
            }
        } catch (Exception ignored) {
        }
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public LiveData<Usuario> getCurrentUserLiveData() {
        return currentUserLiveData;
    }

    public LiveData<String> getAuthErrorLiveData() {
        return authErrorLiveData;
    }

    public boolean validarCorreoITQ(String correo) {
        if (correo == null) return false;
        String cleanCorreo = correo.trim().toLowerCase();
        return cleanCorreo.endsWith("@queretaro.tecnm.mx") || cleanCorreo.endsWith("@itq.edu.mx");
    }

    public void login(String correo, String password) {
        if (correo == null || correo.trim().isEmpty() || password == null || password.isEmpty()) {
            authErrorLiveData.setValue("Por favor ingresa tu correo y contraseña.");
            return;
        }

        String cleanCorreo = correo.trim().toLowerCase();
        if (!validarCorreoITQ(cleanCorreo)) {
            authErrorLiveData.setValue("Acceso restringido. Ingresa con tu correo institucional (@queretaro.tecnm.mx).");
            return;
        }

        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.signInWithEmailAndPassword(cleanCorreo, password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser fUser = authResult.getUser();
                        if (fUser != null) {
                            cargarUsuarioFirestore(fUser.getUid(), fUser.getEmail());
                        }
                    })
                    .addOnFailureListener(e ->
                            authErrorLiveData.setValue("Error de inicio de sesión: " + e.getLocalizedMessage())
                    );
        } catch (Exception e) {
            authErrorLiveData.setValue("Error al conectar con Firebase Auth: " + e.getLocalizedMessage());
        }
    }

    public void registrar(String nombre, String correo, String password, String rol, String telefono, String vehiculoInfo) {
        if (nombre == null || nombre.trim().isEmpty()) {
            authErrorLiveData.setValue("Por favor ingresa tu nombre completo.");
            return;
        }

        String cleanCorreo = correo != null ? correo.trim().toLowerCase() : "";
        if (!validarCorreoITQ(cleanCorreo)) {
            authErrorLiveData.setValue("El registro requiere un correo institucional válido (@queretaro.tecnm.mx).");
            return;
        }

        if (password == null || password.length() < 6) {
            authErrorLiveData.setValue("La contraseña debe tener al menos 6 caracteres.");
            return;
        }

        try {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            auth.createUserWithEmailAndPassword(cleanCorreo, password)
                    .addOnSuccessListener(authResult -> {
                        FirebaseUser fUser = authResult.getUser();
                        if (fUser != null) {
                            fUser.sendEmailVerification();
                            Usuario nuevoUsuario = new Usuario(
                                    fUser.getUid(),
                                    nombre.trim(),
                                    cleanCorreo,
                                    rol,
                                    telefono,
                                    vehiculoInfo,
                                    System.currentTimeMillis()
                            );
                            guardarUsuarioFirestore(nuevoUsuario);
                        }
                    })
                    .addOnFailureListener(e ->
                            authErrorLiveData.setValue("Error al registrar en Firebase: " + e.getLocalizedMessage())
                    );
        } catch (Exception e) {
            authErrorLiveData.setValue("Error de inicialización Firebase: " + e.getLocalizedMessage());
        }
    }

    private void cargarUsuarioFirestore(String uid, String email) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("usuarios").document(uid).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Usuario u = documentSnapshot.toObject(Usuario.class);
                            if (u != null) {
                                currentUserLiveData.setValue(u);
                                return;
                            }
                        }
                        Usuario defaultUser = new Usuario(uid, email.split("@")[0], email, "pasajero", "", "", System.currentTimeMillis());
                        currentUserLiveData.setValue(defaultUser);
                    })
                    .addOnFailureListener(e ->
                            authErrorLiveData.setValue("Error al leer perfil en Firestore: " + e.getLocalizedMessage())
                    );
        } catch (Exception e) {
            authErrorLiveData.setValue("Error de conexión con Firestore: " + e.getLocalizedMessage());
        }
    }

    private void guardarUsuarioFirestore(Usuario usuario) {
        try {
            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("usuarios").document(usuario.getUid()).set(usuario)
                    .addOnSuccessListener(aVoid -> currentUserLiveData.setValue(usuario))
                    .addOnFailureListener(e ->
                            authErrorLiveData.setValue("Cuenta creada, pero falló guardar perfil: " + e.getLocalizedMessage())
                    );
        } catch (Exception e) {
            authErrorLiveData.setValue("Error al guardar perfil: " + e.getLocalizedMessage());
        }
    }

    public void cerrarSesion() {
        try {
            FirebaseAuth.getInstance().signOut();
        } catch (Exception ignored) {
        }
        currentUserLiveData.setValue(null);
    }
}