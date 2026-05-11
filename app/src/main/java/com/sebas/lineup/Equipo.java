package com.sebas.lineup;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "equipos")
public class Equipo implements Serializable {
    @PrimaryKey
    @NonNull
    private String id = "";
    private String nombre;
    private String entrenadorId; // UID de Firebase Auth del entrenador
    private String codigoInvitacion; // Para que los jugadores se unan

    public Equipo() {}

    public Equipo(String nombre, String entrenadorId, String codigoInvitacion) {
        this.nombre = nombre;
        this.entrenadorId = entrenadorId;
        this.codigoInvitacion = codigoInvitacion;
    }

    @NonNull
    public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEntrenadorId() { return entrenadorId; }
    public void setEntrenadorId(String entrenadorId) { this.entrenadorId = entrenadorId; }

    public String getCodigoInvitacion() { return codigoInvitacion; }
    public void setCodigoInvitacion(String codigoInvitacion) { this.codigoInvitacion = codigoInvitacion; }
}
