package com.sebas.lineup;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface EquipoDao {
    @Insert
    void insertar(Equipo equipo);

    @Update
    void actualizar(Equipo equipo);

    @Delete
    void eliminar(Equipo equipo);

    @Query("SELECT * FROM equipos")
    List<Equipo> obtenerTodos();

    @Query("SELECT * FROM equipos WHERE entrenadorId = :entrenadorId")
    List<Equipo> obtenerPorEntrenador(int entrenadorId);

    @Query("SELECT * FROM equipos WHERE id = :id")
    Equipo obtenerPorId(int id);

    @Query("DELETE FROM equipos")
    void borrarTodo();
}