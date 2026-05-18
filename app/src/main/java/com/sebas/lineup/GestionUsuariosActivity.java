package com.sebas.lineup;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class GestionUsuariosActivity extends AppCompatActivity {

    private List<Usuario> listaUsuariosCompleta = new ArrayList<>();
    private UsuarioAdapter adapter;
    private CheckBox cbEntrenadores, cbJugadores, cbPendientes;
    private EditText etBuscar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gestion_entrenadores);

        TextView tvTitle = findViewById(R.id.tvTituloLista); 
        if (tvTitle != null) tvTitle.setText("Gestión de Usuarios");

        cbEntrenadores = findViewById(R.id.cbSoloEntrenadores);
        cbJugadores = findViewById(R.id.cbSoloJugadores);
        cbPendientes = findViewById(R.id.cbSoloPendientes);
        etBuscar = findViewById(R.id.etBuscarUsuario);

        cbEntrenadores.setOnCheckedChangeListener((v, isChecked) -> filtrarYMostrar());
        cbJugadores.setOnCheckedChangeListener((v, isChecked) -> filtrarYMostrar());
        cbPendientes.setOnCheckedChangeListener((v, isChecked) -> filtrarYMostrar());
        
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filtrarYMostrar();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        RecyclerView rvUsuarios = findViewById(R.id.rvEntrenadores);
        rvUsuarios.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        View fab = findViewById(R.id.fabAddEntrenador);
        if (fab != null) fab.setVisibility(View.GONE);

        cargarUsuariosDesdeFirestore();
    }

    private void cargarUsuariosDesdeFirestore() {
        FirebaseHelper.getDb().collection("usuarios")
                .addSnapshotListener((value, error) -> {
                    if (value != null) {
                        listaUsuariosCompleta.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            Usuario u = doc.toObject(Usuario.class);
                            u.setUid(doc.getId());
                            if (!u.getRol().equals("ADMIN")) {
                                listaUsuariosCompleta.add(u);
                            }
                        }
                        
                        filtrarYMostrar();
                    }
                });
    }

    private void filtrarYMostrar() {
        boolean soloEntrenadores = cbEntrenadores.isChecked();
        boolean soloJugadores = cbJugadores.isChecked();
        boolean soloPendientes = cbPendientes.isChecked();
        String query = etBuscar.getText().toString().toLowerCase().trim();
        
        List<Usuario> filtrada = new ArrayList<>();
        
        for (Usuario u : listaUsuariosCompleta) {
            boolean coincideRol = false;
            if (!soloEntrenadores && !soloJugadores && !soloPendientes) {
                // Si ninguno está marcado, mostramos todos (incluyendo pendientes)
                coincideRol = true;
            } else {
                if (soloEntrenadores && u.getRol().equals("ENTRENADOR")) coincideRol = true;
                if (soloJugadores && u.getRol().equals("JUGADOR")) coincideRol = true;
                if (soloPendientes && u.getRol().equals("PENDIENTE")) coincideRol = true;
            }
            
            boolean coincideBusqueda = u.getNombre().toLowerCase().contains(query) || 
                                       u.getEmail().toLowerCase().contains(query);
            
            if (coincideRol && coincideBusqueda) {
                filtrada.add(u);
            }
        }

        // Ordenar alfabéticamente por nombre
        filtrada.sort((u1, u2) -> u1.getNombre().compareToIgnoreCase(u2.getNombre()));
        
        // Separar por roles: Entrenadores primero (si mostramos todos)
        if (!soloEntrenadores && !soloJugadores && !soloPendientes) {
            filtrada.sort((u1, u2) -> {
                // Prioridad de orden: ENTRENADOR (0), JUGADOR (1), PENDIENTE (2)
                int p1 = getPrioridadRol(u1.getRol());
                int p2 = getPrioridadRol(u2.getRol());
                if (p1 != p2) return p1 - p2;
                return u1.getNombre().compareToIgnoreCase(u2.getNombre());
            });
        }

        adapter = new UsuarioAdapter(filtrada);
        RecyclerView rv = findViewById(R.id.rvEntrenadores);
        if (rv != null) rv.setAdapter(adapter);
    }

    private int getPrioridadRol(String rol) {
        switch (rol) {
            case "ENTRENADOR": return 0;
            case "JUGADOR": return 1;
            case "PENDIENTE": return 2;
            default: return 3;
        }
    }

    private void cambiarRol(Usuario user, String nuevoRol) {
        FirebaseHelper.getDb().collection("usuarios").document(user.getUid())
                .update("rol", nuevoRol)
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Rol actualizado", Toast.LENGTH_SHORT).show());
    }

    private class UsuarioAdapter extends RecyclerView.Adapter<UsuarioAdapter.ViewHolder> {
        private List<Usuario> users;
        public UsuarioAdapter(List<Usuario> users) { this.users = users; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario_gestion, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Usuario u = users.get(position);
            holder.tvNombre.setText(u.getNombre() + " (" + u.getRol() + ")");
            holder.tvEmail.setText(u.getEmail());

            // Solo mostrar botones si está PENDIENTE
            holder.layoutAcciones.setVisibility(u.getRol().equals("PENDIENTE") ? View.VISIBLE : View.GONE);

            holder.btnHacerEntrenador.setOnClickListener(v -> cambiarRol(u, "ENTRENADOR"));
            holder.btnHacerJugador.setOnClickListener(v -> cambiarRol(u, "JUGADOR"));
            
            holder.btnEliminar.setOnClickListener(v -> {
                new AlertDialog.Builder(GestionUsuariosActivity.this)
                        .setTitle("Eliminar")
                        .setMessage("¿Eliminar a " + u.getNombre() + "?")
                        .setPositiveButton("Sí", (d, w) -> {
                            FirebaseHelper.getDb().collection("usuarios").document(u.getUid()).delete();
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() { return users.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvNombre, tvEmail;
            Button btnHacerEntrenador, btnHacerJugador;
            View btnEliminar, layoutAcciones;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvNombre = itemView.findViewById(R.id.tvNombreUser);
                tvEmail = itemView.findViewById(R.id.tvEmailUser);
                btnHacerEntrenador = itemView.findViewById(R.id.btnHacerEntrenador);
                btnHacerJugador = itemView.findViewById(R.id.btnHacerJugador);
                btnEliminar = itemView.findViewById(R.id.btnEliminarUser);
                layoutAcciones = itemView.findViewById(R.id.layoutAcciones);
            }
        }
    }
}
