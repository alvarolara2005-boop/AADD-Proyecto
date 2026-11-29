package repositorio;

import modelo.Plato;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.List;

public class RepositorioPlatosJPA extends AbstractRepositorioJPA<Plato, String> implements RepositorioPlatos {

	public RepositorioPlatosJPA() {
		super(Plato.class);
	}

	@Override
	protected String getId(Plato p) {
		return p.getId();
	}

	@Override
	public List<Plato> getByRestaurante(String restauranteId) throws RepositorioException {
		return ejecutarConsulta("SELECT p FROM Plato p WHERE p.restaurante.id = :rid", "rid", restauranteId);
	}

	@Override
	public List<Plato> getExcluidosByRestaurante(String restauranteId) throws RepositorioException {
		EntityManager em = getEM();
		try {
			TypedQuery<Plato> q = em.createQuery(
					"SELECT p FROM Plato p WHERE p.restaurante.id = :rid AND p.enCarta = false", Plato.class);
			q.setParameter("rid", restauranteId);
			return q.getResultList();
		} finally {
			em.close();
		}
	}
}