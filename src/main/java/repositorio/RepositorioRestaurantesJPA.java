package repositorio;

import modelo.Restaurante;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

public class RepositorioRestaurantesJPA extends AbstractRepositorioJPA<Restaurante, String>
		implements RepositorioRestaurantes {

	public RepositorioRestaurantesJPA() {
		super(Restaurante.class);
	}

	@Override
	protected String getId(Restaurante r) {
		return r.getId();
	}

	@Override
	public List<Restaurante> getAll() throws RepositorioException {
		return ejecutarConsulta("SELECT DISTINCT r FROM Restaurante r", null, null);
	}

	@Override
	public List<Restaurante> getByNombre(String nombre) throws RepositorioException {
		return ejecutarConsulta("SELECT r FROM Restaurante r WHERE LOWER(r.nombre) LIKE :n", "n",
				"%" + nombre.toLowerCase() + "%");
	}

	@Override
	public List<Restaurante> getByTipoCocina(String tipo) throws RepositorioException {
		return ejecutarConsulta("SELECT r FROM Restaurante r WHERE UPPER(r.tipoCocina) = UPPER(:t)", "t", tipo);
	}

	@Override
	public List<Restaurante> getByDireccion(String direccion) throws RepositorioException {
		return ejecutarConsulta("SELECT r FROM Restaurante r WHERE LOWER(r.direccion) LIKE :d", "d",
				"%" + direccion.toLowerCase() + "%");
	}

	@Override
	public List<Restaurante> getByPropietario(String propietario) throws RepositorioException {
		return ejecutarConsulta("SELECT r FROM Restaurante r WHERE LOWER(r.propietario) = LOWER(:p)", "p", propietario);
	}

	/**
	 * El precio medio no es una columna persistida (se calcula en memoria a partir
	 * de la carta). Para poder filtrar en JPQL usamos una subconsulta con AVG. Los
	 * restaurantes sin platos en carta no cumplen el filtro (precio medio < 0).
	 */
	@Override
	public List<Restaurante> getByPrecioMedioMax(double precioMax) throws RepositorioException {
		EntityManager em = getEM();
		try {
			TypedQuery<Restaurante> q = em.createQuery(
					"SELECT r FROM Restaurante r " + "WHERE (SELECT AVG(p.precio) FROM Plato p "
							+ "       WHERE p.restaurante = r AND p.enCarta = true) <= :max "
							+ "AND EXISTS (SELECT p2 FROM Plato p2 WHERE p2.restaurante = r AND p2.enCarta = true)",
					Restaurante.class);
			q.setParameter("max", precioMax);
			return q.getResultList();
		} finally {
			em.close();
		}
	}
}