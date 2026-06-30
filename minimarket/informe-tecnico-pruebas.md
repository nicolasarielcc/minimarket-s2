# Informe Técnico de Pruebas Unitarias — Minimarket

## 1. Metodología de Pruebas

Se aplicó una estrategia de **pruebas unitarias clásicas** sobre las entidades del dominio, utilizando el enfoque **POJO-in-Memory**: cada prueba instancia objetos directamente con `new` y verifica su estado sin depender de una base de datos ni de un contenedor Spring. Esto permite:

- **Aislamiento total**: cada test verifica únicamente la lógica de la entidad.
- **Ejecución ultrarrápida**: las 26 pruebas se ejecutan en < 1 segundo.
- **Determinismo**: sin estado compartido ni dependencias externas.

### 1.1 Framework utilizado

| Herramienta | Versión | Propósito |
|-------------|---------|-----------|
| JUnit 5 (Jupiter) | 5.11.x | Motor de pruebas con anotaciones `@Test`, `@BeforeEach`, `@DisplayName` |
| Spring Boot Test | 3.4.1 | Carga de contexto para `MinimarketApplicationTests` |
| Maven Surefire | 3.5.2 | Ejecución y reporte de tests |

### 1.2 Estructura de cada prueba

```
@BeforeEach setUp()
    → Crea objetos con valores conocidos
@Test testXxx()
    → Ejecuta operación
    → Assert con assertEquals/assertTrue/assertFalse/assertNotNull
```

---

## 2. Configuración del Entorno

### 2.1 Dependencias (pom.xml)

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework.security</groupId>
    <artifactId>spring-security-test</artifactId>
    <scope>test</scope>
</dependency>
```

### 2.2 Plugins de compilación y prueba

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <configuration>
        <annotationProcessorPaths>
            <path><groupId>org.projectlombok</groupId><artifactId>lombok</artifactId></path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
</plugin>
```

El plugin `maven-surefire` se usa por defecto (versión 3.5.2) para ejecutar las pruebas y generar reportes en `target/surefire-reports/`.

### 2.3 Base de datos

Se usa **H2 en memoria** (`jdbc:h2:mem:testdb`) con `ddl-auto=update`, que crea automáticamente las tablas a partir de las entidades JPA. No se requiere configuración adicional ni perfiles de test específicos.

---

## 3. Análisis de Resultados

### 3.1 Resumen de ejecución

```
Tests run: 26, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: ~25 s
```

### 3.2 Resultados por clase de prueba

| Clase de prueba | Tests | Estado |
|-----------------|-------|--------|
| `MinimarketApplicationTests` | 1 | ✅ Contexto Spring cargado correctamente |
| `ProductoTest` | 5 | ✅ Todas las pruebas pasan |
| `UsuarioTest` | 8 | ✅ Todas las pruebas pasan |
| `VentaTest` | 6 | ✅ Todas las pruebas pasan |
| `InventarioTest` | 6 | ✅ Todas las pruebas pasan |
| **Total** | **26** | **100% éxito** |

### 3.3 Escenarios cubiertos

| Categoría | Cantidad | Pruebas |
|-----------|----------|---------|
| **Funcional (happy path)** | 17 | Creación de entidades, modificación con permiso, cálculo de totales, asociación correcta |
| **Error/Autorización** | 5 | CLIENTE sin permiso de modificación, CLIENTE sin permiso de venta, CAJERO sin permiso de inventario, usuario sin roles |
| **Validación** | 4 | Stock no negativo, stock insuficiente, categoría obligatoria, movimiento asociado a producto |

### 3.4 Cobertura por entidad

| Entidad | ¿Tiene test dedicado? | Pruebas que la ejercitan |
|---------|----------------------|--------------------------|
| `Producto` | ✅ `ProductoTest` | 5 + 3 indirectas |
| `Categoria` | ❌ Sin test propio | 4 indirectas (en ProductoTest, VentaTest, InventarioTest) |
| `Usuario` | ✅ `UsuarioTest` | 8 + indirectas |
| `Rol` | ❌ Sin test propio | 5 indirectas (en UsuarioTest) |
| `Venta` | ✅ `VentaTest` | 6 |
| `DetalleVenta` | ❌ Sin test propio | 4 indirectas (en VentaTest) |
| `Inventario` | ✅ `InventarioTest` | 6 |
| `Carrito` | ❌ **Sin cobertura** | 0 |

---

## 4. Análisis de Cobertura por Capa

| Capa | Clases | Pruebas | Cobertura |
|------|--------|---------|-----------|
| **Entity** | 8 | 26 (parcial) | ~60% de entidades cubiertas |
| **Service** | 16 (8 interfaces + 8 impls) | 0 | **0%** |
| **Controller** | 9 | 0 | **0%** |
| **Repository** | 8 | 0 | **0%** |
| **Security** | 6 | 0 | **0%** |
| **Config** | 1 | 0 | **0%** |

**Cobertura global estimada: ~10%** — las pruebas existentes son un buen punto de partida pero dejan descubiertas las capas de servicio,控制ador, repositorio y seguridad.

---

## 5. Lecciones Aprendidas

1. Las pruebas POJO-in-Memory son rápidas y confiables para validar lógica de negocio simple, pero no detectan errores de integración ni de mapeo JPA.
2. La ausencia de un framework de mocking (Mockito) impide aislar las capas superiores (servicios, controladores) para pruebas unitarias.
3. La entidad `Carrito` quedó completamente fuera del plan de pruebas, lo que representa un riesgo si el módulo de carrito de compras es funcionalmente crítico.
4. Los tests de autorización se simulan manualmente con streams sobre colecciones de `Rol`, lo cual es válido para pruebas unitarias pero no reemplaza pruebas de integración con Spring Security.
5. La adición del filtro JWT y el `AuthController` requiere pruebas específicas de seguridad para garantizar que la autenticación basada en tokens funcione correctamente.

---

## 6. Conclusión

El conjunto actual de **26 pruebas unitarias** cubre adecuadamente la capa de entidades del dominio, implementando escenarios funcionales y de error para `Producto`, `Usuario`, `Venta` e `Inventario`. Sin embargo, la cobertura se limita exclusivamente a entidades, dejando sin probar las capas de servicio, controlador, repositorio y seguridad.

Se recomienda expandir la cobertura hacia las capas superiores utilizando **Mockito** para mocking de dependencias y **`@WebMvcTest`/`@DataJpaTest`** para pruebas de integración, asegurando así un sistema más robusto ante cambios futuros.
