package com.sebas.lineup;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GestionJugadoresActivity extends AppCompatActivity {

    private RecyclerView rvJugadores;
    private JugadorAdapter adapter;
    private List<Jugador> listaCompleta = new ArrayList<>();
    private AppDatabase db;
    private EditText etBuscar;
    private CheckBox cbSinEquipo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_jugadores);

        db = AppDatabase.getInstancia(this);

        rvJugadores = findViewById(R.id.rvJugadores);
        etBuscar = findViewById(R.id.etBuscar);
        cbSinEquipo = findViewById(R.id.cbSinEquipo);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddJugador);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        rvJugadores.setLayoutManager(new LinearLayoutManager(this));
        adapter = new JugadorAdapter(new ArrayList<>());
        rvJugadores.setAdapter(adapter);

        cargarDatos();

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrar();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        cbSinEquipo.setOnCheckedChangeListener((buttonView, isChecked) -> filtrar());

        fabAdd.setOnClickListener(v -> mostrarDialogoJugador(null));
    }

    private void cargarDatos() {
        new Thread(() -> {
            listaCompleta = db.jugadorDao().obtenerTodos();
            runOnUiThread(this::filtrar);
        }).start();
    }

    private void filtrar() {
        String query = etBuscar.getText().toString().toLowerCase();
        boolean soloSinEquipo = cbSinEquipo.isChecked();

        List<Jugador> filtrada = listaCompleta.stream()
                .filter(j -> j.getNombre().toLowerCase().contains(query))
                .filter(j -> !soloSinEquipo || j.getEquipoId() == -1)
                .collect(Collectors.toList());

        adapter.updateList(filtrada);
    }

    private void mostrarDialogoJugador(Jugador jugador) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.dialogo_simple, null);
        
        TextView tvTitle = view.findViewById(R.id.tvDialogTitle);
        EditText etNombre = view.findViewById(R.id.etNombreSimple);
        
        tvTitle.setText(jugador == null ? R.string.nuevo_jugador : R.string.editar_jugador);
        etNombre.setHint(R.string.jugador_nombre_hint);
        
        if (jugador != null) {
            etNombre.setText(jugador.getNombre());
        }

        builder.setView(view)
                .setPositiveButton(R.string.guardar, (dialog, which) -> {
                    String nombre = etNombre.getText().toString();
                    if (nombre.isEmpty()) return;

                    new Thread(() -> {
                        if (jugador == null) {
                            db.jugadorDao().insertar(new Jugador(nombre));
                        } else {
                            jugador.setNombre(nombre);
                            db.jugadorDao().actualizar(jugador);
                        }
                        cargarDatos();
                    }).start();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    private void confirmarEliminacion(Jugador jugador) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.eliminar)
                .setMessage(R.string.confirm_eliminar)
                .setPositiveButton(R.string.eliminar, (dialog, which) -> {
                    new Thread(() -> {
                        db.jugadorDao().eliminar(jugador);
                        cargarDatos();
                    }).start();
                })
                .setNegativeButton(R.string.cancelar, null)
                .show();
    }

    class JugadorAdapter extends RecyclerView.Adapter<JugadorAdapter.ViewHolder> {
        private List<Jugador> jugadores;

        JugadorAdapter(List<Jugador> jugadores) {
            this.jugadores = jugadores;
        }

        void updateList(List<Jugador> newList) {
            this.jugadores = newList;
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
            Jugador j = jugadores.get(position);
            holder.tvNombre.setText(j.getNombre());
            
            // Cargar el nombre del equipo en segundo plano
            new Thread(() -> {
                String textoEquipo;
                int color;
                
                if (j.getEquipoId() == -1) {
                    textoEquipo = getString(R.string.jugador_sin_equipo);
                    color = 0xFFFF9800; // Naranja
                } else {
                    Equipo e = db.equipoDao().obtenerPorId(j.getEquipoId());
                    textoEquipo = (e != null) ? e.getNombre() : "Equipo #" + j.getEquipoId();
                    color = 0xFF757575; // Gris
                }
                
                runOnUiThread(() -> {
                    holder.tvEquipo.setText(textoEquipo);
                    holder.tvEquipo.setTextColor(color);
                });
            }).start();

            holder.btnEdit.setOnClickListener(v -> mostrarDialogoJugador(j));
            holder.btnDelete.setOnClickListener(v -> confirmarEliminacion(j));
        }

        @Override
        public int getItemCount() {
            return jugadores.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEquipo;
            ImageView btnEdit, btnDelete;

            ViewHolder(View v) {
                super(v);
                tvNombre = v.findViewById(R.id.tvNombreJugador);
                tvEquipo = v.findViewById(R.id.tvEquipoJugador);
                btnEdit = v.findViewById(R.id.btnEditJugador);
                btnDelete = v.findViewById(R.id.btnDeleteJugador);
            }
        }
    }
}
