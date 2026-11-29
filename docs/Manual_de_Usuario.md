# Manual de usuario — TricliniUM (Ejercicio 2)

## 1. Introducción

TricliniUM es una aplicación web para la gestión y consulta de restaurantes y de su oferta gastronómica. En este ejercicio se incorpora la capa de presentación mediante **JSF 2.3**, vistas **Facelets** y componentes **PrimeFaces 10**.

El acceso simula un inicio de sesión mediante un nombre de usuario y la selección de un rol. La aplicación dispone de dos perfiles:

- **Propietario:** puede consultar los restaurantes asociados a su nombre de usuario, registrar restaurantes y añadir platos a sus cartas.
- **Cliente:** puede buscar restaurantes y consultar y filtrar los platos de la carta de un restaurante.

La navegación y el rol seleccionado se mantienen durante la sesión. La interfaz agrupa las operaciones en secciones desplegables para facilitar su localización y utiliza tablas para presentar los resultados.

## 2. Acceso a la aplicación

![Pantalla de acceso a TricliniUM](capturas/acceso.png)

En `index.xhtml`:

1. Introduce un nombre de usuario.
2. Selecciona el rol **Propietario** o **Cliente**.
3. Pulsa **Entrar**.

El nombre de usuario y el rol determinan las funcionalidades disponibles durante la sesión. Se trata de un acceso simulado para identificar el perfil de uso; no solicita contraseña ni constituye un sistema de autenticación real.

## 3. Funcionalidades del propietario

Al acceder como propietario, el panel principal muestra las opciones de gestión. El propietario debe utilizar el mismo nombre de usuario con el que se registraron sus restaurantes para que aparezcan asociados a su perfil.

### 3.1. Consultar mis restaurantes

![Listado de restaurantes del propietario](capturas/mis-restaurantes.png)

Despliega **Mis Restaurantes** y pulsa **Cargar mis restaurantes**. Se mostrará el listado de restaurantes cuyo propietario coincide con el usuario de la sesión.

La tabla permite consultar el identificador, el nombre, la dirección y el tipo de cocina de cada restaurante.

### 3.2. Crear un restaurante

![Formulario para crear un restaurante](capturas/crear-restaurante.png)

Despliega **Crear Restaurante** y completa los campos del formulario:

- Nombre.
- Teléfono.
- Dirección.
- Tipo de cocina.
- Descripción.
- Horario.
- Latitud y longitud.

Pulsa **Crear Restaurante** para registrar el establecimiento. El propietario se asigna utilizando el nombre de usuario de la sesión, por lo que no es necesario introducirlo manualmente.

### 3.3. Añadir un plato

![Formulario para añadir un plato](capturas/anadir-plato.png)

Despliega **Añadir Plato** e introduce:

- **ID del restaurante:** identificador del restaurante al que se añadirá el plato.
- **Nombre del plato.**
- **Precio.**
- **Categoría.**
- **Descripción.**

Pulsa **Añadir Plato** para incorporar el plato a la carta del restaurante indicado. Es necesario utilizar un identificador de restaurante válido.

## 4. Funcionalidades del cliente

Al acceder con el rol cliente, el panel principal ofrece las opciones de búsqueda. Los resultados se presentan en tablas para facilitar su consulta.

### 4.1. Buscar restaurantes

![Buscador y resultados de restaurantes](capturas/buscar-restaurantes.png)

Despliega **Buscar Restaurantes**. Puedes combinar los siguientes criterios:

- **Texto:** busca coincidencias en el nombre y/o la dirección del restaurante.
- **Cocina:** permite seleccionar un tipo de cocina.
- **Precio medio máximo:** limita los resultados a restaurantes cuyo precio medio no supere el valor indicado.

Pulsa **Buscar** para mostrar los restaurantes que cumplen los criterios introducidos. Los filtros son opcionales; si no se especifica ninguno, la búsqueda puede devolver todos los restaurantes.

La tabla muestra el identificador, el nombre, el tipo de cocina, la dirección y el precio medio. El precio medio se calcula a partir de los platos que están incluidos en la carta.

### 4.2. Buscar platos de un restaurante

![Buscador y resultados de platos](capturas/buscar-platos.png)

Despliega **Buscar Platos** y te saldra un menú con el texto elige restaurante de los restaurantes que se han creado hasta el momento, elige uno. Puedes combinar los siguientes filtros:

- **Texto:** busca coincidencias en el nombre y/o la descripción del plato.
- **Categoría:** limita los resultados a la categoría indicada.
- **Precio máximo:** muestra platos cuyo precio sea menor o igual al valor indicado.

Pulsa **Buscar Platos** para consultar los resultados. Si no se indican filtros adicionales, se muestra la carta disponible del restaurante seleccionado.

La tabla presenta el identificador, el nombre, la descripción, el precio y la categoría de cada plato. La consulta se realiza sobre los platos incluidos actualmente en la carta.

## 5. Cerrar sesión y cambiar de rol

Para terminar la sesión, abre el menú superior **Opciones** y selecciona **Cerrar Sesión**. La aplicación invalida la sesión actual y vuelve a la pantalla de acceso.

Para cambiar de rol, es necesario cerrar primero la sesión e iniciar una nueva seleccionando el otro perfil. De este modo, un usuario que haya entrado como cliente no tendrá disponibles las operaciones del propietario, y viceversa.

## 6. Decisiones de diseño e interfaz

- **Separación de responsabilidades:** la capa web utiliza beans JSF para gestionar la interacción y delega las operaciones de negocio en `ServicioRestaurantes`.
- **Gestión de sesión:** el bean de sesión conserva la identidad de usuario y el rol durante la navegación.
- **Organización de las operaciones:** `p:accordionPanel` agrupa las funcionalidades relacionadas en el panel principal.
- **Presentación de resultados:** `p:dataTable` permite consultar los datos de restaurantes y platos de forma tabular.
- **Componentes de interacción:** se emplean componentes PrimeFaces, como botones, menús, campos y selectores, junto con los componentes estándar de JSF.
- **Control de acceso por rol:** las opciones disponibles en la interfaz dependen del rol seleccionado al entrar en la aplicación.

Las capturas incluidas corresponden a las pantallas de acceso, gestión del propietario y búsqueda del cliente.
