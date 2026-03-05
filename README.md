# Gestor de Notas

Aplicacion de escritorio para gestionar notas con soporte multiusuario, desarrollada en Java con Swing.

## Caracteristicas

### Nivel 1 - Gestor de notas funcional
- Crear notas
- Ver/seleccionar notas existentes
- Editar notas
- Eliminar notas
- Limpiar campos de entrada
- Buscar/filtrar notas por titulo
- Borrar todas las notas (con confirmacion)
- Mensajes de estado claros
- Registro de acciones

### Nivel 2 - Usuarios + Persistencia + Seguridad
- Registro de usuarios con validacion
- Inicio de sesion con control de errores
- Contrasenas encriptadas con SHA-256
- Persistencia de datos en archivos JSON
- Cada usuario tiene sus propias notas
- Cerrar sesion

### Mejoras avanzadas
- Filtrado en tiempo real (escribiendo en el buscador)
- Guardado automatico con feedback visual
- Exportacion de notas a archivo de texto
- UX mejorada: botones deshabilitados cuando no proceden, confirmaciones claras, contador de notas

## Estructura del Proyecto

```
gestionaNotas/
├── bin/                    # Archivos compilados
├── data/                   # Datos persistentes (se crea al ejecutar)
│   ├── users.json         # Usuarios registrados
│   └── notes/             # Notas de cada usuario
├── lib/                   # Dependencias
├── src/                   # Codigo fuente
│   ├── model/             # Modelos de datos
│   │   ├── User.java
│   │   └── Note.java
│   ├── util/              # Utilidades
│   │   ├── PasswordUtil.java
│   │   └── PersistenceUtil.java
│   ├── view/              # Interfaces graficas
│   │   ├── LoginFrame.java
│   │   ├── RegisterFrame.java
│   │   └── MainFrame.java
│   └── App.java           # Punto de entrada
├── README.md
└── TODO.md
```

## Requisitos

- Java 8 o superior

## Como ejecutar

1. Compilar el proyecto:
   ```bash
   javac -d bin -sourcepath src src/model/*.java src/util/*.java src/view/*.java src/App.java
   ```

2. Ejecutar la aplicacion:
   ```bash
   java -cp bin App
   ```

O simplemente abre el proyecto en tu IDE favorito (VS Code, IntelliJ, Eclipse) y ejecuta la clase `App`.

## Uso de la aplicacion

1. **Registro**: Si es tu primera vez, haz clic en "Registrarse" y crea una cuenta.
2. **Inicio de sesion**: Introduce tu usuario y contrasena.
3. **Gestionar notas**:
   - Crea una nueva nota con "Nueva Nota"
   - Selecciona una nota de la lista para editarla
   - Usa el buscador para filtrar notas en tiempo real
   - Exporta tus notas con "Exportar Notas"
4. **Cerrar sesion**: Usa el boton "Cerrar Sesion" para salir.

## Capturas de pantalla

### Pantalla de inicio de sesion
- Campos para usuario y contrasena
- Boton para ir a registro

### Pantalla de registro
- Validacion de datos
- Requisitos de contrasena

### Gestion de notas
- Lista de notas con busqueda
- Editor de notas
- Acciones: crear, editar, eliminar, exportar

## Tecnologia

- Java Swing para la interfaz grafica
- SHA-256 para seguridad de contrasenas
- JSON manual para persistencia (sin dependencias externas)
- Patron MVC para organizacion del codigo

## Autor

Desarrollado como actividad evaluativa - UT5.2

