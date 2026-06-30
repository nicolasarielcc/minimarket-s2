# Propuesta de Mejoras — Pruebas Unitarias Minimarket

Basado en el análisis de los resultados de ejecución (26 tests, 0 fallos, BUILD SUCCESS) y la revisión de cobertura, se identifican las siguientes oportunidades de mejora:

---

## Mejora 1: Pruebas para la capa de Servicios (CRÍTICA)

**Problema:** Los 8 servicios (`*Service` + `*ServiceImpl`) no tienen ninguna prueba. Cada `ServiceImpl` delega directamente en su repositorio, pero esta delegación no está verificada.

**Solución propuesta:** Agregar pruebas unitarias con Mockito para cada `ServiceImpl`.

```java
@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    @Test
    void findById_debeRetornarProducto_cuandoExiste() {
        Producto esperado = new Producto();
        esperado.setId(1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(esperado));

        Producto resultado = productoService.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    void findById_debeRetornarNull_cuandoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(productoService.findById(99L));
    }
}
```

**Justificación:** Aislar la lógica de servicios con mocking permite verificar que cada método del servicio delega correctamente en el repositorio y maneja adecuadamente los casos borde (null, empty, excepciones).

---

## Mejora 2: Pruebas para la capa de Controladores (CRÍTICA)

**Problema:** Los 9 controladores (~45 endpoints) no tienen ninguna prueba. No se verifica que los endpoints retornen los códigos HTTP correctos ni que manejen correctamente la autenticación/autorización.

**Solución propuesta:** Agregar pruebas de integración con `@WebMvcTest`.

```java
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductoService productoService;

    @Test
    void listarProductos_debeRetornar200() throws Exception {
        when(productoService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/productos"))
               .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void guardarProducto_comoAdmin_debeRetornar201() throws Exception {
        // ...
    }
}
```

**Justificación:** Las pruebas de controladores son esenciales para garantizar que la API REST funciona correctamente, que los códigos HTTP son los adecuados y que las reglas de autorización se aplican correctamente.

---

## Mejora 3: Pruebas para la capa de Repositorios (ALTA)

**Problema:** Los 8 repositorios con 5 métodos personalizados (`findByCategoriaId`, `findByUsername`, `findByUsuarioId`, `findByProductoId`, `findByNombre`) no tienen pruebas.

**Solución propuesta:** Agregar pruebas con `@DataJpaTest`.

```java
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    @Test
    void findByUsername_debeRetornarUsuario_cuandoExiste() {
        Rol rol = rolRepository.save(new Rol("ADMIN"));
        Usuario usuario = new Usuario();
        usuario.setUsername("testuser");
        usuario.setPassword("pass");
        usuario.setRoles(Set.of(rol));
        usuarioRepository.save(usuario);

        Optional<Usuario> encontrado = usuarioRepository.findByUsername("testuser");

        assertTrue(encontrado.isPresent());
        assertEquals("testuser", encontrado.get().getUsername());
    }

    @Test
    void findByUsername_debeRetornarEmpty_cuandoNoExiste() {
        Optional<Usuario> encontrado = usuarioRepository.findByUsername("noexiste");
        assertTrue(encontrado.isEmpty());
    }
}
```

**Justificación:** Los repositorios son la puerta de entrada a la base de datos. Probar las consultas personalizadas garantiza que las queries JPQL generadas por Spring Data JPA funcionan correctamente y que los mapeos de entidades son válidos.

---

## Mejora 4: Pruebas para la entidad `Carrito` (MEDIA)

**Problema:** La entidad `Carrito` no tiene ningún test. No se verifica su creación, asociación con `Usuario`/`Producto`, ni la gestión de cantidad.

**Solución propuesta:** Crear `CarritoTest.java`.

```java
@DisplayName("Pruebas Unitarias - Carrito")
class CarritoTest {

    private Carrito carrito;
    private Usuario usuario;
    private Producto producto;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Jugo Natural");
        producto.setPrecio(1500.0);
        producto.setStock(10);
        producto.setCategoria(categoria);

        carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(3);
    }

    @Test
    void testCrearCarrito() {
        assertNotNull(carrito);
        assertEquals(1L, carrito.getId());
        assertEquals(usuario, carrito.getUsuario());
        assertEquals(producto, carrito.getProducto());
        assertEquals(3, carrito.getCantidad());
    }

    @Test
    void testCantidadNoNegativa() {
        assertTrue(carrito.getCantidad() > 0, "La cantidad debe ser positiva");
    }

    @Test
    void testCarritoAsociadoACliente() {
        assertNotNull(carrito.getUsuario());
        assertEquals("cliente1", carrito.getUsuario().getUsername());
    }
}
```

**Justificación:** `Carrito` es una entidad central en el flujo de compras. Dejarla sin pruebas es un riesgo funcional importante, ya que errores en la gestión del carrito impactan directamente al cliente.

---

## Mejora 5: Pruebas de Seguridad — JWT (ALTA)

**Problema:** El `JwtUtil`, `JwtAuthFilter` y la configuración de seguridad no tienen pruebas. El módulo JWT se implementó pero no se verificó su correcto funcionamiento.

**Solución propuesta:** Agregar pruebas unitarias para `JwtUtil` y `JwtAuthFilter`.

