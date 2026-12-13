# Contrato entre Controlador y Modelo

Los controladores ya están escritos y asumen que el Modelo tiene EXACTAMENTE
estos nombres. Los del Modelo (chicos) deben programar sus clases y DAOs con
estas firmas; si algo no cuadra, se ajusta en el grupo (no por separado).

Todos los métodos de los DAO lanzan `throws SQLException` (el controlador la atrapa).
Paquete de todo esto: `modelo`. Las fechas usan `java.time.LocalDate`.

## Clases (getters y setters con nombre estándar, constructor vacío)
- **Estudiante**: id, codigo, nombre, programa, correo, estado (String: activo/sancionado/inactivo)
- **Autor**: id, nombre, nacionalidad
- **Categoria**: id, nombre
- **Libro**: id, isbn, titulo, idAutor, idCategoria, ejemplaresTotal, ejemplaresDisponibles
- **Opcion**: id, texto (para los combos de autor y categoría)
- **LibroPrestado** (una fila de la vista v_libros_prestados): getIdDetalle(), getIdPrestamo(),
  getIdEstudiante(), getCodigo(), getEstudiante(), getIdLibro(), getTitulo(),
  getFechaPrestamo(), getFechaLimite(), isVencido()

## DAOs

**EstudianteDAO**
- `void insertar(Estudiante e)`
- `void actualizar(Estudiante e)`
- `void eliminar(int id)`
- `Estudiante buscarPorCodigo(String codigo)`  → null si no existe
- `List<Estudiante> listar()`
- `List<Estudiante> buscar(String texto)`  → por código o nombre (LIKE)

**LibroDAO**
- `void insertar(Libro l)`, `void actualizar(Libro l)`, `void eliminar(int id)`
- `Libro buscarPorId(int id)`  → null si no existe
- `Libro buscarPorIsbn(String isbn)`  → null si no existe
- `List<Libro> listar()`
- `List<Libro> listarDisponibles()`  → ejemplares_disponibles > 0
- `List<Libro> buscar(String texto, String criterio)`  → criterio: "titulo", "autor" o "categoria" (LIKE)

**AutorDAO** y **CategoriaDAO**
- `void insertar(X)`, `void actualizar(X)`, `void eliminar(int id)`
- `List<X> listar()`
- `List<Opcion> listarOpciones()`  → id + nombre para los combos

**PrestamoDAO** (la parte más delicada: transacciones)
- `int contarLibrosPendientes(int idEstudiante)`
  → cantidad de filas de detalle_prestamo de ese estudiante con fecha_devolucion IS NULL
- `void registrarPrestamo(int idEstudiante, List<Integer> idsLibros, LocalDate fechaPrestamo, LocalDate fechaLimite)`
  → EN UNA SOLA TRANSACCIÓN (setAutoCommit(false), commit / rollback):
    1. INSERT en prestamo (estado 'activo')
    2. INSERT en detalle_prestamo por cada libro
    3. UPDATE libro SET ejemplares_disponibles = ejemplares_disponibles - 1 por cada libro
- `void registrarDevolucion(int idDetalle, LocalDate fecha)`
  → EN UNA SOLA TRANSACCIÓN:
    1. UPDATE detalle_prestamo SET fecha_devolucion = ? WHERE id = ? AND fecha_devolucion IS NULL
    2. UPDATE libro SET ejemplares_disponibles = ejemplares_disponibles + 1 (del libro de ese detalle)
    3. Si ya no quedan detalles sin devolver en ese préstamo: UPDATE prestamo SET estado = 'finalizado'

**ConsultaDAO** (usa las vistas del script biblioteca_v2.sql)
- `List<LibroPrestado> listarPrestados()`  → SELECT * FROM v_libros_prestados
- `List<LibroPrestado> listarVencidos()`   → SELECT * FROM v_prestamos_vencidos
- `List<Object[]> historialPorEstudiante(String codigo)`
  → v_historial_estudiante WHERE codigo = ?; fila = {codigo, estudiante, titulo, fecha_prestamo, fecha_limite, fecha_devolucion}
- `List<Object[]> masPrestados()`  → v_libros_mas_prestados; fila = {id, titulo, veces_prestado}

## Reglas acordadas (están en PrestamoController)
- Máximo 3 libros sin devolver por estudiante
- Un préstamo dura 7 días
- No se presta a estudiantes que no estén 'activo' ni a quien tenga libros vencidos
- 'vencido' NUNCA se guarda en prestamo.estado: se calcula con la vista

## Para la Vista (formularios)
- Se crea el controlador: `private final LibroController ctrl = new LibroController();`
- Los métodos que guardan/editan/eliminan devuelven `null` si salió bien, o un texto con el error:
  ```java
  String error = ctrl.guardar(txtIsbn.getText(), txtTitulo.getText(), idAutor, idCategoria, txtTotal.getText());
  if (error != null) JOptionPane.showMessageDialog(this, error);
  else { JOptionPane.showMessageDialog(this, "Guardado"); /* recargar tabla */ }
  ```
- Los métodos que listan devuelven una lista; si viene vacía y `ctrl.getUltimoError() != null`, mostrar ese error.
- Combos de autor/categoría: `CatalogoController.opcionesAutores()` / `opcionesCategorias()` (el id seleccionado se pasa a LibroController).
- Estados de estudiante para el combo: `EstudianteController.ESTADOS`.
- Criterios de búsqueda de libros: "titulo", "autor", "categoria".
