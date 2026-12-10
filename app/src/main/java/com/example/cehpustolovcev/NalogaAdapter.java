package com.example.cehpustolovcev;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/** Lekcija RecyclerView in Adapter: poveže seznam nalog z vrsticami item_naloga.xml. */
public class NalogaAdapter extends RecyclerView.Adapter<NalogaAdapter.NalogaViewHolder> {

    public interface OnNalogaListener {
        void onKlik(int pozicija);
        void onDolgKlik(int pozicija);
    }

    private final List<Naloga> naloge;
    private final OnNalogaListener listener;

    public NalogaAdapter(List<Naloga> naloge, OnNalogaListener listener) {
        this.naloge = naloge;
        this.listener = listener;
    }

    // Ustvari izgled ene vrstice iz item_naloga.xml
    @NonNull
    @Override
    public NalogaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_naloga, parent, false);
        return new NalogaViewHolder(view);
    }

    // V vrstico vpiše podatke naloge na dani poziciji
    @Override
    public void onBindViewHolder(@NonNull NalogaViewHolder holder, int position) {
        Naloga naloga = naloge.get(position);

        holder.txtNaslov.setText(naloga.getNaslov());
        holder.txtRok.setText(holder.itemView.getContext().getString(
                R.string.datum_format,
                naloga.getDan(), naloga.getMesec() + 1, naloga.getLeto()));
        holder.txtNagrada.setText(naloga.getNagrada());
        holder.txtStanje.setText(naloga.isOpravljena()
                ? R.string.stanje_opravljena
                : R.string.stanje_odprta);

        // Opravljene naloge prečrtamo in jih rahlo zatemnimo
        int flags = holder.txtNaslov.getPaintFlags();
        if (naloga.isOpravljena()) {
            holder.txtNaslov.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(0.6f);
        } else {
            holder.txtNaslov.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.itemView.setAlpha(1f);
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onKlik(pos);
        });
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) listener.onDolgKlik(pos);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return naloge.size();
    }

    static class NalogaViewHolder extends RecyclerView.ViewHolder {
        final TextView txtNaslov;
        final TextView txtRok;
        final TextView txtNagrada;
        final TextView txtStanje;

        NalogaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNaslov = itemView.findViewById(R.id.txtNaslov);
            txtRok = itemView.findViewById(R.id.txtRok);
            txtNagrada = itemView.findViewById(R.id.txtNagrada);
            txtStanje = itemView.findViewById(R.id.txtStanje);
        }
    }
}
