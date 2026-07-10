# Dashboard de Aplicaciones Agrícolas

Sistema web empresarial estilo Power BI para el control y análisis de
aplicaciones agrícolas (fitosanitarios, fertilizantes, etc.) por fundo,
variedad, lote, producto, turno y condición de orden de trabajo.

## Stack tecnológico

| Capa       | Tecnología                                              |
|------------|----------------------------------------------------------|
| Backend    | Java 21, Spring Boot 3, Spring MVC, Spring Data JPA, Maven |
| Base datos | MySQL (MySQL Workbench)                                   |
| Frontend   | HTML5, Bootstrap 5, CSS3, JavaScript Vanilla, Chart.js    |

No usa Node.js, Express, React ni Angular. El frontend se sirve
directamente desde Spring Boot (`src/main/resources/static`).

## Estructura del proyecto

```
dashboard-agricola/
├── pom.xml
├── README.md
├── .gitignore
├── database/
│   └── script.sql                 # Script SQL completo (BD, tabla, índices, datos)
└── src/main/
    ├── java/com/agricola/dashboard/
    │   ├── DashboardAgricolaApplication.java
    │   ├── entity/AplicacionAgricola.java
    │   ├── repository/
    │   │   ├── AplicacionAgricolaRepository.java
    │   │   └── AplicacionAgricolaSpecification.java   # Filtros dinámicos combinables
    │   ├── service/AplicacionAgricolaService.java
    │   ├── controller/AplicacionAgricolaController.java
    │   ├── dto/ (FiltroDTO, AplicacionAgricolaDTO, EstadisticasDTO, GraficoDTO)
    │   └── config/CorsConfig.java
    └── resources/
        ├── application.properties
        └── static/
            ├── index.html
            ├── css/styles.css
            └── js/ (api.js, filters.js, table.js, charts.js, app.js)
```

## 1. Configurar la base de datos

1. Abre MySQL Workbench (o tu cliente de MySQL preferido).
2. Ejecuta el script `database/script.sql`. Esto crea:
   - La base de datos `dashboard_agricola`.
   - La tabla `aplicaciones_agricolas` con todos los campos e índices.
   - 10 registros de ejemplo para probar el dashboard de inmediato.

## 2. Configurar la conexión

Edita `src/main/resources/application.properties` y ajusta usuario/contraseña
según tu instalación local de MySQL:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/dashboard_agricola?useSSL=false&serverTimezone=America/Lima
spring.datasource.username=root
spring.datasource.password=root
```

## 3. Ejecutar el proyecto

### Desde IntelliJ IDEA / VS Code
Abre la carpeta `dashboard-agricola` como proyecto Maven y ejecuta
la clase `DashboardAgricolaApplication`.

### Desde la terminal
```bash
mvn spring-boot:run
```

La aplicación queda disponible en:

```
http://localhost:8080
```

## 4. Funcionalidades incluidas

- **Menú lateral**: Dashboard, Aplicaciones, Productos, Reportes, Estadísticas, Configuración.
- **Tarjetas KPI**: total de aplicaciones, hectáreas aplicadas, productos utilizados,
  cantidad de fundos, cantidad de lotes y aplicaciones del mes.
- **Filtros dinámicos combinables**: fundo, variedad, lote, producto, turno,
  condición OT, año, mes, semana y rango de fechas.
- **Buscador superior**: filtra en vivo por producto, lote, OT o fundo.
- **Tabla Bootstrap**: ordenamiento por columna, paginación desde el backend
  y modal de detalle al hacer clic en una fila.
- **Gráficos Chart.js**: aplicaciones por mes, por fundo, por producto,
  hectáreas por fundo, aplicaciones por turno, productos más utilizados
  y top 10 lotes.
- **Estadísticas**: promedio de hectáreas, producto/fundo/lote con más
  aplicaciones, y promedios por día, semana y mes.
- **Exportación**: Excel (.xls), PDF (vía diálogo de impresión del navegador)
  e impresión directa.

## 5. Endpoints del API REST

Base: `/api/aplicaciones`

| Método | Ruta                                   | Descripción                          |
|--------|-----------------------------------------|---------------------------------------|
| GET    | `/api/aplicaciones`                     | Listado paginado con filtros dinámicos |
| GET    | `/api/aplicaciones/{id}`                | Detalle de una aplicación              |
| POST   | `/api/aplicaciones`                     | Crear aplicación                       |
| PUT    | `/api/aplicaciones/{id}`                | Actualizar aplicación                  |
| DELETE | `/api/aplicaciones/{id}`                | Eliminar aplicación                    |
| GET    | `/api/aplicaciones/catalogos/{campo}`   | Valores únicos para selects de filtros |
| GET    | `/api/aplicaciones/estadisticas`        | KPIs y estadísticas                    |
| GET    | `/api/aplicaciones/graficos/{tipo}`     | Datos agregados para cada gráfico      |

Todos los endpoints de listado, estadísticas y gráficos aceptan los mismos
query params de filtro: `fundo`, `variedad`, `lote`, `nombreProducto`, `turno`,
`condicionOt`, `anio`, `mes`, `semana`, `fechaInicio`, `fechaFin`, `busqueda`.

## 6. Notas técnicas

- `spring.jpa.hibernate.ddl-auto=update`: si la tabla ya existe (creada por el
  script SQL), Hibernate solo valida/ajusta columnas, no la recrea. Si prefieres
  que Hibernate no toque el esquema, cambia esta propiedad a `validate` o `none`.
- Los filtros se combinan mediante `Specification` de Spring Data JPA
  (`AplicacionAgricolaSpecification`), por lo que cualquier combinación de
  filtros genera una sola consulta SQL dinámica.
- El frontend consume el API exclusivamente con `fetch()`, sin jQuery.
