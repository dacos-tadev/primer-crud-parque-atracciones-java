# Gestión de Parque de Atracciones

Aplicación de escritorio en **Java Swing** para gestionar las atracciones de un parque (alta, consulta, modificación y baja). Permite cambiar en caliente entre dos motores de persistencia —**MySQL** (JDBC + pool HikariCP) y **ObjectDB** (base de datos orientada a objetos vía JPA)— sin tocar la interfaz, gracias al patrón DAO.

Proyecto académico del módulo de Programación (CFGS Desarrollo de Aplicaciones Web).

![Ventana principal](docs/capturas/ventana-principal.png)

## Funcionalidades

- CRUD completo con validación de formularios (longitudes y rangos alineados con el esquema SQL).
- Búsqueda en tiempo real y filtros por tipo, capacidad y precio.
- Selector de base de datos: MySQL ↔ ObjectDB.
- Exportación de la vista filtrada a CSV (compatible con Excel).
- Estadísticas: capacidad por zona, ingresos por ciclo, precio medio por tipo y rentabilidad.

<img src="docs/capturas/estadisticas.png" alt="Ventana de estadísticas" width="520">

## Stack

| Capa | Tecnología |
|---|---|
| Lenguaje | Java 17 |
| Interfaz | Swing (patrón MVC) |
| Persistencia relacional | MySQL 8 · JDBC · HikariCP |
| Persistencia OO | ObjectDB 2.9 · Jakarta Persistence (JPA) |
| Tests | JUnit 5 |
| Build | Maven |

## Arquitectura

```
src/main/java/es/parque/
├── App.java          Punto de entrada: crea vista, DAOs y controlador
├── modelo/           Entidad Atraccion (@Entity, importes en BigDecimal)
├── dao/              Interfaz AtraccionDAO
│   └── impl/         Implementaciones MySQL (JDBC) y ObjectDB (JPA)
├── bd/               Pool HikariCP y EntityManagerFactory de ObjectDB
├── servicio/         Lógica sin dependencias de Swing: validación, exportación CSV, estadísticas
├── controlador/      Controlador: eventos de la vista → servicio → DAO activo
└── vista/            Ventana principal, filtros de la tabla y diálogo de estadísticas
```

- **DAO:** el controlador solo conoce la interfaz `AtraccionDAO`; cambiar de motor es sustituir la implementación activa.
- **MVC:** la vista no accede a datos; el controlador es el único que sabe qué base de datos está en uso.
- **Servicios testeables:** la lógica de negocio no depende de Swing, así que se prueba con tests unitarios.

## Puesta en marcha

### Requisitos
- JDK 17 o superior
- Maven 3.8+
- MySQL 8 (opcional: sin MySQL la aplicación arranca y puede usarse en modo ObjectDB)

### 1. Base de datos MySQL
Ejecuta el script, que crea la tabla `atracciones` con datos de ejemplo:
```bash
mysql -u <usuario> -p < docs/script_bd.sql
```
> El script usa la base de datos `programacion`; créala antes si no existe.

### 2. Configuración
Copia la plantilla y rellena tus credenciales (el archivo real está excluido de Git):
```bash
cp src/main/resources/db.properties.example src/main/resources/db.properties
```
Como alternativa, define estas variables de entorno, que tienen prioridad sobre el archivo:

| Variable | Ejemplo |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/programacion?useSSL=false&serverTimezone=UTC` |
| `DB_USERNAME` | `tu_usuario` |
| `DB_PASSWORD` | `tu_password` |

### 3. Compilar, probar y ejecutar
```bash
mvn package                          # compila y ejecuta los tests
java -jar target/ParqueAtracciones.jar
```

En modo ObjectDB, la base de datos se crea como `parque.odb` en el directorio desde el que se lanza la aplicación.

## Tests

```bash
mvn test
```

Cubren la validación del formulario, el formato CSV (escapado y codificación), los cálculos de estadísticas y los filtros de la tabla.

## Licencia

[MIT](LICENSE) © 2026 Diego Da Costa
