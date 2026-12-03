package edu.poo.gimnasio.repository;

import java.util.List;

/**
 * Operaciones básicas disponibles para cualquier recurso de la API.
 *
 * @param <T> tipo del modelo que administra el repositorio
 */
public interface CrudRepository<T> {

    /**
     * @return todos los registros del recurso
     */
    List<T> listar();

    /**
     * @param id identificador del registro
     * @return el registro encontrado
     */
    T buscarPorId(int id);

    /**
     * @param entidad datos del nuevo registro
     * @return el registro creado, con su id
     */
    T crear(T entidad);

    /**
     * @param id      identificador del registro a reemplazar
     * @param entidad nuevos datos
     * @return el registro actualizado
     */
    T actualizar(int id, T entidad);

    /**
     * @param id identificador del registro a eliminar
     */
    void eliminar(int id);
}
