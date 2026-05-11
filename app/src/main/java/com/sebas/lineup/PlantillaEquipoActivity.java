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

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class PlantillaEquipoActivity extends AppCompatActivity {

    private PlantillaAdapter adapter;
    private String equipoId;
    private TextView tvCoach;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plantilla_equipo);

        equipoId = getIntent().getStringExtra("equipoId");
        String nombreEquipo = getIntent().getStringExtra("nombreEquipo");

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvCoach = findViewById(R.id.tvCoach);

        if (nombreEquipo != null) tvTitle.setText(nombreEquipo);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvPlantilla);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PlantillaAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        cargarJugadores();
        cargarDatosEquipo();
    }

    private void cargarDatosEquipo() {
        FirebaseHelper.getEquiposRef().document(equipoId).get().addOnSuccessListener(doc -> {
            if (doc.exists()) {
                String coachName = doc.getString("entrenadorNombre");
                if (coachName != null && !coachName.isEmpty()) {
                    tvCoach.setText("Entrenador: " + coachName);
                } else {
                    String coachId = doc.getString("entrenadorId");
                    if (coachId != null && !coachId.isEmpty()) {
                        // Si el nombre no está en el equipo, lo buscamos en usuarios (compatibilidad)
                        FirebaseHelper.getDb().collection("usuarios").document(coachId).get().addOnSuccessListener(uDoc -> {
                            if (uDoc.exists()) {
                                String name = uDoc.getString("nombre");
                                tvCoach.setText("Entrenador: " + name);
                                // Opcional: actualizar el documento del equipo con el nombre para la próxima vez
                                FirebaseHelper.getEquiposRef().document(equipoId).update("entrenadorNombre", name);
                            } else {
                                tvCoach.setText("Sin entrenador asignado");
                            }
                        });
                    } else {
                        tvCoach.setText("Sin entrenador asignado");
                    }
                }
            }
        });
    }

    private void cargarJugadores() {
        FirebaseHelper.getJugadoresPorEquipo(equipoId).addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar la plantilla", Toast.LENGTH_SHORT).show();
                return;
            }
            if (value != null) {
                List<Jugador> jugadores = new ArrayList<>();
                for (QueryDocumentSnapshot doc : value) {
                    Jugador j = doc.toObject(Jugador.class);
                    j.setId(doc.getId());
                    jugadores.add(j);
                }
                
                // Ordenar: Capitán primero, luego por dorsal ascendente
                jugadores.sort((j1, j2) -> {
                    if (j1.isCapitan()) return -1;
                    if (j2.isCapitan()) return 1;
                    
                    try {
                        int d1 = j1.getDorsal().isEmpty() ? 999 : Integer.parseInt(j1.getDorsal());
                        int d2 = j2.getDorsal().isEmpty() ? 999 : Integer.parseInt(j2.getDorsal());
                        return Integer.compare(d1, d2);
                    } catch (NumberFormatException e) {
                        return j1.getDorsal().compareTo(j2.getDorsal());
                    }
                });

                adapter.updateList(jugadores);
            }
        });
    }

    class PlantillaAdapter extends RecyclerView.Adapter<PlantillaAdapter.ViewHolder> {
        private List<Jugador> lista;

        PlantillaAdapter(List<Jugador> lista) { this.lista = lista; }

        void updateList(List<Jugador> newList) {
            this.lista = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_jugador_admin, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Jugador j = lista.get(position);
            
            // Si es capitán, en negrita y con (C)
            String nombreText = j.getNombre();
            if (j.isCapitan()) {
                nombreText += " (C)";
                holder.tvNombre.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                holder.tvNombre.setTypeface(null, android.graphics.Typeface.NORMAL);
            }
            
            holder.tvNombre.setText(nombreText);
            holder.tvSub.setText("Dorsal: " + (j.getDorsal().isEmpty() ? "S/N" : j.getDorsal()));
            
            // Ocultamos botones de editar/borrar en esta vista de "solo lectura"
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        }

        @Override
        public int getItemCount() { return lista.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvSub;
            View btnEdit, btnDelete;
            ViewHolder(View v) {
                super(v);
                tvNombre = v.findViewById(R.id.tvNombreJugador);
                tvSub = v.findViewById(R.id.tvEquipoJugador);
                btnEdit = v.findViewById(R.id.btnEditJugador);
                btnDelete = v.findViewById(R.id.btnDeleteJugador);
            }
        }
    }
}
