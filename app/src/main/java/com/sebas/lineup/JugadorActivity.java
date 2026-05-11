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

public class JugadorActivity extends AppCompatActivity {

    private CompaneroAdapter adapter;
    private Jugador miPerfil;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jugador);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvCompaneros);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompaneroAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        // Para la demo, buscamos al primer jugador en la nube
        cargarDatosPerfilFirebase();
    }

    private void cargarDatosPerfilFirebase() {
        FirebaseHelper.getJugadoresRef().limit(1).get().addOnSuccessListener(queryDocumentSnapshots -> {
            if (!queryDocumentSnapshots.isEmpty()) {
                miPerfil = queryDocumentSnapshots.getDocuments().get(0).toObject(Jugador.class);
                miPerfil.setId(queryDocumentSnapshots.getDocuments().get(0).getId());
                
                actualizarUIPerfil();
                if (miPerfil.getEquipoId() != null && !miPerfil.getEquipoId().isEmpty()) {
                    cargarInfoEquipo(miPerfil.getEquipoId());
                }
            } else {
                Toast.makeText(this, "No se encontraron perfiles de jugador", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarUIPerfil() {
        ((TextView) findViewById(R.id.tvNombrePerfil)).setText(miPerfil.getNombre());
        ((TextView) findViewById(R.id.tvDorsalPerfil)).setText(miPerfil.getDorsal().isEmpty() ? "--" : miPerfil.getDorsal());
        ((TextView) findViewById(R.id.tvPosicionPerfil)).setText(miPerfil.getPosicion());
        
        if (miPerfil.isCapitan()) {
            findViewById(R.id.tvBadgeCapitan).setVisibility(View.VISIBLE);
        }
    }

    private void cargarInfoEquipo(String equipoId) {
        FirebaseHelper.getEquiposRef().document(equipoId).get().addOnSuccessListener(documentSnapshot -> {
            Equipo equipo = documentSnapshot.toObject(Equipo.class);
            if (equipo != null) {
                ((TextView) findViewById(R.id.tvNombreEquipoPerfil)).setText(equipo.getNombre());
                // El nombre del entrenador lo sacaremos de la colección usuarios más adelante
                ((TextView) findViewById(R.id.tvEntrenadorPerfil)).setText("Entrenador");

                // Cargar compañeros
                FirebaseHelper.getJugadoresPorEquipo(equipoId).addSnapshotListener((value, error) -> {
                    if (value != null) {
                        List<Jugador> companeros = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : value) {
                            Jugador j = doc.toObject(Jugador.class);
                            j.setId(doc.getId());
                            if (!j.getId().equals(miPerfil.getId())) {
                                companeros.add(j);
                            }
                        }
                        adapter.updateList(companeros);
                    }
                });
            }
        });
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
