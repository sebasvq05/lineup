package com.sebas.lineup;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class JugadorActivity extends AppCompatActivity {

    private AppDatabase db;
    private CompaneroAdapter adapter;
    private Jugador miPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jugador);

        db = AppDatabase.getInstancia(this);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvCompaneros);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompaneroAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        cargarDatosPerfil();
    }

    private void cargarDatosPerfil() {
        new Thread(() -> {
            // Para la demo, buscamos al primer jugador que tenga equipo
            List<Jugador> todos = db.jugadorDao().obtenerTodos();
            if (todos.isEmpty()) return;

            // Intentamos buscar uno con equipo para que la pantalla se vea mejor
            miPerfil = todos.stream()
                    .filter(j -> j.getEquipoId() != -1)
                    .findFirst()
                    .orElse(todos.get(0));

            runOnUiThread(() -> {
                ((TextView) findViewById(R.id.tvNombrePerfil)).setText(miPerfil.getNombre());
                ((TextView) findViewById(R.id.tvDorsalPerfil)).setText(miPerfil.getDorsal().isEmpty() ? "--" : miPerfil.getDorsal());
                ((TextView) findViewById(R.id.tvPosicionPerfil)).setText(miPerfil.getPosicion());
                
                if (miPerfil.isCapitan()) {
                    findViewById(R.id.tvBadgeCapitan).setVisibility(View.VISIBLE);
                }
            });

            // Cargar Info de Equipo y Entrenador
            if (miPerfil.getEquipoId() != -1) {
                Equipo equipo = db.equipoDao().obtenerPorId(miPerfil.getEquipoId());
                if (equipo != null) {
                    final String nombreEq = equipo.getNombre();
                    String nombreEnt = "Sin asignar";
                    
                    if (equipo.getEntrenadorId() != -1) {
                        Entrenador ent = db.entrenadorDao().obtenerPorId(equipo.getEntrenadorId());
                        if (ent != null) nombreEnt = ent.getNombre();
                    }
                    
                    final String finalNombreEnt = nombreEnt;
                    runOnUiThread(() -> {
                        ((TextView) findViewById(R.id.tvNombreEquipoPerfil)).setText(nombreEq);
                        ((TextView) findViewById(R.id.tvEntrenadorPerfil)).setText(finalNombreEnt);
                    });

                    // Cargar compañeros (excluyéndome a mí)
                    List<Jugador> companeros = db.jugadorDao().obtenerPorEquipo(miPerfil.getEquipoId());
                    companeros.removeIf(j -> j.getId() == miPerfil.getId());
                    runOnUiThread(() -> adapter.updateList(companeros));
                }
            }
        }).start();
    }

    class CompaneroAdapter extends RecyclerView.Adapter<CompaneroAdapter.ViewHolder> {
        private List<Jugador> lista;

        CompaneroAdapter(List<Jugador> lista) { this.lista = lista; }

        void updateList(List<Jugador> newList) {
            this.lista = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_companero, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Jugador j = lista.get(position);
            holder.tvNombre.setText(j.getNombre());
            holder.tvDorsal.setText(j.getDorsal().isEmpty() ? "--" : j.getDorsal());
            holder.tvPos.setText(j.getPosicion());
        }

        @Override
        public int getItemCount() { return lista.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvDorsal, tvPos;
            ViewHolder(View v) {
                super(v);
                tvNombre = v.findViewById(R.id.tvNombreCompanero);
                tvDorsal = v.findViewById(R.id.tvDorsalCompanero);
                tvPos = v.findViewById(R.id.tvPosicionCompanero);
            }
        }
    }
}
