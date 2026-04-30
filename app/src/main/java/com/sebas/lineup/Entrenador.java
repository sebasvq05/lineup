package com.sebas.lineup;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import java.io.Serializable;

@Entity(tableName = "entrenadores")
public class Entrenador implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String nombre;

    public Entrenador(String nombre) {
        this.nombre = nombre;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
