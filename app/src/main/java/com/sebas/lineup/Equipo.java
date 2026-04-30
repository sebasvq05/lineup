package com.sebas.lineup;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "equipos")
public class Equipo implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nombre;
    private int entrenadorId; // El "dueño" del equipo

    public Equipo(String nombre, int entrenadorId) {
        this.nombre = nombre;
        this.entrenadorId = entrenadorId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(int entrenadorId) { this.entrenadorId = entrenadorId; }
}