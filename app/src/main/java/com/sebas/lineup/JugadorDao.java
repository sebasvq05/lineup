package com.sebas.lineup;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface JugadorDao {
    @Insert
    void insertar(Jugador jugador);

    @Update
    void actualizar(Jugador jugador);

    @Delete
    void eliminar(Jugador jugador);

    @Query("SELECT * FROM jugadores")
    List<Jugador> obtenerTodos();

    @Query("SELECT * FROM jugadores WHERE equipoId = :equipoId")
    List<Jugador> obtenerPorEquipo(int equipoId);

    @Query("SELECT * FROM jugadores WHERE equipoId = -1")
    List<Jugador> obtenerSinEquipo();

    @Query("DELETE FROM jugadores")
    void borrarTodo();
}