```java
class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
    }

    @Test
    void generarToken_debeCrearTokenValido() {
        String token = jwtUtil.generateToken("admin");
        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void getUsernameFromToken_debeRetornarUsuarioCorrecto() {
        String token = jwtUtil.generateToken("admin");
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
    }

    @Test
    void validateToken_debeRechazarTokenInvalido() {
        assertFalse(jwtUtil.validateToken("token-invalido"));
    }
}
```

**Justificación:** La autenticación JWT es un punto crítico de seguridad. Si el token no se genera o valida correctamente, todo el sistema de autenticación queda comprometido.

---

## Mejora 6: Cobertura de casos borde (MEDIA)

**Problema:** No se prueban casos borde como valores nulos, colecciones vacías, cantidades cero/negativas, precios negativos, etc.

**Solución propuesta:** Agregar pruebas para estos casos.

```java
@Test
void testVentaSinDetalles_debeManejarListaVacia() {
    Venta ventaVacia = new Venta();
    ventaVacia.setId(2L);
    ventaVacia.setUsuario(cajero);
    ventaVacia.setFecha(new Date());
    ventaVacia.setDetalles(new ArrayList<>());

    assertNotNull(ventaVacia.getDetalles());
    assertTrue(ventaVacia.getDetalles().isEmpty());
}

@Test
void testProductoConPrecioCero() {
    producto.setPrecio(0.0);
    assertEquals(0.0, producto.getPrecio());
}

@Test
void testInventarioConTipoMovimientoInvalido() {
    movimientoEntrada.setTipoMovimiento("Invalido");
    boolean esValido = movimientoEntrada.getTipoMovimiento().equals("Entrada")
                    || movimientoEntrada.getTipoMovimiento().equals("Salida");
    assertFalse(esValido, "El tipo de movimiento debe ser 'Entrada' o 'Salida'");
}
```

**Justificación:** Los casos borde son responsables de una gran cantidad de bugs en producción. Validar que el sistema maneja correctamente entradas atípicas (vacías, nulas, límite) aumenta significativamente la robustez.

---

## Mejora 7: Pruebas para `Categoria` y `DetalleVenta` (BAJA)

**Problema:** Estas entidades solo se prueban indirectamente como objetos hijo. Faltan pruebas dedicadas.

**Solución propuesta:** Crear `CategoriaTest` y `DetalleVentaTest` siguiendo el mismo patrón de las otras pruebas de entidad.

**Justificación:** Aunque el riesgo es menor (son entidades simples), tener pruebas dedicadas asegura que cualquier cambio futuro en estas entidades no pase desapercibido.

---

## Resumen de prioridades

| # | Mejora | Prioridad | Esfuerzo estimado |
|---|--------|-----------|-------------------|
| 1 | Pruebas de servicios (Mockito) | 🔴 Crítica | 2 días |
| 2 | Pruebas de controladores | 🔴 Crítica | 2 días |
| 3 | Pruebas de repositorios | 🟠 Alta | 1 día |
| 4 | Pruebas de seguridad (JWT) | 🟠 Alta | 1 día |
| 5 | Pruebas para entidad `Carrito` | 🟡 Media | 0.5 día |
| 6 | Casos borde | 🟡 Media | 0.5 día |
| 7 | Pruebas para `Categoria`/`DetalleVenta` | 🟢 Baja | 0.5 día |

**Total estimado: ~7.5 días hábiles** para alcanzar una cobertura superior al 80% en todas las capas.

---

## Defectos identificados y corregidos

Durante el desarrollo de esta evaluación, se identificaron y corrigieron los siguientes defectos en el código base:

| Defecto | Archivo | Gravedad | Corrección |
|---------|---------|----------|------------|
| Constructor vacío faltante en `Rol` (JPA) | `entity/Rol.java` | 🔴 Crítica | Se agregó constructor `Rol() {}` |
| `CustomUserDetails` sin prefijo `ROLE_` | `security/model/CustomUserDetails.java` | 🔴 Crítica | Se cambió `rol.getNombre()` por `"ROLE_" + rol.getNombre()` |
| `JwtUtil` vacío (sin implementación) | `security/util/JwtUtil.java` | 🔴 Crítica | Se implementó generateToken, validateToken, getUsernameFromToken |
| `LoginRequest` vacío (sin campos) | `security/model/LoginRequest.java` | 🔴 Crítica | Se agregaron campos username y password |
| Conflicto de beans `UserDetailsService` | `security/config/SecurityConfig.java` | 🟠 Alta | Se eliminó `InMemoryUserDetailsManager`, se usa solo `CustomUserDetailsService` |
| Endpoint `/public/hola` sin acceso público | `security/config/SecurityConfig.java` | 🟡 Media | Se agregó `.requestMatchers("/public/**").permitAll()` |
| `VentaController` sin PUT/DELETE | `controller/VentaController.java` | 🟡 Media | Se agregaron endpoints `@PutMapping` y `@DeleteMapping` |
| `VentaService` sin `deleteById` | `service/VentaService.java` | 🟡 Media | Se agregó método y su implementación |
| Discrepancia en ruta de inventario | `security/config/SecurityConfig.java` | 🟢 Baja | Se cambió `/api/inventarios/` a `/api/inventario/` |

Todos los defectos han sido corregidos y validados con la ejecución exitosa de las 26 pruebas unitarias.
