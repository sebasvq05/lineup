package com.sebas.lineup;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "jugadores")
public class Jugador implements Serializable {
    
    @PrimaryKey
    @NonNull
    private String id = "";
    private String nombre;
    private String dorsal = "";
    private String posicion = "";
    private boolean capitan = false;
    private String equipoId = ""; // ID del equipo en Firestore
    private String usuarioId = ""; // UID del usuario si está vinculado

    // Constructor vacío requerido por Firestore
    public Jugador() {}

    public Jugador(String nombre, String dorsal, String posicion, String equipoId) {
        this.id = ""; // O un valor por defecto para evitar que sea nulo
        this.nombre = nombre;
        this.dorsal = dorsal;
        this.posicion = posicion;
        this.equipoId = equipoId;
    }

    public Jugador(String nombre) {
        this.id = ""; // O un valor por defecto
        this.nombre = nombre;
        this.dorsal = "";
        this.posicion = "Sin asignar";
        this.equipoId = "";
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDorsal() { return dorsal; }
    public void setDorsal(String dorsal) { this.dorsal = dorsal; }

    public String getPosicion() { return posicion; }
    public void setPosicion(String posicion) { this.posicion = posicion; }

    public boolean isCapitan() { return capitan; }
    public void setCapitan(boolean capitan) { this.capitan = capitan; }

    public String getEquipoId() { return equipoId; }
    public void setEquipoId(String equipoId) { this.equipoId = equipoId; }

    public String getUsuarioId() { return usuarioId; }
    public void setUsuarioId(String usuarioId) { this.usuarioId = usuarioId; }
}
