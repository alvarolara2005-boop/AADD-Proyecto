package repositorio;

import modelo.Restaurante;
import java.util.List;

public interface RepositorioRestaurantes {
	String add(Restaurante r) throws RepositorioException;

	void update(Restaurante r) throws RepositorioException;

	void delete(Restaurante r) throws RepositorioException;

	Restaurante getById(String id) throws RepositorioException;

	List<Restaurante> getAll() throws RepositorioException;

	// Búsquedas AdHoc
	List<Restaurante> getByNombre(String nombre) throws RepositorioException;

	List<Restaurante> getByTipoCocina(String tipo) throws RepositorioException;

	List<Restaurante> getByPrecioMedioMax(double precioMax) throws RepositorioException;

	List<Restaurante> getByDireccion(String direccion) throws RepositorioException;

	List<Restaurante> getByPropietario(String propietario) throws RepositorioException;

	/**
	 * Búsqueda combinada con criterios opcionales. Todos los parámetros pueden ser
	 * null. Devuelve los restaurantes que cumplen TODOS los criterios indicados.
	 */
	List<Restaurante> buscar(String nombre, String tipoCocina, Double precioMax, String direccion)
			throws RepositorioException;

	/** Libera recursos (solo aplica a implementaciones con recursos externos). */
	void close();
}