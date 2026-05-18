package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GestionEquiposActivity extends AppCompatActivity {

    private EquipoAdapter adapter;
    private List<Equipo> listaEquipos = new ArrayList<>();
    private String modo = "GENERAL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_equipos);

        if (getIntent().hasExtra("MODO")) {
            modo = getIntent().getStringExtra("MODO");
        }

        RecyclerView rvEquipos = findViewById(R.id.rvEquipos);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddEquipo);
        TextView tvTitle = findViewById(R.id.tvTitle);

        if (modo.equals("JUGADORES")) {
            tvTitle.setText(R.string.asignar_jugadores);
            fabAdd.setVisibility(View.GONE);
        } else if (modo.equals("ENTRENADORES")) {
            tvTitle.setText(R.string.asignar_entrenador);
            fabAdd.setVisibility(View.GONE);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvEquipos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EquipoAdapter(new ArrayList<>());
        rvEquipos.setAdapter(adapter);

        cargarDatosDesdeFirestore();

        fabAdd.setOnClickListener(v -> mostrarDialogoEquipo(null));
    }

    private void cargarDatosDesdeFirestore() {
        FirebaseHelper.getEquiposRef().addSnapshotListener((value, error) -> {
            if (error != null) {
                Toast.makeText(this, "Error al cargar equipos", Toast.LENGTH_SHORT).show();
                return;
            }
            if (value != null) {
                listaEquipos.clear();
                for (QueryDocumentSnapshot doc : value) {
                    Equipo e = doc.toObject(Equipo.class);
                    e.setId(doc.getId());
                    listaEquipos.add(e);
                    
                    // Si el nombre del entrenador falta en Firestore, lo recuperamos y guardamos
                    if ((e.getEntrenadorNombre() == null || e.getEntrenadorNombre().isEmpty()) && 
                        (e.getEntrenadorId() != null && !e.getEntrenadorId().isEmpty())) {
                        FirebaseHelper.getDb().collection("usuarios").document(e.getEntrenadorId()).get().addOnSuccessListener(uDoc -> {
                            if (uDoc.exists()) {
                                String name = uDoc.getString("nombre");
                                FirebaseHelper.getEquiposRef().document(doc.getId()).update("entrenadorNombre", name);
                            }
                        });
                    }
                }
                adapter.updateList(listaEquipos);
            }
        });
    }

    private void mostrarDialogoEquipo(Equipo equipo) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialogo_simple, null);

        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        EditText etNombre = view.findViewById(R.id.etNombreSimple);

        tvTitle.setText(equipo == null ? R.string.nuevo_equipo : R.string.editar_equipo);
        etNombre.setHint(R.string.equipo_nombre_hint);

        if (equipo != null) {
            etNombre.setText(equipo.getNombre());
        }

        builder.setView(view)
                .setPositiveButton(R.string.guardar, (dialog, which) -> {
                    String nombre = etNombre.getText().toString().trim();
                    if (nombre.isEmpty()) return;

                    if (equipo == null) {
                        // Generar código de invitación aleatorio corto
                        String codigo = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
                        FirebaseHelper.getEquiposRef().add(new Equipo(nombre, "", codigo));
                    } else {
                        equipo.setNombre(nombre);
                        FirebaseHelper.getEquiposRef().document(equipo.getId()).set(equipo);
                    }
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmarEliminacion(Equipo equipo) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar)
                .setMessage(R.string.confirm_eliminar)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    // Al borrar equipo, liberar jugadores en Firestore
                    FirebaseHelper.getJugadoresPorEquipo(equipo.getId()).get().addOnSuccessListener(querySnapshot -> {
                        for (QueryDocumentSnapshot doc : querySnapshot) {
                            FirebaseHelper.getJugadoresRef().document(doc.getId()).update("equipoId", "");
                        }
                        FirebaseHelper.getEquiposRef().document(equipo.getId()).delete();
                    });
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void mostrarDialogoSeleccionJugadores(Equipo equipo) {
        FirebaseHelper.getJugadoresRef().whereEqualTo("equipoId", "").get().addOnSuccessListener(querySnapshot -> {
            List<Jugador> jugadoresLibres = new ArrayList<>();
            for (QueryDocumentSnapshot doc : querySnapshot) {
                Jugador j = doc.toObject(Jugador.class);
                j.setId(doc.getId());
                jugadoresLibres.add(j);
            }

            if (jugadoresLibres.isEmpty()) {
                Toast.makeText(this, R.string.no_hay_jugadores_libres, Toast.LENGTH_SHORT).show();
                return;
            }

            String[] nombres = new String[jugadoresLibres.size()];
            boolean[] seleccionados = new boolean[jugadoresLibres.size()];

            for (int i = 0; i < jugadoresLibres.size(); i++) {
                nombres[i] = jugadoresLibres.get(i).getNombre();
            }

            new AlertDialog.Builder(this)
                    .setTitle(R.string.seleccionar_jugadores)
                    .setMultiChoiceItems(nombres, seleccionados, (dialog, which, isChecked) -> seleccionados[which] = isChecked)
                    .setPositiveButton(R.string.guardar, (dialog, which) -> {
                        for (int i = 0; i < seleccionados.length; i++) {
                            if (seleccionados[i]) {
                                Jugador j = jugadoresLibres.get(i);
                                FirebaseHelper.getJugadoresRef().document(j.getId()).update("equipoId", equipo.getId());
                            }
                        }
                    })
                    .setNegativeButton(R.string.cancelar, null)
                    .show();
        });
    }

    private void mostrarDialogoSeleccionEntrenador(Equipo equipo) {
        // Por ahora cargamos todos los usuarios con rol ENTRENADOR
        FirebaseHelper.getDb().collection("usuarios").whereEqualTo("rol", "ENTRENADOR").get().addOnSuccessListener(querySnapshot -> {
            List<Usuario> entrenadores = new ArrayList<>();
            for (QueryDocumentSnapshot doc : querySnapshot) {
                entrenadores.add(doc.toObject(Usuario.class));
            }

            if (entrenadores.isEmpty()) {
                Toast.makeText(this, "No hay entrenadores registrados", Toast.LENGTH_SHORT).show();
                return;
            }

            String[] nombres = new String[entrenadores.size()];
            int actualIndex = -1;

            for (int i = 0; i < entrenadores.size(); i++) {
                nombres[i] = entrenadores.get(i).getNombre();
                if (entrenadores.get(i).getUid().equals(equipo.getEntrenadorId())) {
                    actualIndex = i;
                }
            }

            new AlertDialog.Builder(this)
                    .setTitle(R.string.seleccionar_entrenador)
                    .setSingleChoiceItems(nombres, actualIndex, (dialog, which) -> {
                        equipo.setEntrenadorId(entrenadores.get(which).getUid());
                        equipo.setEntrenadorNombre(entrenadores.get(which).getNombre());
                        FirebaseHelper.getEquiposRef().document(equipo.getId()).set(equipo);
                        dialog.dismiss();
                    })
                    .setNegativeButton(R.string.cancelar, null)
                    .show();
        });
    }

    class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.ViewHolder> {
        private List<Equipo> equipos;

        EquipoAdapter(List<Equipo> equipos) { this.equipos = equipos; }

        void updateList(List<Equipo> newList) {
            this.equipos = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipo_admin, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Equipo e = equipos.get(position);
            holder.tvNombre.setText(e.getNombre());
            
            if (modo.equals("JUGADORES")) {
                holder.btnAsignar.setVisibility(View.VISIBLE);
                holder.btnAsignar.setText(R.string.añadir_jugadores);
                holder.tvEntrenador.setVisibility(View.GONE);
                holder.btnEdit.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.GONE);
                holder.btnVer.setVisibility(View.GONE);
            } else if (modo.equals("ENTRENADORES")) {
                holder.btnAsignar.setVisibility(View.VISIBLE);
                holder.btnAsignar.setText(R.string.seleccionar_entrenador);
                holder.tvEntrenador.setVisibility(View.VISIBLE);
                holder.btnEdit.setVisibility(View.GONE);
                holder.btnDelete.setVisibility(View.GONE);
                holder.btnVer.setVisibility(View.GONE);
            } else {
                holder.btnAsignar.setVisibility(View.VISIBLE);
                holder.btnAsignar.setText(R.string.añadir_jugadores);
                holder.tvEntrenador.setVisibility(View.VISIBLE);
                holder.btnEdit.setVisibility(View.VISIBLE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnVer.setVisibility(View.VISIBLE);
            }

            // Contar miembros (Usuarios reales en el equipo)
            FirebaseHelper.getUsuariosRef().whereEqualTo("equipoId", e.getId()).addSnapshotListener((value, error) -> {
                if (value != null) {
                    holder.tvNum.setText(getString(R.string.jugadores_contador, value.size()));
                }
            });

            // Mostrar nombre del entrenador
            if (e.getEntrenadorNombre() != null && !e.getEntrenadorNombre().isEmpty()) {
                holder.tvEntrenador.setText("ENTRENADOR: " + e.getEntrenadorNombre());
            } else if (e.getEntrenadorId() != null && !e.getEntrenadorId().isEmpty()) {
                FirebaseHelper.getDb().collection("usuarios").document(e.getEntrenadorId()).get().addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        String name = doc.getString("nombre");
                        if (name != null) {
                            holder.tvEntrenador.setText("ENTRENADOR: " + name);
                            // Actualizar para la próxima vez
                            FirebaseHelper.getEquiposRef().document(e.getId()).update("entrenadorNombre", name);
                        }
                    } else {
                        holder.tvEntrenador.setText(R.string.sin_entrenador);
                    }
                });
            } else {
                holder.tvEntrenador.setText(R.string.sin_entrenador);
            }

            holder.btnAsignar.setOnClickListener(v -> {
                Intent intent = new Intent(GestionEquiposActivity.this, GestionJugadoresActivity.class);
                startActivity(intent);
            });

            holder.btnVer.setOnClickListener(v -> {
                Intent intent = new Intent(GestionEquiposActivity.this, PlantillaEquipoActivity.class);
                intent.putExtra("equipoId", e.getId());
                intent.putExtra("nombreEquipo", e.getNombre());
                startActivity(intent);
            });
            holder.tvEntrenador.setOnClickListener(v -> mostrarDialogoSeleccionEntrenador(e));
            holder.btnEdit.setOnClickListener(v -> mostrarDialogoEquipo(e));
            holder.btnDelete.setOnClickListener(v -> confirmarEliminacion(e));
        }

        @Override
        public int getItemCount() { return equipos.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvNum, tvEntrenador;
            ImageView btnEdit, btnDelete, btnVer;
            Button btnAsignar;

            ViewHolder(View v) {
                super(v);
                tvNombre = v.findViewById(R.id.tvNombreEquipo);
                tvNum = v.findViewById(R.id.tvNumJugadores);
                tvEntrenador = v.findViewById(R.id.tvNombreEntrenador);
                btnEdit = v.findViewById(R.id.btnEditEquipo);
                btnDelete = v.findViewById(R.id.btnDeleteEquipo);
                btnVer = v.findViewById(R.id.btnVerPlantilla);
                btnAsignar = v.findViewById(R.id.btnAsignarJugadores);
            }
        }
    }
}
