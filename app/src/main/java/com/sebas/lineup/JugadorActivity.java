package com.sebas.lineup;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class JugadorActivity extends AppCompatActivity {

    private CompaneroAdapter adapter;
    private Usuario miUsuario;
    private View cardUnirse, cardFicha, cardEquipo;
    private TextView tvCompanerosTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_jugador);

        cardUnirse = findViewById(R.id.cardUnirseEquipo);
        cardFicha = findViewById(R.id.cardFichaTecnica);
        cardEquipo = findViewById(R.id.cardInfoEquipo);
        tvCompanerosTitle = findViewById(R.id.tvTituloCompaneros);

        findViewById(R.id.btnBack).setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        RecyclerView rv = findViewById(R.id.rvCompaneros);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CompaneroAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        EditText etCodigo = findViewById(R.id.etCodigoUnirse);
        Button btnUnirse = findViewById(R.id.btnUnirseEquipo);

        btnUnirse.setOnClickListener(v -> {
            String cod = etCodigo.getText().toString().trim().toUpperCase();
            if (cod.length() == 6) {
                intentarUnirse(cod);
            } else {
                Toast.makeText(this, "El código debe tener 6 letras", Toast.LENGTH_SHORT).show();
            }
        });

        cargarDatosUsuario();
    }

    private void cargarDatosUsuario() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseHelper.getDb().collection("usuarios").document(uid).addSnapshotListener((doc, error) -> {
            if (doc != null && doc.exists()) {
                miUsuario = doc.toObject(Usuario.class);
                actualizarInterfaz();
            }
        });
    }

    private void actualizarInterfaz() {
        ((TextView) findViewById(R.id.tvNombrePerfil)).setText(miUsuario.getNombre());
        
        String equipoId = miUsuario.getEquipoId();
        if (equipoId == null || equipoId.isEmpty()) {
            // No tiene equipo: mostrar solo tarjeta de unirse
            cardUnirse.setVisibility(View.VISIBLE);
            cardFicha.setVisibility(View.GONE);
            cardEquipo.setVisibility(View.GONE);
            tvCompanerosTitle.setVisibility(View.GONE);
            adapter.updateList(new ArrayList<>());
        } else {
            // Tiene equipo: mostrar todo
            cardUnirse.setVisibility(View.GONE);
            cardFicha.setVisibility(View.VISIBLE);
            cardEquipo.setVisibility(View.VISIBLE);
            tvCompanerosTitle.setVisibility(View.VISIBLE);
            
            cargarInfoEquipo(equipoId);
            cargarFichaTecnica(equipoId);
            verificarYCrearFichaSiFalta(equipoId);
        }
    }

    private void verificarYCrearFichaSiFalta(String equipoId) {
        String uid = FirebaseAuth.getInstance().getUid();
        // 1. Buscamos si ya tiene ficha vinculada por UID
        FirebaseHelper.getJugadoresRef().whereEqualTo("usuarioId", uid).get().addOnSuccessListener(querySnapshot -> {
            if (querySnapshot.isEmpty()) {
                // 2. Si no hay por UID, buscamos por NOMBRE en el mismo equipo (para vincular fichas manuales)
                FirebaseHelper.getJugadoresRef()
                        .whereEqualTo("equipoId", equipoId)
                        .whereEqualTo("nombre", miUsuario.getNombre())
                        .get().addOnSuccessListener(nameSnapshot -> {
                            
                            boolean vinculada = false;
                            for (QueryDocumentSnapshot doc : nameSnapshot) {
                                if (doc.getString("usuarioId") == null || doc.getString("usuarioId").isEmpty()) {
                                    // ¡Encontrado! Vinculamos la ficha manual existente con el nuevo usuario
                                    FirebaseHelper.getJugadoresRef().document(doc.getId()).update("usuarioId", uid);
                                    vinculada = true;
                                    break;
                                }
                            }

                            if (!vinculada) {
                                // 3. Si realmente no existe nada, creamos ficha desde cero
                                com.google.firebase.firestore.DocumentReference ref = FirebaseHelper.getJugadoresRef().document();
                                Jugador nuevaFicha = new Jugador(miUsuario.getNombre());
                                nuevaFicha.setId(ref.getId());
                                nuevaFicha.setEquipoId(equipoId);
                                nuevaFicha.setUsuarioId(uid);
                                nuevaFicha.setPosicion("Sin asignar");
                                nuevaFicha.setDorsal("--");
                                ref.set(nuevaFicha).addOnSuccessListener(aVoid -> cargarFichaTecnica(equipoId));
                            } else {
                                cargarFichaTecnica(equipoId);
                            }
                        });
            }
        });
    }

    private void intentarUnirse(String codigo) {
        FirebaseHelper.getEquiposRef().whereEqualTo("codigoInvitacion", codigo).get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    String equipoId = queryDocumentSnapshots.getDocuments().get(0).getId();
                    // 1. Actualizar el usuario con el nuevo equipoId
                    FirebaseHelper.getDb().collection("usuarios").document(miUsuario.getUid())
                            .update("equipoId", equipoId)
                            .addOnSuccessListener(aVoid -> {
                                miUsuario.setEquipoId(equipoId); // Actualizamos objeto local
                                Toast.makeText(this, "¡Bienvenido al equipo!", Toast.LENGTH_SHORT).show();
                                
                                // 2. Lógica inteligente de vinculación/creación de ficha
                                verificarYCrearFichaSiFalta(equipoId);
                                actualizarInterfaz();
                            });
                } else {
                    Toast.makeText(this, "Código no válido", Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void cargarFichaTecnica(String equipoId) {
        String uid = FirebaseAuth.getInstance().getUid();
        FirebaseHelper.getJugadoresPorEquipo(equipoId).get().addOnSuccessListener(querySnapshot -> {
            boolean encontrado = false;
            for (QueryDocumentSnapshot doc : querySnapshot) {
                Jugador j = doc.toObject(Jugador.class);
                j.setId(doc.getId());
                
                // Prioridad 1: Coincidencia por usuarioId
                if (uid != null && uid.equals(j.getUsuarioId())) {
                    mostrarDatosFicha(j);
                    encontrado = true;
                    break;
                }
            }
            
            // Prioridad 2: Si no hay vínculo de ID, intentamos por nombre (vínculo automático)
            if (!encontrado) {
                for (QueryDocumentSnapshot doc : querySnapshot) {
                    Jugador j = doc.toObject(Jugador.class);
                    j.setId(doc.getId());
                    if (j.getNombre().equalsIgnoreCase(miUsuario.getNombre()) && 
                        (j.getUsuarioId() == null || j.getUsuarioId().isEmpty())) {
                        
                        // Vinculamos permanentemente
                        j.setUsuarioId(uid);
                        FirebaseHelper.getJugadoresRef().document(j.getId()).update("usuarioId", uid);
                        
                        mostrarDatosFicha(j);
                        encontrado = true;
                        break;
                    }
                }
            }
        });
    }

    private void mostrarDatosFicha(Jugador j) {
        ((TextView) findViewById(R.id.tvDorsalPerfil)).setText(j.getDorsal());
        ((TextView) findViewById(R.id.tvPosicionPerfil)).setText(j.getPosicion());
        if (j.isCapitan()) {
            findViewById(R.id.tvBadgeCapitan).setVisibility(View.VISIBLE);
        } else {
            findViewById(R.id.tvBadgeCapitan).setVisibility(View.GONE);
        }
    }

    private void cargarInfoEquipo(String equipoId) {
        FirebaseHelper.getEquiposRef().document(equipoId).get().addOnSuccessListener(documentSnapshot -> {
            Equipo equipo = documentSnapshot.toObject(Equipo.class);
            if (equipo != null) {
                ((TextView) findViewById(R.id.tvNombreEquipoPerfil)).setText(equipo.getNombre());
                
                if (equipo.getEntrenadorNombre() != null && !equipo.getEntrenadorNombre().isEmpty()) {
                    ((TextView) findViewById(R.id.tvEntrenadorPerfil)).setText(equipo.getEntrenadorNombre());
                } else {
                    String entId = equipo.getEntrenadorId();
                    if (entId != null && !entId.isEmpty()) {
                        FirebaseHelper.getDb().collection("usuarios").document(entId).get().addOnSuccessListener(uDoc -> {
                            String name = uDoc.getString("nombre");
                            if (name != null) {
                                ((TextView) findViewById(R.id.tvEntrenadorPerfil)).setText(name);
                                // Actualizar el equipo con el nombre para futuras consultas
                                FirebaseHelper.getEquiposRef().document(equipoId).update("entrenadorNombre", name);
                            }
                        });
                    }
                }

                // Cargar compañeros (Búsqueda híbrida en Usuarios para que sea instantáneo)
                FirebaseHelper.getUsuariosRef().whereEqualTo("equipoId", equipoId).addSnapshotListener((value, error) -> {
                    if (value != null) {
                        List<Jugador> companeros = new ArrayList<>();
                        for (QueryDocumentSnapshot doc : value) {
                            Usuario u = doc.toObject(Usuario.class);
                            if (!u.getUid().equals(miUsuario.getUid())) {
                                // Creamos un objeto Jugador temporal para el adaptador
                                Jugador temp = new Jugador(u.getNombre());
                                temp.setPosicion("Jugador");
                                temp.setDorsal("");
                                companeros.add(temp);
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
        void updateList(List<Jugador> newList) { this.lista = newList; notifyDataSetChanged(); }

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
            String dorsal = j.getDorsal();
            holder.tvDorsal.setText(dorsal == null || dorsal.isEmpty() || dorsal.equals("--") ? "S/N" : dorsal);
            holder.tvPos.setText(j.getPosicion() == null || j.getPosicion().isEmpty() ? "Sin asignar" : j.getPosicion());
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
