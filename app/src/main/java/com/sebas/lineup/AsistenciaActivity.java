package com.sebas.lineup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class AsistenciaActivity extends AppCompatActivity {

    private String equipoId;
    private List<Jugador> jugadores = new ArrayList<>();
    private final Set<String> idsAsistentes = new HashSet<>();
    private AsistenciaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_asistencia);

        equipoId = getIntent().getStringExtra("EQUIPO_ID");
        if (equipoId == null) {
            finish();
            return;
        }

        findViewById(R.id.btnBackAsistencia).setOnClickListener(v -> finish());

        TextView tvFecha = findViewById(R.id.tvFechaEntrenamiento);
        String fechaActual = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        tvFecha.setText("ENTRENAMIENTO: " + fechaActual);

        RecyclerView rv = findViewById(R.id.rvAsistencia);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AsistenciaAdapter();
        rv.setAdapter(adapter);

        cargarJugadores();

        findViewById(R.id.btnGuardarAsistencia).setOnClickListener(v -> guardarAsistencia(fechaActual));
    }

    private void cargarJugadores() {
        FirebaseHelper.getJugadoresPorEquipo(equipoId).get().addOnSuccessListener(querySnapshot -> {
            jugadores.clear();
            for (QueryDocumentSnapshot doc : querySnapshot) {
                Jugador j = doc.toObject(Jugador.class);
                j.setId(doc.getId());
                jugadores.add(j);
            }
            adapter.notifyDataSetChanged();
        });
    }

    private void guardarAsistencia(String fecha) {
        if (idsAsistentes.isEmpty()) {
            Toast.makeText(this, "Marca al menos un asistente", Toast.LENGTH_SHORT).show();
            return;
        }

        Asistencia asistencia = new Asistencia(equipoId, fecha);
        asistencia.setAsistentes(new ArrayList<>(idsAsistentes));

        FirebaseHelper.getDb().collection("asistencia")
                .add(asistencia)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Asistencia guardada correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show());
    }

    class AsistenciaAdapter extends RecyclerView.Adapter<AsistenciaAdapter.ViewHolder> {

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_asistencia, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Jugador j = jugadores.get(position);
            holder.tvNombre.setText(j.getNombre());
            holder.tvDorsal.setText(j.getDorsal().equals("--") ? "" : j.getDorsal());
            
            holder.cb.setOnCheckedChangeListener(null);
            holder.cb.setChecked(idsAsistentes.contains(j.getId()));
            
            holder.cb.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) idsAsistentes.add(j.getId());
                else idsAsistentes.remove(j.getId());
            });
        }

        @Override
        public int getItemCount() { return jugadores.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvDorsal;
            CheckBox cb;
            ViewHolder(View v) {
                super(v);
                tvNombre = v.findViewById(R.id.tvNombreAsistencia);
                tvDorsal = v.findViewById(R.id.tvDorsalAsistencia);
                cb = v.findViewById(R.id.cbAsistencia);
            }
        }
    }
}
