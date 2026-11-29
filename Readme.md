# TricliniUM — Gestión y promoción de restaurantes

Proyecto desarrollado para la asignatura **AADD**. Implementa el servicio `ServicioRestaurantes` para la gestión de restaurantes, su oferta gastronómica y la consulta por parte de los clientes, incluyendo la integración con una API externa para obtener puntos de interés cercanos.

## 👥 Autores
- **Álvaro Lara Lara** (Usuario GitHub: alvarolara2005boop)
- **Víctor Manuel Pérez Castillo** (Usuario GitHub: victorpc64)

## 🛠️ Tecnologías utilizadas
| Capa | Tecnología |
|---|---|
| Lenguaje | Java 11 |
| Build | Maven 3.6+ |
| Persistencia | JPA 2.2 + Hibernate 5.6 |
| Base de datos | MySQL 8 |
| API externa | GeoNames `findNearbyWikipedia` (procesado con **DOM XML**) |
| Capa web | JSF 2.3 (Mojarra) + PrimeFaces 10 |
| Servidor | Apache Tomcat 9 (o similar compatible con Servlet 3.1) |

## ⚙️ Requisitos previos

Antes de ejecutar el proyecto, asegúrate de tener instalado y configurado:
1. **Java JDK 11** o superior.
2. **Maven 3.6+**.
3. **MySQL Server 8** en ejecución en el puerto `3306`.
4. Una cuenta de **GeoNames** con el webservice gratuito habilitado.

## 🚀 Configuración y Ejecución

### 1. Base de Datos (MySQL 8)
Abre MySQL Workbench o tu cliente de consola y crea la base de datos con el nombre exigido por el enunciado (ajusta los apellidos):

```sql
CREATE DATABASE tricliniumLaraLara
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

### 2. Configuración de JPA
Edita el archivo src/main/resources/META-INF/persistence.xml para indicar tus credenciales de MySQL:

```xml
<property name="javax.persistence.jdbc.url" 
          value="jdbc:mysql://localhost:3306/tricliniumLaraLara?useSSL=false&amp;serverTimezone=UTC&amp;allowPublicKeyRetrieval=true"/>
<property name="javax.persistence.jdbc.user" value="root"/>
<property name="javax.persistence.jdbc.password" value="FacultadInfo12"/>
```

### 3. Cuenta GeoNames
Para que funcione la asignación de puntos de interés, la cuenta debe tener habilitado el webservice gratuito:
```java
private static final String GEONAMES_USER = "alvaro.laral";
```

### 🧭 Uso de la aplicación web
- Acceso: en index.xhtml, introduce un nombre de usuario y selecciona rol (Propietario o Cliente). El rol determina las funcionalidades disponibles.

- Rol Propietario:

Mis Restaurantes: lista los restaurantes cuyo propietario coincide con el usuario.

Crear Restaurante: formulario completo; el sistema asigna el propietario actual.

Añadir Plato: da de alta un plato en la carta de un restaurante por su ID.

- Rol Cliente:

Buscar Restaurantes: filtros por texto (nombre), tipo de cocina y precio medio máximo.

Buscar Platos: selecciona un restaurante y filtra por texto, categoría y precio máximo.

Cerrar sesión: menú superior → Opciones → Cerrar Sesión. Es obligatorio cerrar sesión para cambiar de rol.

### Estructura del proyecto
```text
tricliniumLaraLara/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/
    │   │   ├── modelo/         # Entidades (Restaurante, Plato, PuntoInteres, TipoCocina)
    │   │   ├── repositorio/    # Interfaces + implementaciones AdHoc y JPA
    │   │   ├── fuentes/        # Cliente GeoNames (FuentePuntosInteresGeoNames)
    │   │   ├── servicio/       # Lógica de negocio (ServicioRestaurantes)
    │   │   ├── web/            # Managed Beans JSF (SesionBean, RestauranteWebBean)
    │   │   └── test/           # Programa de pruebas
    │   └── resources/
    │       └── META-INF/
    │           └── persistence.xml
    └── main/webapp/
        ├── index.xhtml
        ├── dashboard.xhtml
        └── WEB-INF/
            └── web.xml
``` 
### Decisiones de diseño aplicadas
Inversión de Dependencias (DIP): ServicioRestaurantesImpl depende de las interfaces RepositorioRestaurantes, RepositorioPlatos y FuentePuntosInteres, recibidas por constructor. No conoce implementaciones concretas.

Patrón Repositorio: interfaces que abstraen el acceso a datos y permiten intercambiar la fuente de persistencia sin tocar la lógica de negocio.

Repositorio AdHoc: implementación en memoria (HashMap) para pruebas rápidas y aislamiento de la BD.

Patrón Servicio: ServicioRestaurantesImpl actúa como fachada que orquesta repositorios y fuente externa, aplicando validaciones y reglas de negocio.

Integración con API externa: se usa DocumentBuilderFactory (API DOM de Java) para procesar el XML de GeoNames, sin librerías de parseo de terceros. Se desactiva disallow-doctype-decl para prevenir XXE.

Persistencia JPA 2.2: entidades Restaurante, Plato (relación @OneToMany con cascade=ALL y orphanRemoval) y PuntoInteres (@Embeddable dentro de @ElementCollection).

Control de errores: todas las operaciones validan parámetros (max > 0, IDs existentes, etc.) y lanzan IllegalArgumentException o RepositorioException sin modificar los datos almacenados.

Capa web: managed beans con @ViewScoped / @SessionScoped, navegación con faces-redirect=true, y uso intensivo de componentes PrimeFaces (p:accordionPanel, p:dataTable, p:menubar, p:commandButton, p:selectOneMenu…).

## Pruebas incluidas
El programa principal (test.Programa) ejecuta una batería de pruebas que cubre:

- Alta de restaurantes y platos.

- Asignación de puntos de interés mediante GeoNames.

- Modificación de datos (restaurantes y platos).

- Inclusión/exclusión de platos de la carta.

- Búsqueda de restaurantes con múltiples filtros combinados.

- Filtrado de la carta por precio, categoría y texto.

- Casos de error: IDs inexistentes, parámetros inválidos (max <= 0), etc.


