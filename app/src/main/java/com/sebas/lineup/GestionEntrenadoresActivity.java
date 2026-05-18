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

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class GestionEntrenadoresActivity extends AppCompatActivity {

    private RecyclerView rvEntrenadores;
    private UsuarioAdapter adapter;
    private List<Usuario> listaEntrenadores = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_entrenadores);

        rvEntrenadores = findViewById(R.id.rvEntrenadores);
        rvEntrenadores.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        View layoutFiltros = findViewById(R.id.layoutFiltros);
        if (layoutFiltros != null) layoutFiltros.setVisibility(View.GONE);

        // En Firebase, los entrenadores deberían crearse via Registro, pero permitimos crear el perfil
        findViewById(R.id.fabAddEntrenador).setOnClickListener(v -> mostrarDialogoEntrenador(null));

        cargarDatosDesdeFirestore();
    }

    private void cargarDatosDesdeFirestore() {
        FirebaseHelper.getDb().collection("usuarios")
                .whereEqualTo("rol", "ENTRENADOR")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        listaEntrenadores.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Usuario u = doc.toObject(Usuario.class);
                            u.setUid(doc.getId());
                            listaEntrenadores.add(u);
                        }
                        adapter = new UsuarioAdapter(listaEntrenadores);
                        rvEntrenadores.setAdapter(adapter);
                    }
                });
    }

    private void mostrarDialogoEntrenador(Usuario coachAEditar) {
        boolean esEdicion = coachAEditar != null;
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(esEdicion ? "Editar Entrenador" : "Nuevo Entrenador (Demo)");

        final EditText input = new EditText(this);
        input.setHint("Nombre completo");
        if (esEdicion) input.setText(coachAEditar.getNombre());
        
        builder.setView(input);

        builder.setPositiveButton("Guardar", (dialog, which) -> {
            String nombre = input.getText().toString().trim();
            if (!nombre.isEmpty()) {
                if (esEdicion) {
                    coachAEditar.setNombre(nombre);
                    FirebaseHelper.getDb().collection("usuarios").document(coachAEditar.getUid()).set(coachAEditar);
                } else {
                    // Nota: En un sistema real usaríamos Auth. Aquí creamos un doc en 'usuarios'
                    Usuario nuevo = new Usuario("", nombre, "coach@demo.com", "ENTRENADOR");
                    FirebaseHelper.getDb().collection("usuarios").add(nuevo);
                }
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {
        private List<Usuario> users;
        public UsuarioAdapter(List<Usuario> users) { this.users = users; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_entrenador, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Usuario u = users.get(position);
            holder.tvNombre.setText(u.getNombre());
            holder.btnBorrar.setOnClickListener(v -> {
                FirebaseHelper.getDb().collection("usuarios").document(u.getUid()).delete();
            });
            holder.btnEditar.setOnClickListener(v -> mostrarDialogoEntrenador(u));
        }

        @Override
        public int getItemCount() { return users.size(); }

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
