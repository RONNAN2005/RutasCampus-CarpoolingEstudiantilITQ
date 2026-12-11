package com.example.carpoolingestudiantilitq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.carpoolingestudiantilitq.model.Usuario;
import com.example.carpoolingestudiantilitq.repository.AuthRepository;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;

    public AuthViewModel() {
        this.authRepository = AuthRepository.getInstance();
    }

    public LiveData<Usuario> getCurrentUserLiveData() {
        return authRepository.getCurrentUserLiveData();
    }

    public LiveData<String> getAuthErrorLiveData() {
        return authRepository.getAuthErrorLiveData();
    }

    public boolean validarCorreoITQ(String correo) {
        return authRepository.validarCorreoITQ(correo);
    }

    public void login(String correo, String password) {
        authRepository.login(correo, password);
    }

    public void registrar(String nombre, String correo, String password, String rol, String telefono, String vehiculoInfo) {
        authRepository.registrar(nombre, correo, password, rol, telefono, vehiculoInfo);
    }

    public void cerrarSesion() {
        authRepository.cerrarSesion();
    }
}
