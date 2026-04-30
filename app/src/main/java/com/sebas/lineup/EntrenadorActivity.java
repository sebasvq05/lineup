package com.sebas.lineup;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class EntrenadorActivity extends AppCompatActivity {

    private final ArrayList<Jugador> jugadores = new ArrayList<>();
    private ArrayList<Jugador> alineacionTitular = new ArrayList<>(); // Nueva lista para guardar los 6 titulares
    private final ArrayList<String> historialSets = new ArrayList<>();
    private LinearLayout contenedorJugadores;
    private TextView textoSinJugadores, tvResumenSets;
    private View cardResumenPartido;
    private AppDatabase db;
    private int currentPartidoId = -1;
    private int currentEquipoId = -1;

    // Launcher para recibir el resultado de AlineacionActivity de forma moderna
    private final ActivityResultLauncher<Intent> alineacionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    @SuppressWarnings("unchecked")
                    ArrayList<Jugador> resultList = (ArrayList<Jugador>) result.getData().getSerializableExtra("ALINEACION_FINAL");
                    if (resultList != null) {
                        alineacionTitular = resultList;
                        Toast.makeText(this, "Formación de 6 titulares guardada", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    // Launcher para recibir el resultado de PartidoActivity
    private final ActivityResultLauncher<Intent> partidoLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    int puntosL = result.getData().getIntExtra("PUNTOS_LOCAL", 0);
                    int puntosV = result.getData().getIntExtra("PUNTOS_VISITANTE", 0);
                    
                    if (currentPartidoId == -1) {
                        // Crear nuevo partido en la DB
                        currentPartidoId = (int) db.partidoDao().insertar(new Partido("Rival Desconocido"));
                    }
                    
                    // Guardar el set en la DB
                    db.partidoDao().insertarSet(new SetResultado(currentPartidoId, historialSets.size() + 1, puntosL, puntosV));
                    
                    cargarHistorialDesdeDB();
                    
                    // Limpiamos la alineación para obligar a crear una nueva o confirmar la anterior
                    alineacionTitular.clear();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_entrenador);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Botón volver
        ImageView btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        // Referencias UI
        contenedorJugadores = findViewById(R.id.cajaJugadores);
        textoSinJugadores = findViewById(R.id.textoSinJugadores);
        tvResumenSets = findViewById(R.id.tvResumenSets);
        cardResumenPartido = findViewById(R.id.cardResumenPartido);
        TextView titulo = findViewById(R.id.tituloEntrenador);

        // Botón resetear partido (clic largo en el resumen para borrar)
        cardResumenPartido.setOnLongClickListener(v -> {
            new AlertDialog.Builder(this)
                .setTitle("¿Finalizar partido?")
                .setMessage("Se cerrará el partido actual y se guardará en el histórico.")
                .setPositiveButton("Finalizar", (d, w) -> {
                    currentPartidoId = -1;
                    historialSets.clear();
                    actualizarResumenPartido();
                })
                .setNegativeButton("Cancelar", null)
                .show();
            return true;
        });

        db = AppDatabase.getInstancia(this);

        // Recibir nombre y ID del equipo
        String nombreEquipo = getIntent().getStringExtra("NOMBRE_EQUIPO");
        currentEquipoId = getIntent().getIntExtra("EQUIPO_ID", -1);
        if (nombreEquipo != null) {
            titulo.setText(nombreEquipo);
        }

        cargarJugadoresDesdeDB();
        cargarHistorialDesdeDB();

        ImageView btnAjustes = findViewById(R.id.btnAjustesEquipo);

        // Click botón ajustes
        btnAjustes.setOnClickListener(v -> {
            String[] opciones = {"Editar staff técnico", "Cancelar"};
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Ajustes de equipo");
            builder.setItems(opciones, (dialog, which) -> {
                if (which == 0) {
                    Toast.makeText(this, "Funcionalidad de staff próximamente", Toast.LENGTH_SHORT).show();
                }
            });
            builder.show();
        });

        // Botones de acción
        Button btnCrearAlineacion = findViewById(R.id.btnCrearAlineacion);
        btnCrearAlineacion.setOnClickListener(v -> {
            if (jugadores.size() < 6) {
                int faltantes = 6 - jugadores.size();
                String mensaje = "Se necesitan mínimo 6 jugadores para crear una alineación. Te faltan " + faltantes + ".";
                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show();
            } else {
                Intent intent = new Intent(EntrenadorActivity.this, AlineacionActivity.class);
                intent.putExtra("LISTA_JUGADORES", jugadores);
                alineacionLauncher.launch(intent);
            }
        });

        Button btnModoPartido = findViewById(R.id.btnModoPartido);
        btnModoPartido.setOnClickListener(v -> {
            if (alineacionTitular.isEmpty()) {
                Toast.makeText(this, "Crea primero una alineación para empezar el partido", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(EntrenadorActivity.this, PartidoActivity.class);
                intent.putExtra("ALINEACION_INICIAL", alineacionTitular);
                intent.putExtra("PLANTILLA_TOTAL", jugadores);
                partidoLauncher.launch(intent);
            }
        });

        actualizarResumenPartido();
    }

    private void actualizarResumenPartido() {
        if (historialSets.isEmpty()) {
            cardResumenPartido.setVisibility(View.GONE);
        } else {
            cardResumenPartido.setVisibility(View.VISIBLE);
            StringBuilder sb = new StringBuilder();
            int setsLocal = 0;
            int setsVisitante = 0;

            for (int i = 0; i < historialSets.size(); i++) {
                String setInfo = historialSets.get(i);
                sb.append(setInfo);
                
                // Calcular marcador global
                try {
                    String scores = setInfo.split(": ")[1];
                    int pL = Integer.parseInt(scores.split(" - ")[0]);
                    int pV = Integer.parseInt(scores.split(" - ")[1]);
                    if (pL > pV) setsLocal++;
                    else if (pV > pL) setsVisitante++;
                } catch (Exception ignored) {}

                if (i < historialSets.size() - 1) sb.append("\n");
            }

            // Añadir el TOTAL
            sb.append("\n\n");
            sb.append("RESULTADO GLOBAL: ").append(setsLocal).append(" - ").append(setsVisitante);

            tvResumenSets.setText(sb.toString());
        }
    }

    private void mostrarDialogoJugador(Jugador jugadorAEditar, int posicionEnLista) {
        if (jugadorAEditar == null) return; // Ya no permitimos añadir desde aquí

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Ficha Técnica del Jugador");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        // Nombre (Solo lectura para el entrenador)
        TextView tvNombre = new TextView(this);
        tvNombre.setText("Jugador: " + jugadorAEditar.getNombre());
        tvNombre.setTextSize(18);
        tvNombre.setTypeface(null, Typeface.BOLD);
        tvNombre.setPadding(0, 0, 0, 30);

        EditText inputDorsal = new EditText(this);
        inputDorsal.setHint("Dorsal (Ej: 12)");
        inputDorsal.setInputType(InputType.TYPE_CLASS_NUMBER);
        inputDorsal.setText(jugadorAEditar.getDorsal());

        // Spinner para las posiciones
        Spinner spinnerPosicion = new Spinner(this);
        String[] posiciones = {"Selecciona Posición", "Receptor", "Central", "Opuesto", "Libero", "Colocador"};
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, posiciones);
        spinnerPosicion.setAdapter(adapter);
        spinnerPosicion.setPadding(0, 30, 0, 30);

        // Seleccionamos la posición actual si existe
        if (!jugadorAEditar.getPosicion().isEmpty()) {
            for (int i = 0; i < posiciones.length; i++) {
                if (posiciones[i].equals(jugadorAEditar.getPosicion())) {
                    spinnerPosicion.setSelection(i);
                    break;
                }
            }
        }

        layout.addView(tvNombre);
        layout.addView(new TextView(this) {{ setText("Asignar Dorsal:"); }});
        layout.addView(inputDorsal);
        layout.addView(new TextView(this) {{ setText("Asignar Posición:"); }});
        layout.addView(spinnerPosicion);

        CheckBox cbCapitan = new CheckBox(this);
        cbCapitan.setText("Es el Capitán del equipo");
        cbCapitan.setChecked(jugadorAEditar.isCapitan());
        layout.addView(cbCapitan);

        builder.setView(layout);

        builder.setPositiveButton("Guardar Cambios", (dialog, which) -> {
            String dorsal = inputDorsal.getText().toString().trim();
            String posicion = spinnerPosicion.getSelectedItem().toString();
            boolean esCapitan = cbCapitan.isChecked();

            if (dorsal.isEmpty()) {
                Toast.makeText(this, "El dorsal es obligatorio", Toast.LENGTH_SHORT).show();
                return;
            }
            if (spinnerPosicion.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Debes seleccionar una posición", Toast.LENGTH_SHORT).show();
                return;
            }

            // Guardamos en la BD
            new Thread(() -> {
                // Si este es capitán, quitamos la capitanía al resto del equipo
                if (esCapitan) {
                    List<Jugador> team = db.jugadorDao().obtenerPorEquipo(currentEquipoId);
                    for (Jugador j : team) {
                        if (j.isCapitan()) {
                            j.setCapitan(false);
                            db.jugadorDao().actualizar(j);
                        }
                    }
                }
                
                jugadorAEditar.setDorsal(dorsal);
                jugadorAEditar.setPosicion(posicion);
                jugadorAEditar.setCapitan(esCapitan);
                db.jugadorDao().actualizar(jugadorAEditar);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Ficha actualizada correctamente", Toast.LENGTH_SHORT).show();
                    cargarJugadoresDesdeDB();
                });
            }).start();
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void mostrarOpcionesJugador(int index) {
        Jugador jugador = jugadores.get(index);
        String[] opciones = {"Editar", "Eliminar", "Asignar como capitán"};

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(jugador.getNombre());
        builder.setItems(opciones, (dialog, which) -> {
            if (which == 0) {
                // Editar
                mostrarDialogoJugador(jugador, index);
            } else if (which == 1) {
                // Eliminar
                db.jugadorDao().eliminar(jugador);
                cargarJugadoresDesdeDB();
            } else {
                // Asignar como capitán
                List<Jugador> todos = db.jugadorDao().obtenerTodos();
                for (Jugador j : todos) {
                    j.setCapitan(false);
                    db.jugadorDao().actualizar(j);
                }
                jugador.setCapitan(true);
                db.jugadorDao().actualizar(jugador);
                cargarJugadoresDesdeDB();
            }
        });
        builder.show();
    }

    private void cargarHistorialDesdeDB() {
        historialSets.clear();
        if (currentPartidoId != -1) {
            List<SetResultado> sets = db.partidoDao().obtenerSetsDePartido(currentPartidoId);
            for (SetResultado s : sets) {
                historialSets.add("SET " + s.getNumeroSet() + ": " + s.getPuntosLocal() + " - " + s.getPuntosVisitante());
            }
        }
        actualizarResumenPartido();
    }

    private void cargarJugadoresDesdeDB() {
        jugadores.clear();
        if (currentEquipoId != -1) {
            jugadores.addAll(db.jugadorDao().obtenerPorEquipo(currentEquipoId));
        }
        
        // Eliminada la carga de jugadores de prueba automática
        actualizarListaJugadores();
    }

    private void actualizarListaJugadores() {
        // Actualizar el contador
        TextView tvContador = findViewById(R.id.contadorJugadores);
        if (tvContador != null) {
            tvContador.setText(getString(R.string.jugadores_contador, jugadores.size()));
        }

        // Ordenar la lista: primero el capitán, luego por dorsal numérico
        jugadores.sort((j1, j2) -> {
            if (j1.isCapitan()) return -1;
            if (j2.isCapitan()) return 1;

            try {
                int d1 = Integer.parseInt(j1.getDorsal());
                int d2 = Integer.parseInt(j2.getDorsal());
                return Integer.compare(d1, d2);
            } catch (NumberFormatException e) {
                return j1.getDorsal().compareTo(j2.getDorsal());
            }
        });

        contenedorJugadores.removeAllViews();

        if (jugadores.isEmpty()) {
            textoSinJugadores.setVisibility(View.VISIBLE);
            contenedorJugadores.addView(textoSinJugadores);
            return;
        }

        textoSinJugadores.setVisibility(View.GONE);

        for (int i = 0; i < jugadores.size(); i++) {
            final int index = i;
            Jugador jugador = jugadores.get(i);
            
            // Contenedor principal de la fila
            LinearLayout rowContainer = new LinearLayout(this);
            rowContainer.setOrientation(LinearLayout.VERTICAL);
            rowContainer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Fila de datos
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(20, 24, 20, 24);
            row.setBackgroundResource(R.drawable.selector_jugador);
            row.setClickable(true);
            row.setFocusable(true);
            row.setOnClickListener(v -> mostrarOpcionesJugador(index));

            // Columna 1: Dorsal (Con fondo circular)
            TextView tvDorsal = new TextView(this);
            tvDorsal.setText(jugador.getDorsal());
            tvDorsal.setTextSize(14);
            tvDorsal.setTextColor(Color.parseColor("#6200EE")); // Color principal
            tvDorsal.setGravity(android.view.Gravity.CENTER);
            tvDorsal.setTypeface(null, Typeface.BOLD);
            tvDorsal.setBackgroundResource(R.drawable.fondo_dorsal);
            
            LinearLayout.LayoutParams lpDorsal = new LinearLayout.LayoutParams(80, 80);
            lpDorsal.setMargins(0, 0, 24, 0);
            tvDorsal.setLayoutParams(lpDorsal);

            // Columna 2: Nombre
            TextView tvNombre = new TextView(this);
            String nombreTexto = jugador.getNombre();
            if (jugador.isCapitan()) {
                nombreTexto = getString(R.string.nombre_capitan, nombreTexto);
                tvNombre.setTypeface(null, Typeface.BOLD);
            }
            tvNombre.setText(nombreTexto);
            tvNombre.setTextSize(16);
            tvNombre.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            tvNombre.setTextColor(Color.BLACK);

            // Columna 3: Posición
            TextView tvPosicion = new TextView(this);
            tvPosicion.setText(jugador.getPosicion());
            tvPosicion.setTextSize(13);
            tvPosicion.setTextColor(Color.GRAY);
            tvPosicion.setAlpha(0.8f);

            row.addView(tvDorsal);
            row.addView(tvNombre);
            row.addView(tvPosicion);

            rowContainer.addView(row);

            // Línea separadora sutil (No la ponemos en el último elemento)
            if (i < jugadores.size() - 1) {
                View divider = new View(this);
                LinearLayout.LayoutParams lpDivider = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2);
                lpDivider.setMargins(100, 0, 20, 0); // La línea empieza después del dorsal
                divider.setLayoutParams(lpDivider);
                divider.setBackgroundColor(Color.parseColor("#EEEEEE"));
                rowContainer.addView(divider);
            }

            contenedorJugadores.addView(rowContainer);
        }
    }
}