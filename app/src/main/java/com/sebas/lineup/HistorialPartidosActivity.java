package com.sebas.lineup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class HistorialPartidosActivity extends AppCompatActivity {

    private String equipoId;
    private List<Partido> listaPartidos = new ArrayList<>();
    private HistorialAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial_partidos);

        equipoId = getIntent().getStringExtra("EQUIPO_ID");
        if (equipoId == null) {
            finish();
            return;
        }

        findViewById(R.id.btnBackHistorial).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvHistorial);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new HistorialAdapter();
        rv.setAdapter(adapter);

        cargarPartidos();
    }

    private void cargarPartidos() {
        FirebaseHelper.getPartidosRef()
                .whereEqualTo("equipoId", equipoId)
                .orderBy("fecha", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    listaPartidos.clear();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Partido p = doc.toObject(Partido.class);
                        p.setId(doc.getId());
                        listaPartidos.add(p);
                    }
                    adapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al cargar historial", Toast.LENGTH_SHORT).show());
    }

    class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_partido_historial, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Partido p = listaPartidos.get(position);
            holder.tvRival.setText("VS " + p.getEquipoRival());
            
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            holder.tvFecha.setText(sdf.format(new Date(p.getFecha())));

            // Para el resultado global y los sets, necesitamos consultar la subcolección
            FirebaseHelper.getPartidosRef().document(p.getId()).collection("sets")
                    .orderBy("numeroSet")
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        int sL = 0, sV = 0;
                        StringBuilder sb = new StringBuilder();
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            SetResultado sr = doc.toObject(SetResultado.class);
                            if (sr.getPuntosLocal() > sr.getPuntosVisitante()) sL++;
                            else if (sr.getPuntosVisitante() > sr.getPuntosLocal()) sV++;
                            
                            sb.append(sr.getPuntosLocal()).append("-").append(sr.getPuntosVisitante()).append(", ");
                        }
                        holder.tvGlobal.setText(sL + " - " + sV);
                        String setsText = sb.toString();
                        if (setsText.endsWith(", ")) setsText = setsText.substring(0, setsText.length() - 2);
                        holder.tvSets.setText(setsText);
                    });
        }

        @Override
        public int getItemCount() { return listaPartidos.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvFecha, tvRival, tvGlobal, tvSets;
            ViewHolder(View v) {
                super(v);
                tvFecha = v.findViewById(R.id.tvFechaPartido);
                tvRival = v.findViewById(R.id.tvRivalHistorial);
                tvGlobal = v.findViewById(R.id.tvResultadoGlobal);
                tvSets = v.findViewById(R.id.tvSetsDetalle);
            }
        }
    }
}
