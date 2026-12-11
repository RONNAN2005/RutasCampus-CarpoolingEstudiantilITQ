package com.example.carpoolingestudiantilitq.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carpoolingestudiantilitq.R;
import com.example.carpoolingestudiantilitq.model.Viaje;

import java.util.ArrayList;
import java.util.List;

public class ViajesAdapter extends RecyclerView.Adapter<ViajesAdapter.ViajeViewHolder> {

    public interface OnViajeClickListener {
        void onViajeClick(Viaje viaje);
    }

    private List<Viaje> listaViajes = new ArrayList<>();
    private final OnViajeClickListener listener;

    public ViajesAdapter(OnViajeClickListener listener) {
        this.listener = listener;
    }

    public void setViajes(List<Viaje> nuevosViajes) {
        this.listaViajes = nuevosViajes != null ? nuevosViajes : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViajeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_viaje, parent, false);
        return new ViajeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViajeViewHolder holder, int position) {
        Viaje viaje = listaViajes.get(position);
        holder.bind(viaje, listener);
    }

    @Override
    public int getItemCount() {
        return listaViajes.size();
    }

    static class ViajeViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrigenDestino, tvHora, tvConductor, tvAsientos, tvEstatus;

        public ViajeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrigenDestino = itemView.findViewById(R.id.tvItemOrigenDestino);
            tvHora = itemView.findViewById(R.id.tvItemHora);
            tvConductor = itemView.findViewById(R.id.tvItemConductor);
            tvAsientos = itemView.findViewById(R.id.tvItemAsientos);
            tvEstatus = itemView.findViewById(R.id.tvItemEstatus);
        }

        public void bind(Viaje viaje, OnViajeClickListener listener) {
            String ruta = viaje.getOrigenNombre() + " ➔ " + viaje.getDestinoNombre();
            tvOrigenDestino.setText(ruta);
            tvHora.setText(viaje.getHoraSalida());
            tvConductor.setText("Conductor: " + viaje.getConductorNombre());
            tvAsientos.setText("Lugares libres: " + viaje.getAsientosDisponibles() + " / " + viaje.getAsientosTotales());
            tvEstatus.setText(viaje.getEstatus().toUpperCase());

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onViajeClick(viaje);
                }
            });
        }
    }
}
