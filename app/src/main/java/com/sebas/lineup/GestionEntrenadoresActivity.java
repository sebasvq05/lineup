package com.sebas.lineup;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class GestionEntrenadoresActivity extends AppCompatActivity {

    private RecyclerView rvEntrenadores;
    private EntrenadorAdapter adapter;
    private List<Entrenador> listaEntrenadores;
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_entrenadores);

        db = AppDatabase.getInstancia(this);
        rvEntrenadores = findViewById(R.id.rvEntrenadores);
        rvEntrenadores.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAddEntrenador).setOnClickListener(v -> mostrarDialogoEntrenador(null));

        cargarDatos();
    }

    private void cargarDatos() {
        listaEntrenadores = db.entrenadorDao().obtenerTodos();
        adapter = new EntrenadorAdapter(listaEntrenadores);
        rvEntrenadores.setAdapter(adapter);
    }

    private void mostrarDialogoEntrenador(Entrenador entrenadorAEditar) {
        boolean esEdicion = entrenadorAEditar != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(esEdicion ? "Editar Entrenador" : "Nuevo Entrenador");

        final EditText input = new EditText(this);
        input.setHint("Nombre completo");
        if (esEdicion) input.setText(entrenadorAEditar.getNombre());
        
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = input.getText().toString().trim();
            if (!nombre.isEmpty()) {
                if (esEdicion) {
                    entrenadorAEditar.setNombre(nombre);
                    db.entrenadorDao().actualizar(entrenadorAEditar);
                } else {
                    db.entrenadorDao().insertar(new Entrenador(nombre));
                }
                cargarDatos();
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void confirmarEliminacion(Entrenador entrenador) {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que quieres eliminar a " + entrenador.getNombre() + "?")
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    db.entrenadorDao().eliminar(entrenador);
                    cargarDatos();
                    Toast.makeText(this, "Eliminado correctamente", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // --- ADAPTADOR ---
    private class EntrenadorAdapter extends RecyclerView.Adapter<EntrenadorAdapter.ViewHolder> {
        private List<Entrenador> coaches;

        public EntrenadorAdapter(List<Entrenador> coaches) {
            this.coaches = coaches;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_entrenador, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Entrenador e = coaches.get(position);
            holder.tvNombre.setText(e.getNombre());
            holder.btnBorrar.setOnClickListener(v -> confirmarEliminacion(e));
            holder.btnEditar.setOnClickListener(v -> mostrarDialogoEntrenador(e));
        }

        @Override
        public int getItemCount() {
            return coaches.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre;
            ImageView btnEditar, btnBorrar;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tvNombreEntrenador);
                btnEditar = itemView.findViewById(R.id.btnEditar);
                btnBorrar = itemView.findViewById(R.id.btnBorrar);
            }
        }
    }
}
