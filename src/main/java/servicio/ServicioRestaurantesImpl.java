package servicio;

import fuentes.FuentePuntosInteres;
import modelo.*;
import repositorio.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ServicioRestaurantesImpl implements ServicioRestaurantes {

	private final RepositorioRestaurantes repoRestaurantes;
	private final FuentePuntosInteres fuentePuntos;

	public ServicioRestaurantesImpl(RepositorioRestaurantes rr, FuentePuntosInteres fp) {
		this.repoRestaurantes = rr;
		this.fuentePuntos = fp;
	}

	// ===================== VALIDACIONES =====================

	private void validarTextoObligatorio(String valor, String campo) {
		if (valor == null || valor.trim().isEmpty())
			throw new IllegalArgumentException("El campo '" + campo + "' es obligatorio");
	}

	private void validarCoordenadas(double lat, double lng) {
		if (lat < -90 || lat > 90)
			throw new IllegalArgumentException("Latitud fuera de rango [-90, 90]: " + lat);
		if (lng < -180 || lng > 180)
			throw new IllegalArgumentException("Longitud fuera de rango [-180, 180]: " + lng);
	}

	private void validarPrecio(double precio) {
		if (precio < 0)
			throw new IllegalArgumentException("El precio no puede ser negativo: " + precio);
	}

	private void validarId(String id, String campo) {
		validarTextoObligatorio(id, campo);
	}

	// ===================== OPERACIONES =====================

	@Override
	public String altaRestaurante(String nombre, String propietario, String telefono, String direccion, double longitud,
			double latitud, String descripcion, TipoCocina tipoCocina, String horario) throws Exception {

		validarTextoObligatorio(nombre, "nombre");
		validarTextoObligatorio(propietario, "propietario");
		validarTextoObligatorio(direccion, "direccion");
		validarCoordenadas(latitud, longitud);
		if (tipoCocina == null)
			throw new IllegalArgumentException("El tipo de cocina es obligatorio");

		Restaurante r = new Restaurante(nombre, propietario, telefono, direccion, longitud, latitud, descripcion,
				tipoCocina, horario);
		return repoRestaurantes.add(r);
	}

	@Override
	public void asignarPuntosInteres(String restauranteId, int max) throws Exception {
		validarId(restauranteId, "restauranteId");
		if (max <= 0)
			throw new IllegalArgumentException("max debe ser > 0");

		Restaurante r = repoRestaurantes.getById(restauranteId);
		List<PuntoInteres> puntos = fuentePuntos.getPuntosCercanos(r.getLatitud(), r.getLongitud(), max);

		// Garantizamos orden por distancia y recortamos a max
		puntos = puntos.stream().sorted(Comparator.comparingDouble(PuntoInteres::getDistancia)).limit(max)
				.collect(Collectors.toList());

		// Guardamos en una List ordenada (la entidad usa List + @OrderBy)
		r.setPuntosInteres(new ArrayList<>(puntos));
		repoRestaurantes.update(r);
	}

	@Override
	public void modificarRestaurante(String id, String horario, String telefono, String descripcion, String direccion,
			Double longitud, Double latitud) throws Exception {

		validarId(id, "id");

		// si una coordenada viene null, la otra también
		if ((longitud == null) != (latitud == null))
			throw new IllegalArgumentException("Debe indicar longitud y latitud juntas, o ninguna de las dos");

		Restaurante r = repoRestaurantes.getById(id);

		if (horario != null) {
			validarTextoObligatorio(horario, "horario");
			r.setHorario(horario);
		}
		if (telefono != null) {
			validarTextoObligatorio(telefono, "telefono");
			r.setTelefono(telefono);
		}
		if (descripcion != null) {
			validarTextoObligatorio(descripcion, "descripcion");
			r.setDescripcion(descripcion);
		}
		if (direccion != null) {
			validarTextoObligatorio(direccion, "direccion");
			r.setDireccion(direccion);
		}

		if (longitud != null && latitud != null) {
			validarCoordenadas(latitud, longitud);
			r.setLongitud(longitud);
			r.setLatitud(latitud);
			// Cambio de coordenadas => se eliminan los puntos de interés
			r.setPuntosInteres(new ArrayList<>());
		}
		repoRestaurantes.update(r);
	}

	@Override
	public Restaurante recuperarRestaurante(String id) throws Exception {
		validarId(id, "id");
		return repoRestaurantes.getById(id);
	}

	@Override
	public String altaPlato(String restauranteId, String nombre, String descripcion, String categoria, double precio)
			throws Exception {

		validarId(restauranteId, "restauranteId");
		validarTextoObligatorio(nombre, "nombre");
		validarTextoObligatorio(categoria, "categoria");
		validarPrecio(precio);

		Restaurante r = repoRestaurantes.getById(restauranteId);
		Plato p = new Plato(nombre, descripcion, precio, categoria);
		p.setRestaurante(r);
		r.getCarta().add(p);
		repoRestaurantes.update(r);
		return p.getId();
	}

	@Override
	public void modificarPlato(String restauranteId, String platoId, String nombre, String descripcion,
			String categoria, Double precio) throws Exception {

		validarId(restauranteId, "restauranteId");
		validarId(platoId, "platoId");

		Restaurante r = repoRestaurantes.getById(restauranteId);
		Plato p = r.getCarta().stream().filter(x -> x.getId().equals(platoId)).findFirst()
				.orElseThrow(() -> new RepositorioException("Plato no encontrado: " + platoId));

		if (nombre != null) {
			validarTextoObligatorio(nombre, "nombre");
			p.setNombre(nombre);
		}
		if (descripcion != null) {
			validarTextoObligatorio(descripcion, "descripcion");
			p.setDescripcion(descripcion);
		}
		if (categoria != null) {
			validarTextoObligatorio(categoria, "categoria");
			p.setCategoria(categoria);
		}
		if (precio != null) {
			validarPrecio(precio);
			p.setPrecio(precio);
		}
		repoRestaurantes.update(r);
	}

	@Override
	public void modificarEstadoPlato(String restauranteId, String platoId, boolean enCarta) throws Exception {
		validarId(restauranteId, "restauranteId");
		validarId(platoId, "platoId");

		Restaurante r = repoRestaurantes.getById(restauranteId);
		Plato p = r.getCarta().stream().filter(x -> x.getId().equals(platoId)).findFirst()
				.orElseThrow(() -> new RepositorioException("Plato no encontrado: " + platoId));
		p.setEnCarta(enCarta);
		repoRestaurantes.update(r);
	}

	@Override
	public List<Plato> recuperarPlatosExcluidos(String restauranteId) throws Exception {
		validarId(restauranteId, "restauranteId");
		Restaurante r = repoRestaurantes.getById(restauranteId);
		return r.getCarta().stream().filter(p -> !p.isEnCarta()).collect(Collectors.toList());
	}

	@Override
	public List<RestauranteResumen> buscarRestaurantes(String nombre, String tipoCocina, Double precioMax,
			String direccion) throws Exception {

		if (precioMax != null && precioMax < 0)
			throw new IllegalArgumentException("precioMax no puede ser negativo");

		// Delegamos la búsqueda en JPQL al repositorio cuando hay filtro simple,
		// y combinamos en memoria solo cuando hay varios criterios simultáneos.
		List<Restaurante> todos = repoRestaurantes.getAll();

		return todos.stream().filter(r -> nombre == null || r.getNombre().toLowerCase().contains(nombre.toLowerCase()))
				.filter(r -> tipoCocina == null || r.getTipoCocina().name().equalsIgnoreCase(tipoCocina))
				.filter(r -> direccion == null || r.getDireccion().toLowerCase().contains(direccion.toLowerCase()))
				.filter(r -> {
					if (precioMax == null)
						return true;
					double pm = r.getPrecioMedio();
					return pm >= 0 && pm <= precioMax;
				}).map(r -> new RestauranteResumen(r.getId(), r.getNombre(), r.getTipoCocina(), r.getDireccion(),
						r.getPrecioMedio()))
				.collect(Collectors.toList());
	}

	@Override
	public List<Plato> consultarCarta(String restauranteId, Double precioMax, String categoria, String texto)
			throws Exception {

		validarId(restauranteId, "restauranteId");
		if (precioMax != null && precioMax < 0)
			throw new IllegalArgumentException("precioMax no puede ser negativo");

		String catFiltro = (categoria == null || categoria.trim().isEmpty()) ? null : categoria.trim();
		String textoFiltro = (texto == null || texto.trim().isEmpty()) ? null : texto.trim().toLowerCase();

		Restaurante r = repoRestaurantes.getById(restauranteId);
		return r.getCarta().stream().filter(Plato::isEnCarta)
				.filter(p -> precioMax == null || p.getPrecio() <= precioMax)
				.filter(p -> catFiltro == null || p.getCategoria().equalsIgnoreCase(catFiltro))
				.filter(p -> textoFiltro == null || p.getNombre().toLowerCase().contains(textoFiltro)
						|| p.getDescripcion().toLowerCase().contains(textoFiltro))
				.collect(Collectors.toList());
	}

	@Override
	public List<Restaurante> getRestaurantesPropietario(String propietario) throws Exception {
		validarTextoObligatorio(propietario, "propietario");
		return repoRestaurantes.getByPropietario(propietario);
	}
}