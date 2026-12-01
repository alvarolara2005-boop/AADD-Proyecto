# TricliniUM — Gestión y promoción de restaurantes

Proyecto desarrollado para la asignatura **AADD**. Implementa el servicio `ServicioRestaurantes` para la gestión de restaurantes, su oferta gastronómica y la consulta por parte de los clientes. Incluye persistencia con JPA, integración con GeoNames y una capa web desarrollada con JSF, Facelets y PrimeFaces.

## Autores

- **Álvaro Lara Lara** — GitHub: `alvarolara2005boop`
- **Víctor Manuel Pérez Castillo** — GitHub: `victorpc64`

## Tecnologías

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 11 |
| Gestión de dependencias y construcción | Maven 3.6+ |
| Persistencia | JPA 2.2 + Hibernate 5.6 |
| Base de datos | MySQL 8 |
| API externa | GeoNames `findNearbyWikipedia`, procesada mediante DOM XML |
| Presentación web | JSF 2.3 (Mojarra), Facelets y PrimeFaces 10 |
| Servidor web | Apache Tomcat 9 o compatible con Servlet 3.1 |

## Requisitos previos

Antes de compilar y ejecutar el proyecto, se necesita:

1. JDK 11.
2. Maven 3.6 o superior.
3. MySQL Server 8 en ejecución.
4. Una cuenta de GeoNames con el servicio web habilitado.
5. Un servidor compatible con la aplicación web, por ejemplo Apache Tomcat 9.

## Configuración y ejecución

### 1. Crear la base de datos

Crea el esquema requerido por el proyecto:

```sql
CREATE DATABASE tricliniumLaraLara
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

### 2. Configurar la conexión JPA

Edita `src/main/resources/META-INF/persistence.xml` y configura la URL, el usuario y la contraseña de MySQL según tu entorno. Por ejemplo:

```xml
<property name="javax.persistence.jdbc.url"
          value="jdbc:mysql://localhost:3306/tricliniumLaraLara?useSSL=false&amp;serverTimezone=UTC&amp;allowPublicKeyRetrieval=true"/>
<property name="javax.persistence.jdbc.user" value="TU_USUARIO"/>
<property name="javax.persistence.jdbc.password" value="TU_CONTRASEÑA"/>
```

**Seguridad:** no guardes contraseñas reales en el repositorio. Utiliza credenciales locales y, si alguna contraseña real se ha publicado en un commit o archivo compartido, cámbiala.

### 3. Configurar GeoNames

Configura el nombre de usuario de GeoNames utilizado por el cliente de la API en el punto de configuración correspondiente del proyecto. La cuenta debe tener habilitado el servicio web gratuito. No es necesario utilizar una cuenta personal concreta: cada entorno debe indicar sus propias credenciales.

La integración utiliza la operación `findNearbyWikipedia` y procesa la respuesta XML mediante la API DOM de Java.

### 4. Compilar y desplegar

Desde el directorio del proyecto, ejecuta:

```bash
mvn clean package
```

Despliega el WAR generado en el servidor compatible (por ejemplo, Tomcat 9) y arranca el servidor. Accede a la aplicación desde la dirección y el contexto configurados en el despliegue. La ruta concreta puede variar según la configuración del servidor.

## Uso de la aplicación web

La capa de presentación del ejercicio 2 está formada por `index.xhtml` y `dashboard.xhtml`.

### Acceso

En `index.xhtml`, introduce un nombre de usuario y selecciona uno de los dos roles disponibles: **Propietario** o **Cliente**. El acceso es una simulación de inicio de sesión: identifica el usuario y el perfil, pero no utiliza contraseña.

### Rol Propietario

- **Mis Restaurantes:** consulta los restaurantes cuyo propietario coincide con el nombre de usuario de la sesión.
- **Crear Restaurante:** registra un restaurante con sus datos de identificación, contacto, ubicación, descripción, horario y tipo de cocina. El usuario actual queda asociado como propietario.
- **Añadir Plato:** registra un plato en la carta de un restaurante a partir de su identificador, indicando nombre, precio, categoría y descripción.

### Rol Cliente

- **Buscar Restaurantes:** permite filtrar por texto (nombre y/o dirección), tipo de cocina y precio medio máximo.
- **Buscar Platos:** permite consultar la carta de un restaurante mediante su ID y filtrar los platos por texto (nombre y/o descripción), categoría y precio máximo.

### Cerrar sesión

En el menú superior, selecciona **Opciones → Cerrar Sesión**. Para cambiar de rol hay que cerrar la sesión e iniciar otra seleccionando el nuevo perfil.

Para obtener instrucciones detalladas y capturas de las pantallas, consulta [`docs/Manual_de_Usuario.md`](docs/Manual_de_Usuario.md).

## Estructura principal del proyecto

```text
tricliniumLaraLara/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   ├── modelo/
        │   ├── repositorio/
        │   ├── fuentes/
        │   ├── servicio/
        │   └── web/
        ├── resources/
        │   └── META-INF/
        │       └── persistence.xml
        └── webapp/
            ├── index.xhtml
            ├── dashboard.xhtml
            └── WEB-INF/
                └── web.xml
```

Los paquetes principales separan el modelo, el acceso a datos, la integración externa, la lógica de negocio y la capa web.

## Decisiones de diseño

- **Inversión de dependencias (DIP):** `ServicioRestaurantesImpl` depende de abstracciones de repositorios y de la fuente de puntos de interés, en lugar de acoplar la lógica de negocio a implementaciones concretas.
- **Patrón Repositorio:** abstrae el acceso a los datos y separa la persistencia de la lógica de negocio.
- **Repositorio AdHoc:** proporciona una implementación alternativa en memoria para pruebas y aislamiento de la base de datos.
- **Patrón Servicio:** `ServicioRestaurantesImpl` coordina repositorios y la fuente externa, y aplica las reglas y validaciones del dominio.
- **Capa de presentación:** los beans JSF gestionan la interacción y delegan la lógica de negocio en el servicio. La sesión mantiene el usuario y el rol; las vistas Facelets utilizan componentes PrimeFaces para formularios, navegación y tablas.
- **Control de errores:** las operaciones del servicio validan sus parámetros y condiciones de ejecución, comunicando los incumplimientos mediante excepciones.

## Funcionalidad del servicio y pruebas

El servicio contempla operaciones de alta, modificación y recuperación de restaurantes y platos; asignación de puntos de interés; inclusión y exclusión de platos de la carta; recuperación de platos excluidos; búsqueda de restaurantes y consulta filtrada de cartas.

El proyecto incluye un programa de pruebas del servicio que, según la implementación existente, permite comprobar operaciones funcionales y casos de error. Para ejecutarlo, utiliza la clase principal de pruebas incluida en el proyecto y la configuración de ejecución correspondiente al IDE o a Maven.

## Documentación

- [Manual de usuario del ejercicio 2](docs/Manual_de_Usuario.md): acceso, funcionalidades de propietario y cliente, cierre de sesión y capturas de la interfaz.
