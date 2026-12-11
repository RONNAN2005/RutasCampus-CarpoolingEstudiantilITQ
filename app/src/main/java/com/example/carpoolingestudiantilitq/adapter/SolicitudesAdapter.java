package com.example.carpoolingestudiantilitq.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.model.Solicitud;

import java.util.ArrayList;
import java.util.List;

public class SolicitudesAdapter extends RecyclerView.Adapter<SolicitudesAdapter.SolicitudViewHolder> {

    public interface OnSolicitudAccionListener {
        void onResponder(String solicitudId, boolean aceptar);
    }

    private List<Solicitud> listaSolicitudes = new ArrayList<>();
    private final OnSolicitudAccionListener listener;

    public SolicitudesAdapter(OnSolicitudAccionListener listener) {
        this.listener = listener;
    }

    public void setSolicitudes(List<Solicitud> nuevasSolicitudes) {
        this.listaSolicitudes = nuevasSolicitudes != null ? nuevasSolicitudes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public SolicitudViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_solicitud, parent, false);
        return new SolicitudViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SolicitudViewHolder holder, int position) {
        Solicitud solicitud = listaSolicitudes.get(position);
        holder.bind(solicitud, listener);
    }

    @Override
    public int getItemCount() {
        return listaSolicitudes.size();
    }

    static class SolicitudViewHolder extends RecyclerView.ViewHolder {
        TextView tvPasajeroNombre, tvPuntoAbordaje, tvEstatus;
        Button btnAceptar, btnRechazar;

        public SolicitudViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPasajeroNombre = itemView.findViewById(R.id.tvSolPasajeroNombre);
            tvPuntoAbordaje = itemView.findViewById(R.id.tvSolPuntoAbordaje);
            tvEstatus = itemView.findViewById(R.id.tvSolEstatus);
            btnAceptar = itemView.findViewById(R.id.btnAceptarSolicitud);
            btnRechazar = itemView.findViewById(R.id.btnRechazarSolicitud);
        }

        public void bind(Solicitud solicitud, OnSolicitudAccionListener listener) {
            tvPasajeroNombre.setText("Pasajero: " + solicitud.getPasajeroNombre());
            tvPuntoAbordaje.setText("Abordaje: " + solicitud.getPuntoAbordaje());
            tvEstatus.setText("Estatus: " + solicitud.getEstatus().toUpperCase());

            if ("pendiente".equalsIgnoreCase(solicitud.getEstatus())) {
                btnAceptar.setVisibility(View.VISIBLE);
                btnRechazar.setVisibility(View.VISIBLE);
            } else {
                btnAceptar.setVisibility(View.GONE);
                btnRechazar.setVisibility(View.GONE);
            }

            btnAceptar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onResponder(solicitud.getId(), true);
                }
            });

            btnRechazar.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onResponder(solicitud.getId(), false);
                }
            });
        }
    }
}
