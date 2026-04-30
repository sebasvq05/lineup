package com.sebas.lineup;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import java.util.List;

@Dao
public interface EntrenadorDao {
    @Insert
    long insertar(Entrenador entrenador);

    @Update
    void actualizar(Entrenador entrenador);

    @Delete
    void eliminar(Entrenador entrenador);

    @Query("SELECT * FROM entrenadores")
    List<Entrenador> obtenerTodos();
    
    @Query("SELECT * FROM entrenadores WHERE id = :id")
    Entrenador obtenerPorId(int id);
}
