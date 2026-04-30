package com.sebas.lineup;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "jugadores")
public class Jugador implements Serializable {
    
    @PrimaryKey(autoGenerate = true)
    private int id;
    
    private String nombre;
    private String dorsal = ""; // Ahora opcional al inicio
    private String posicion = ""; // Ahora opcional al inicio
    private boolean capitan = false;
    private int equipoId = -1; // -1 significa "Sin Equipo"

    // Constructor completo para Room
    public Jugador(String nombre, String dorsal, String posicion, int equipoId) {
        this.nombre = nombre;
        this.dorsal = dorsal;
        this.posicion = posicion;
        this.equipoId = equipoId;
    }

    // Constructor simplificado para el Admin (Solo nombre)
    @Ignore
    public Jugador(String nombre) {
        this.nombre = nombre;
        this.dorsal = "";
        this.posicion = "Sin asignar";
        this.equipoId = -1;
    }

    // Getters y Setters necesarios para Room
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDorsal() { return dorsal; }
    public void setDorsal(String dorsal) { this.dorsal = dorsal; }

    public String getPosicion() { return posicion; }
    public void setPosicion(String posicion) { this.posicion = posicion; }

    public boolean isCapitan() { return capitan; }
    public void setCapitan(boolean capitan) { this.capitan = capitan; }

    public int getEquipoId() { return equipoId; }
    public void setEquipoId(int equipoId) { this.equipoId = equipoId; }
}
