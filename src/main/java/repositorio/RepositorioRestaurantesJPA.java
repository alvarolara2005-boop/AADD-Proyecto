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
	 * El precio medio no es una columna persistida (se calcula a partir de la
	 * carta). Para filtrar en JPQL usamos una subconsulta con AVG. Los restaurantes
	 * sin platos en carta no cumplen el filtro.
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

	/**
	 * Búsqueda combinada mediante JPQL dinámica. Solo se añaden cláusulas para los
	 * criterios no nulos, de modo que todos los parámetros son opcionales.
	 */
	@Override
	public List<Restaurante> buscar(String nombre, String tipoCocina, Double precioMax, String direccion)
			throws RepositorioException {

		EntityManager em = getEM();
		try {
			StringBuilder jpql = new StringBuilder("SELECT DISTINCT r FROM Restaurante r WHERE 1=1");

			if (nombre != null && !nombre.trim().isEmpty()) {
				jpql.append(" AND LOWER(r.nombre) LIKE :nombre");
			}
			if (direccion != null && !direccion.trim().isEmpty()) {
				jpql.append(" AND LOWER(r.direccion) LIKE :direccion");
			}
			if (tipoCocina != null && !tipoCocina.trim().isEmpty()) {
				jpql.append(" AND UPPER(r.tipoCocina) = UPPER(:tipoCocina)");
			}
			if (precioMax != null) {
				jpql.append(" AND (SELECT AVG(p.precio) FROM Plato p ")
						.append("      WHERE p.restaurante = r AND p.enCarta = true) <= :precioMax")
						.append(" AND EXISTS (SELECT p2 FROM Plato p2 ")
						.append("             WHERE p2.restaurante = r AND p2.enCarta = true)");
			}

			TypedQuery<Restaurante> q = em.createQuery(jpql.toString(), Restaurante.class);

			if (nombre != null && !nombre.trim().isEmpty()) {
				q.setParameter("nombre", "%" + nombre.toLowerCase() + "%");
			}
			if (direccion != null && !direccion.trim().isEmpty()) {
				q.setParameter("direccion", "%" + direccion.toLowerCase() + "%");
			}
			if (tipoCocina != null && !tipoCocina.trim().isEmpty()) {
				q.setParameter("tipoCocina", tipoCocina);
			}
			if (precioMax != null) {
				q.setParameter("precioMax", precioMax);
			}

			return q.getResultList();
		} finally {
			em.close();
		}
	}
}