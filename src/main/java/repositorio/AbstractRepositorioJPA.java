package repositorio;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import java.util.List;

/**
 * Implementación genérica de un repositorio JPA. Centraliza la gestión de
 * EntityManager, transacciones y CRUD básico.
 *
 * @param <T>  tipo de entidad
 * @param <ID> tipo del identificador
 */
public abstract class AbstractRepositorioJPA<T, ID> {

	protected final EntityManagerFactory emf;
	private final Class<T> claseEntidad;

	protected AbstractRepositorioJPA(Class<T> claseEntidad) {
		this.claseEntidad = claseEntidad;
		this.emf = Persistence.createEntityManagerFactory("tricliniumPU");
	}

	protected EntityManager getEM() {
		return emf.createEntityManager();
	}

	public String add(T entidad) throws RepositorioException {
		EntityManager em = getEM();
		try {
			em.getTransaction().begin();
			em.persist(entidad);
			em.getTransaction().commit();
			return getId(entidad);
		} catch (Exception e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new RepositorioException("Error al añadir " + claseEntidad.getSimpleName(), e);
		} finally {
			em.close();
		}
	}

	public void update(T entidad) throws RepositorioException {
		EntityManager em = getEM();
		try {
			em.getTransaction().begin();
			em.merge(entidad);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new RepositorioException("Error al actualizar " + claseEntidad.getSimpleName(), e);
		} finally {
			em.close();
		}
	}

	public void delete(T entidad) throws RepositorioException {
		EntityManager em = getEM();
		try {
			em.getTransaction().begin();
			T managed = em.find(claseEntidad, getId(entidad));
			if (managed != null)
				em.remove(managed);
			em.getTransaction().commit();
		} catch (Exception e) {
			if (em.getTransaction().isActive())
				em.getTransaction().rollback();
			throw new RepositorioException("Error al eliminar " + claseEntidad.getSimpleName(), e);
		} finally {
			em.close();
		}
	}

	public T getById(ID id) throws RepositorioException {
		EntityManager em = getEM();
		try {
			T entidad = em.find(claseEntidad, id);
			if (entidad == null)
				throw new RepositorioException(claseEntidad.getSimpleName() + " no encontrado: " + id);
			return entidad;
		} finally {
			em.close();
		}
	}

	protected List<T> ejecutarConsulta(String jpql, String nombreParam, Object valorParam) {
		EntityManager em = getEM();
		try {
			TypedQuery<T> q = em.createQuery(jpql, claseEntidad);
			if (nombreParam != null)
				q.setParameter(nombreParam, valorParam);
			return q.getResultList();
		} finally {
			em.close();
		}
	}

	/** Devuelve el identificador de la entidad. Cada subclase lo implementa. */
	protected abstract String getId(T entidad);

	public void close() {
		if (emf != null && emf.isOpen())
			emf.close();
	}
}