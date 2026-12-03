## ADR-002: Equipo como clase abstracta + interfaz Mantenible (CP2)
**Fecha:** 2026-10-19

**Contexto:** Todo equipo necesita mantenimiento periódico, pero el intervalo
depende del tipo (eléctrico: 90 días; mecánico: 30). Además, en el dominio no
existe un "equipo genérico": siempre es de un tipo concreto.

**Decisión:**
- `Equipo` es una **clase abstracta**: define la **identidad y el estado
  compartido** (codigo, fechaInstalacion) y no puede **instanciarse**.
- `Mantenible` es una **interfaz**: define una **capacidad** (tener mantenimiento
  programado) mediante el **contrato** `diasEntreMantenimientos()` y un
  **método default** `proximoMantenimiento()` con la lógica común.
- Cada subclase **implementa** su propio intervalo; el cálculo se resuelve por
  **polimorfismo** (**dynamic dispatch**).

**Alternativas descartadas:**
- `Mantenible` como clase abstracta: Java solo permite **herencia simple**;
  otros tipos (vehículos, instalaciones) no podrían ser mantenibles sin
  heredar de `Equipo`.
- `Equipo` como **clase sellada** (`sealed`, Java 17+): Hibernate genera
  **proxies** que extienden las entidades para la **carga lazy**; una clase
  sellada lo impide.

**Consecuencias:**
- El intervalo hoy es un valor fijo por tipo. Evolucionará a un **dato
  configurable** (por equipo o por tipo) sin cambiar la **firma** del método,
  gracias al **encapsulamiento**.

## ADR-003: Repositorio genérico en memoria (CP3)
**Fecha:** 2026-12-02

**Contexto:** El servicio y el controller necesitan guardar y buscar equipos
antes de tener base de datos. Más adelante habrá otros modelos (OrdenDeTrabajo)
con las mismas operaciones, y en el Nivel 6 la persistencia pasará a SQL Server
con JPA.

**Decisión:**
- `BaseRepository<T, ID>` es una **interfaz genérica**: define el **contrato**
  (save, findById, findAll, deleteById) una sola vez y cada modelo llena los
  **parámetros de tipo**. Es Java puro, sin anotaciones de Spring.
- `EquipoRepositorioEnMemoria` **implementa** el contrato con
  `<Equipo, String>`: el `ID` es `String` porque `codigo` identifica al equipo.
- Almacén: `HashMap<String, Equipo>`. Por ahora el orden de `findAll()` no
  importa; si más adelante se necesita orden de inserción, se cambia a
  `LinkedHashMap` sin tocar el contrato.
- Nombres en inglés, iguales a `JpaRepository`, para que el cambio al Nivel 6
  sea directo.
- `findById` devuelve `Optional`: obliga a quien llama a manejar el caso
  "no existe" en lugar de recibir `null`.
- `save(null)` lanza `IllegalArgumentException`: es una validación **técnica**
  del repositorio (sin entidad no hay llave), igual que `JpaRepository`.
- `save` **crea o reemplaza** si el código ya existe (mismo comportamiento que
  `JpaRepository`). `findAll` devuelve una **copia** de la lista para que nadie
  modifique el `Map` desde afuera.

**Respuestas del nivel (CP3):**
1. ¿Abstracta o interfaz? Interfaz: es un contrato sin estado compartido.
2. ¿Tipo del `ID`? `String`, porque `codigo` identifica al equipo.
3. ¿`HashMap` o `LinkedHashMap`? `HashMap`: por ahora el orden de `findAll()` no importa.
4. ¿Si `findById` no encuentra? `Optional.empty()`, ni `null` ni excepción.
5. ¿`save` con código repetido? Reemplaza; el rechazo de duplicados va en `EquipoService`.

**Alternativas descartadas:**
- Validar duplicados en el repositorio: es una **regla de negocio** y además
  impediría actualizar un equipo con `save`. Va en `EquipoService` (Nivel 5),
  que sabe si se está creando o actualizando.
- Extender `Repository` de Spring Data / `@NoRepositoryBean`: ataría el
  contrato a Spring antes de tiempo; eso corresponde al Nivel 6.
- Devolver `null` en `findById`: el error aparece lejos de la causa (NPE).

**Consecuencias:**
- Los datos viven en RAM: se pierden al cerrar la aplicación (aceptable hasta
  el Nivel 6).
- Para pasar a SQL Server solo cambia la implementación; quien depende del
  contrato no se toca (**programar contra interfaces**).
- La excepción de duplicado se crea en el Nivel 4 y se lanza desde el servicio
  en el Nivel 5 (→ 409 Conflict en el Nivel 6).
