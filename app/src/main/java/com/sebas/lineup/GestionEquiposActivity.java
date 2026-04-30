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

import java.util.ArrayList;
import java.util.List;

public class GestionEquiposActivity extends AppCompatActivity {

    private AppDatabase db;
    private EquipoAdapter adapter;
    private List<Equipo> listaEquipos = new ArrayList<>();
    private String modo = "GENERAL"; // Modos: GENERAL, JUGADORES, ENTRENADORES

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_equipos);

        db = AppDatabase.getInstancia(this);
        
        // Recibir el modo desde el Intent
        if (getIntent().hasExtra("MODO")) {
            modo = getIntent().getStringExtra("MODO");
        }

        RecyclerView rvEquipos = findViewById(R.id.rvEquipos);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddEquipo);
        TextView tvTitle = findViewById(R.id.tvTitle);

        // Ajustar título y visibilidad según el modo
        if (modo.equals("JUGADORES")) {
            tvTitle.setText(R.string.asignar_jugadores);
            fabAdd.setVisibility(View.GONE); // No creamos equipos desde aquí
        } else if (modo.equals("ENTRENADORES")) {
            tvTitle.setText(R.string.asignar_entrenador);
            fabAdd.setVisibility(View.GONE);
        }

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvEquipos.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EquipoAdapter(new ArrayList<>());
        rvEquipos.setAdapter(adapter);

        cargarDatos();

        fabAdd.setOnClickListener(v -> mostrarDialogoEquipo(null));
    }

    private void cargarDatos() {
        new Thread(() -> {
            listaEquipos = db.equipoDao().obtenerTodos();
            runOnUiThread(() -> adapter.updateList(listaEquipos));
        }).start();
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

                    new Thread(() -> {
                        if (equipo == null) {
                            db.equipoDao().insertar(new Equipo(nombre, -1)); // Sin entrenador por ahora
                        } else {
                            equipo.setNombre(nombre);
                            db.equipoDao().actualizar(equipo);
                        }
                        cargarDatos();
                    }).start();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmarEliminacion(Equipo equipo) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar)
                .setMessage(R.string.confirm_eliminar)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    new Thread(() -> {
                        // Importante: Al borrar un equipo, los jugadores deben quedar Libres (-1)
                        List<Jugador> jugadores = db.jugadorDao().obtenerPorEquipo(equipo.getId());
                        for (Jugador j : jugadores) {
                            j.setEquipoId(-1);
                            db.jugadorDao().actualizar(j);
                        }
                        db.equipoDao().eliminar(equipo);
                        cargarDatos();
                    }).start();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void mostrarDialogoSeleccionJugadores(Equipo equipo) {
        new Thread(() -> {
            List<Jugador> jugadoresLibres = db.jugadorDao().obtenerSinEquipo();
            runOnUiThread(() -> {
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
                        .setMultiChoiceItems(nombres, seleccionados, (dialog, which, isChecked) -> {
                            seleccionados[which] = isChecked;
                        })
                        .setPositiveButton(R.string.guardar, (dialog, which) -> {
                            new Thread(() -> {
                                for (int i = 0; i < seleccionados.length; i++) {
                                    if (seleccionados[i]) {
                                        Jugador j = jugadoresLibres.get(i);
                                        j.setEquipoId(equipo.getId());
                                        db.jugadorDao().actualizar(j);
                                    }
                                }
                                cargarDatos();
                            }).start();
                        })
                        .setNegativeButton(R.string.cancelar, null)
                        .show();
            });
        }).start();
    }

    private void mostrarDialogoSeleccionEntrenador(Equipo equipo) {
        new Thread(() -> {
            List<Entrenador> entrenadores = db.entrenadorDao().obtenerTodos();
            runOnUiThread(() -> {
                if (entrenadores.isEmpty()) {
                    Toast.makeText(this, R.string.no_hay_entrenadores, Toast.LENGTH_SHORT).show();
                    return;
                }

                String[] nombres = new String[entrenadores.size()];
                int actualIndex = -1;

                for (int i = 0; i < entrenadores.size(); i++) {
                    nombres[i] = entrenadores.get(i).getNombre();
                    if (entrenadores.get(i).getId() == equipo.getEntrenadorId()) {
                        actualIndex = i;
                    }
                }

                new AlertDialog.Builder(this)
                        .setTitle(R.string.seleccionar_entrenador)
                        .setSingleChoiceItems(nombres, actualIndex, (dialog, which) -> {
                            new Thread(() -> {
                                equipo.setEntrenadorId(entrenadores.get(which).getId());
                                db.equipoDao().actualizar(equipo);
                                cargarDatos();
                                dialog.dismiss();
                            }).start();
                        })
                        .setNegativeButton(R.string.cancelar, null)
                        .show();
            });
        }).start();
    }

    class EquipoAdapter extends RecyclerView.Adapter<EquipoAdapter.ViewHolder> {
        private List<Equipo> equipos;

        EquipoAdapter(List<Equipo> equipos) {
            this.equipos = equipos;
        }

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
            
            // Lógica de visibilidad según el modo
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
                // Modo GENERAL (lo que teníamos antes)
                holder.btnAsignar.setVisibility(View.VISIBLE);
                holder.btnAsignar.setText(R.string.añadir_jugadores);
                holder.tvEntrenador.setVisibility(View.VISIBLE);
                holder.btnEdit.setVisibility(View.VISIBLE);
                holder.btnDelete.setVisibility(View.VISIBLE);
                holder.btnVer.setVisibility(View.VISIBLE);
            }
            
            // Cargar datos en segundo plano
            new Thread(() -> {
                int count = db.jugadorDao().obtenerPorEquipo(e.getId()).size();
                String nombreEntrenador = "";
                if (e.getEntrenadorId() != -1) {
                    Entrenador ent = db.entrenadorDao().obtenerPorId(e.getEntrenadorId());
                    if (ent != null) nombreEntrenador = ent.getNombre();
                }
                
                final String finalEnt = nombreEntrenador;
                runOnUiThread(() -> {
                    holder.tvNum.setText(getString(R.string.jugadores_contador, count)); // Usando string resource
                    if (finalEnt.isEmpty()) {
                        holder.tvEntrenador.setText(R.string.sin_entrenador);
                    } else {
                        holder.tvEntrenador.setText(getString(R.string.entrenador_asignado, finalEnt));
                    }
                });
            }).start();

            holder.btnAsignar.setOnClickListener(v -> {
                if (modo.equals("ENTRENADORES")) {
                    mostrarDialogoSeleccionEntrenador(e);
                } else {
                    mostrarDialogoSeleccionJugadores(e);
                }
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
        public int getItemCount() {
            return equipos.size();
        }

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