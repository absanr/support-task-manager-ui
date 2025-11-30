<p align="center">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen?style=for-the-badge&logo=springboot" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk" alt="Java"/>
  <img src="https://img.shields.io/badge/MySQL-8.0-blue?style=for-the-badge&logo=mysql" alt="MySQL"/>
  <img src="https://img.shields.io/badge/Spring%20Security-6-green?style=for-the-badge&logo=springsecurity" alt="Spring Security"/>
  <img src="https://img.shields.io/badge/JWT-Auth-red?style=for-the-badge&logo=jsonwebtokens" alt="JWT"/>
</p>

<h1 align="center">🎯 Soporti</h1>
<h3 align="center">Sistema de Gestión de Tickets de Soporte Técnico</h3>

<p align="center">
  <strong>Aplicación web empresarial para la gestión integral de tickets de soporte técnico, inventario de repuestos y administración de técnicos.</strong>
</p>

<p align="center">
  <a href="#-características">Características</a> •
  <a href="#-tecnologías">Tecnologías</a> •
  <a href="#-instalación">Instalación</a> •
  <a href="#-uso">Uso</a> •
  <a href="#-arquitectura">Arquitectura</a> •
  <a href="#-seguridad">Seguridad</a> •
  <a href="#-contribuidores">Contribuidores</a>
</p>

---

## 📋 Descripción

**Soporti** es un sistema completo de gestión de tickets de soporte técnico desarrollado con **Spring Boot 3.5.6**. Permite a las empresas de soporte técnico gestionar eficientemente sus tickets, controlar el inventario de repuestos, administrar técnicos y generar reportes.

El sistema implementa un modelo de **control de acceso basado en roles (RBAC)** con tres niveles de usuario:
- **ADMIN**: Acceso total al sistema
- **TECNICO**: Gestión de tickets e inventario
- **USER**: Seguimiento de tickets propios (clientes)

---

## ✨ Características

### 🎫 Gestión de Tickets
- ✅ CRUD completo de tickets
- ✅ Vista **Kanban** con drag & drop
- ✅ Vista de **listado** con filtros y búsqueda
- ✅ **6 estados** de workflow: Backlog → Asignado → En Diagnóstico → En Reparación → Listo para Entrega → Entregado
- ✅ Prioridades: Crítica, Alta, Media, Baja
- ✅ Asignación de técnicos
- ✅ Historial de cambios y transiciones
- ✅ Control de SLA (Service Level Agreement)

### 👥 Portal de Clientes (Mis Tickets)
- ✅ Seguimiento de equipos en reparación
- ✅ Timeline visual del proceso
- ✅ Historial de actividad
- ✅ Notificaciones de estado

### 📦 Control de Inventario
- ✅ Gestión de repuestos
- ✅ Alertas de stock bajo
- ✅ Control de ubicación física
- ✅ Historial de movimientos

### 👨‍💼 Administración de Técnicos
- ✅ Registro de técnicos
- ✅ Niveles: Junior, Semi-Senior, Senior
- ✅ Especialidades técnicas
- ✅ Métricas de rendimiento

### 👤 Gestión de Usuarios
- ✅ CRUD de usuarios
- ✅ Roles y permisos
- ✅ Bloqueo de cuentas
- ✅ Perfil de usuario

### 🔐 Seguridad
- ✅ **Spring Security 6**
- ✅ **JWT** para API REST
- ✅ Sesiones para interfaz web
- ✅ Encriptación **BCrypt**
- ✅ Control de acceso por roles
- ✅ Protección CSRF

### 📊 Reportes y Dashboard
- ✅ Dashboard con métricas
- ✅ Estadísticas de tickets
- ✅ Reportes de inventario
- ✅ Métricas de técnicos

### 🎨 Interfaz de Usuario
- ✅ Diseño responsive (Bootstrap 5.3)
- ✅ Modo **claro/oscuro**
- ✅ Sistema de diseño profesional
- ✅ Iconografía Font Awesome 6

---

## 🛠 Tecnologías

### Backend
| Tecnología | Versión | Descripción |
|------------|---------|-------------|
| Java | 21 | Lenguaje de programación |
| Spring Boot | 3.5.6 | Framework principal |
| Spring Security | 6.x | Seguridad y autenticación |
| Spring Data JPA | 3.x | Persistencia de datos |
| Thymeleaf | 3.1.x | Motor de plantillas |
| JWT (jjwt) | 0.12.5 | Tokens de autenticación API |
| Lombok | 1.18.x | Reducción de código boilerplate |
| Maven | 3.9.x | Gestión de dependencias |

### Base de Datos
| Tecnología | Versión | Descripción |
|------------|---------|-------------|
| MySQL | 8.0+ | Base de datos relacional |

### Frontend
| Tecnología | Versión | Descripción |
|------------|---------|-------------|
| Bootstrap | 5.3.3 | Framework CSS |
| Font Awesome | 6.5.1 | Iconografía |
| JavaScript | ES6+ | Interactividad |
| Thymeleaf Security | 6.x | Integración seguridad en vistas |

---

## 📁 Estructura del Proyecto

```
📂 taskmanager/
├── 📂 src/main/java/com/soporti/app/taskmanager/
│   ├── 📂 config/
│   │   └── 🔧 SecurityConfig.java          → Configuración de seguridad
│   ├── 📂 controller/
│   │   ├── 🏠 ControladorInicio.java       → Dashboard principal
│   │   ├── 🔐 ControladorAuth.java         → Login/Registro/Logout
│   │   ├── 🎫 ControladorTicket.java       → Gestión de tickets
│   │   ├── 📋 ControladorMisTickets.java   → Portal de clientes
│   │   ├── 📦 ControladorInventario.java   → Gestión de inventario
│   │   ├── 👨‍🔧 ControladorTecnico.java      → Gestión de técnicos
│   │   ├── 👤 ControladorUsuario.java      → Gestión de usuarios
│   │   ├── 🛡️ ControladorAdmin.java        → Panel de administración
│   │   ├── 📊 ControladorReportes.java     → Reportes y estadísticas
│   │   └── ❌ ControladorError.java        → Manejo de errores
│   ├── 📂 model/
│   │   ├── 🎫 Ticket.java                  → Entidad ticket
│   │   ├── 👤 Usuario.java                 → Entidad usuario
│   │   ├── 👨‍🔧 Tecnico.java                 → Entidad técnico
│   │   ├── 🔧 Repuesto.java                → Entidad repuesto
│   │   ├── 📝 HistorialTicket.java         → Historial de cambios
│   │   └── 🔄 TransicionEstado.java        → Transiciones de estado
│   ├── 📂 repository/
│   │   ├── 🎫 TicketRepository.java
│   │   ├── 👤 UsuarioRepository.java
│   │   ├── 👨‍🔧 TecnicoRepository.java
│   │   └── 🔧 RepuestoRepository.java
│   ├── 📂 service/
│   │   ├── 🎫 ServicioTicket.java
│   │   ├── 👤 ServicioUsuario.java
│   │   ├── 👨‍🔧 ServicioTecnico.java
│   │   └── 🔧 ServicioRepuesto.java
│   ├── 📂 security/
│   │   ├── 🔐 CustomUserDetailsService.java
│   │   ├── 🔐 CustomUserDetails.java
│   │   ├── 🎯 CustomAuthenticationSuccessHandler.java
│   │   └── 📂 jwt/
│   │       ├── 🔑 JwtTokenProvider.java
│   │       └── 🛡️ JwtAuthenticationFilter.java
│   └── ⚡ TaskmanagerApplication.java
├── 📂 src/main/resources/
│   ├── 📂 templates/
│   │   ├── 🏗️ layout.html                  → Plantilla base
│   │   ├── 🏠 inicio.html                  → Dashboard
│   │   ├── 📂 auth/                        → Login, Registro, Recuperar
│   │   ├── 📂 tickets/                     → Listado, Kanban, Detalle, CRUD
│   │   ├── 📂 mis-tickets/                 → Portal de clientes
│   │   ├── 📂 inventario/                  → Gestión de repuestos
│   │   ├── 📂 tecnicos/                    → Gestión de técnicos
│   │   ├── 📂 usuarios/                    → Gestión de usuarios
│   │   ├── 📂 admin/                       → Panel de administración
│   │   ├── 📂 reportes/                    → Reportes y estadísticas
│   │   └── 📂 error/                       → Páginas de error
│   ├── 📂 static/
│   │   ├── 📂 css/                         → Estilos CSS
│   │   └── 📂 js/                          → JavaScript
│   ├── 📂 db/
│   │   ├── 📄 schema.sql                   → Estructura de BD
│   │   └── 📄 data.sql                     → Datos iniciales
│   └── ⚙️ application.properties
└── 📄 pom.xml
```

---

## 🚀 Instalación

### Requisitos Previos

- ☕ **Java 21** o superior ([Descargar OpenJDK](https://openjdk.org/))
- 🐬 **MySQL 8.0** o superior ([Descargar MySQL](https://dev.mysql.com/downloads/))
- 🔧 **Maven 3.8+** (incluido wrapper en el proyecto)
- 📝 **Git** para clonar el repositorio

### Paso 1: Clonar el Repositorio

```bash
git clone https://github.com/absanr/support-task-manager-ui.git
cd support-task-manager-ui
```

### Paso 2: Configurar la Base de Datos

1. **Crear la base de datos en MySQL:**
```sql
CREATE DATABASE soporti_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

2. **Configurar credenciales** en `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/soporti_db
spring.datasource.username=tu_usuario
spring.datasource.password=tu_contraseña
```

### Paso 3: Compilar el Proyecto

```bash
# Windows
./mvnw.cmd clean compile

# Linux/Mac
./mvnw clean compile
```

### Paso 4: Ejecutar la Aplicación

```bash
# Windows
./mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

### Paso 5: Acceder a la Aplicación

Abrir navegador en: **http://localhost:8080**

---

## 💻 Uso

### Credenciales de Prueba

| Usuario | Contraseña | Rol | Descripción |
|---------|------------|-----|-------------|
| `admin` | `password123` | ADMIN | Acceso total |
| `luis.tech` | `password123` | TECNICO | Técnico Senior |
| `maria.tech` | `password123` | TECNICO | Técnico Semi-Senior |
| `juan.cliente` | `password123` | USER | Cliente (ve TK-00001) |
| `ana.cliente` | `password123` | USER | Cliente (ve TK-00002) |

### Mapa de Rutas

| Ruta | Descripción | Roles |
|------|-------------|-------|
| `/` | Dashboard principal | ADMIN, TECNICO |
| `/tickets` | Lista de tickets | ADMIN, TECNICO |
| `/tickets/kanban` | Vista Kanban | ADMIN, TECNICO |
| `/tickets/crear` | Crear ticket | ADMIN, TECNICO |
| `/mis-tickets` | Portal de clientes | USER |
| `/inventario` | Gestión de inventario | ADMIN, TECNICO |
| `/tecnicos` | Gestión de técnicos | ADMIN, TECNICO |
| `/usuarios` | Gestión de usuarios | ADMIN |
| `/admin` | Panel de administración | ADMIN |
| `/reportes` | Reportes | ADMIN, TECNICO |

---

## 🏗 Arquitectura

### Patrón MVC + Capas

```
┌─────────────────────────────────────────────────────────────┐
│                      PRESENTACIÓN                            │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  Thymeleaf  │  │    CSS      │  │    JavaScript       │  │
│  │  Templates  │  │   Styles    │  │    (Frontend)       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                      CONTROLADORES                           │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ControladorA │  │ControladorB │  │    ControladorN     │  │
│  │   @PreAuth  │  │   @PreAuth  │  │      @PreAuth       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       SEGURIDAD                              │
│  ┌─────────────────────────────────────────────────────┐    │
│  │              Spring Security 6                       │    │
│  │  ┌──────────────┐  ┌──────────────┐  ┌───────────┐ │    │
│  │  │   Sessions   │  │     JWT      │  │  BCrypt   │ │    │
│  │  │    (Web)     │  │    (API)     │  │ Password  │ │    │
│  │  └──────────────┘  └──────────────┘  └───────────┘ │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                       SERVICIOS                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │ Servicio    │  │ Servicio    │  │    Servicio         │  │
│  │  Ticket     │  │  Usuario    │  │    Inventario       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                     REPOSITORIOS                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  Ticket     │  │  Usuario    │  │    Repuesto         │  │
│  │ Repository  │  │ Repository  │  │   Repository        │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                    BASE DE DATOS                             │
│  ┌─────────────────────────────────────────────────────┐    │
│  │                   MySQL 8.0                          │    │
│  │   usuarios │ tickets │ tecnicos │ repuestos │ ...   │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

### Modelo de Datos (Entidades Principales)

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Usuario   │     │   Ticket    │     │   Tecnico   │
├─────────────┤     ├─────────────┤     ├─────────────┤
│ id          │◄────│ creadoPor   │     │ id          │
│ username    │     │ clienteUsr  │     │ codigo      │
│ password    │     │ tecnico_id  │────►│ nombre      │
│ email       │     │ estado      │     │ especialidad│
│ rol         │     │ prioridad   │     │ nivel       │
│ activo      │     │ slaHoras    │     │ usuario_id  │────┐
└─────────────┘     └─────────────┘     └─────────────┘    │
       │                   │                               │
       │                   ▼                               │
       │            ┌─────────────┐                        │
       │            │  Historial  │                        │
       │            │   Ticket    │                        │
       │            ├─────────────┤                        │
       │            │ ticket_id   │                        │
       │            │ estadoAnt   │                        │
       │            │ estadoNuevo │                        │
       │            │ usuario_id  │◄───────────────────────┘
       │            └─────────────┘
       │
       ▼
┌─────────────┐
│  Repuesto   │
├─────────────┤
│ id          │
│ codigo      │
│ nombre      │
│ cantidad    │
│ stockMinimo │
└─────────────┘
```

---

## 🔐 Seguridad

### Sistema de Autenticación Dual

El sistema implementa **dos mecanismos de autenticación**:

#### 1. Sesiones HTTP (Interfaz Web)
- Login tradicional con formulario
- Sesiones almacenadas en servidor
- Protección CSRF habilitada
- Remember-me opcional

#### 2. JWT (API REST)
- Tokens JWT para endpoints `/api/**`
- Sin estado (stateless)
- Ideal para integraciones externas

### Control de Acceso por Roles (RBAC)

```
┌─────────────────────────────────────────────────────────────┐
│                         ADMIN                                │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ • Gestión completa de usuarios                      │    │
│  │ • Administración del sistema                        │    │
│  │ • Todos los permisos de TECNICO                     │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                        TECNICO                               │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ • CRUD de tickets                                    │    │
│  │ • Ver inventario                                     │    │
│  │ • Ver técnicos                                       │    │
│  │ • Generar reportes                                   │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                          USER                                │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ • Ver sus propios tickets (/mis-tickets)            │    │
│  │ • Seguimiento de reparaciones                       │    │
│  │ • Actualizar perfil                                 │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

### Niveles de Protección

1. **URL Level** - `SecurityConfig.java`
2. **Method Level** - `@PreAuthorize` en controladores
3. **View Level** - `sec:authorize` en templates Thymeleaf

---

## 🎨 Sistema de Diseño

### Paleta de Colores

| Color | Código | Uso |
|-------|--------|-----|
| 🔵 Primario | `#2196f3` | Acciones principales |
| ✅ Éxito | `#4caf50` | Completado, confirmaciones |
| ⚠️ Advertencia | `#ffc107` | Alertas, en proceso |
| ❌ Error | `#f44336` | Errores, crítico |
| ℹ️ Info | `#00bcd4` | Información |

### Modo Oscuro

El sistema incluye soporte completo para modo claro/oscuro con:
- Toggle en navbar
- Persistencia en localStorage
- Variables CSS adaptativas

---

## 📊 Base de Datos

### Diagrama ER Simplificado

```sql
-- Tablas principales
usuarios            -- Usuarios del sistema
tecnicos            -- Técnicos de soporte
tickets             -- Tickets de soporte
repuestos           -- Inventario de repuestos
historial_ticket    -- Historial de cambios
transicion_estado   -- Transiciones de estado
ticket_etiquetas    -- Etiquetas de tickets
```

### Scripts SQL

- `schema.sql` - Estructura de tablas (se ejecuta con `spring.sql.init.mode=always`)
- `data.sql` - Datos iniciales de prueba

---

## 🧪 Testing

```bash
# Ejecutar tests
./mvnw test

# Test con cobertura
./mvnw test jacoco:report
```

---

## 📝 API REST (Endpoints JWT)

El sistema expone endpoints REST protegidos con JWT:

```bash
# Obtener token
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}

# Response
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tipo": "Bearer"
}

# Usar token en requests
GET /api/tickets
Authorization: Bearer <token>
```

---

## 🛣 Roadmap

### ✅ Completado
- [x] Sistema de autenticación con Spring Security
- [x] JWT para API REST
- [x] Control de acceso por roles (RBAC)
- [x] Portal de clientes (Mis Tickets)
- [x] Vista Kanban con drag & drop
- [x] Modo claro/oscuro
- [x] CRUD completo de tickets
- [x] Gestión de inventario
- [x] Gestión de técnicos
- [x] Gestión de usuarios

### 🚧 Próximas Funcionalidades
- [ ] Notificaciones por email
- [ ] WebSockets para actualizaciones en tiempo real
- [ ] Exportación de reportes (PDF, Excel)
- [ ] Dashboard con gráficos (Chart.js)
- [ ] PWA (Progressive Web App)
- [ ] Docker + Docker Compose
- [ ] Tests unitarios e integración
- [ ] CI/CD con GitHub Actions

---

## 🤝 Contribuir

¡Las contribuciones son bienvenidas! Para contribuir:

1. **Fork** el repositorio
2. **Crear** rama feature (`git checkout -b feature/nueva-funcionalidad`)
3. **Commit** cambios (`git commit -m 'Agregar nueva funcionalidad'`)
4. **Push** a la rama (`git push origin feature/nueva-funcionalidad`)
5. **Crear** Pull Request

### Guía de Estilo

- Código en **español** (variables, métodos, comentarios)
- Usar **Lombok** para reducir boilerplate
- Seguir convenciones de **Spring Boot**
- Documentar con **JavaDoc**

---

## 👥 Contribuidores

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/absanr">
        <img src="https://avatars.githubusercontent.com/u/88864000?v=4" width="100px;" alt="Roger"/>
        <br />
        <sub><b>Roger</b></sub>
      </a>
      <br />
      <sub>💻 Desarrollador</sub>
    </td>
    <td align="center">
      <a href="https://github.com/linochamorro">
        <img src="https://avatars.githubusercontent.com/u/139192957?v=4" width="100px;" alt="Lino"/>
        <br />
        <sub><b>Lino Chamorro</b></sub>
      </a>
      <br />
      <sub>💻 Desarrollador</sub>
    </td>
    <!-- <td align="center">
      <a href="https://github.com/">
        <img src="https://via.placeholder.com/100?text=👤" width="100px;" alt="Colaborador"/>
        <br />
        <sub><b>Tu Nombre</b></sub>
      </a>
      <br />
      <sub>🌟 ¡Únete!</sub>
    </td>
    <td align="center">
      <a href="https://github.com/">
        <img src="https://via.placeholder.com/100?text=👤" width="100px;" alt="Colaborador"/>
        <br />
        <sub><b>Tu Nombre</b></sub>
      </a>
      <br />
      <sub>🌟 ¡Únete!</sub> -->
    </td>
  </tr>
</table>

---

## 📄 Licencia

Este proyecto es de código abierto con fines educativos.

```
MIT License

Copyright (c) 2025 Soporti Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software.
```

---

## 🎓 Información Académica

| Campo | Valor |
|-------|-------|
| **Universidad** | Universidad Tecnológica del Perú |
| **Curso** | Marcos de Desarrollo Web |
| **Sección** | 44141 |
| **Ciclo** | VI |
| **Año** | 2025 |

---

## 📞 Contacto

- **Repositorio**: [github.com/absanr/support-task-manager-ui](https://github.com/absanr/support-task-manager-ui)
- **Issues**: [Reportar problema](https://github.com/absanr/support-task-manager-ui/issues)
- **Pull Requests**: [Contribuir](https://github.com/absanr/support-task-manager-ui/pulls)

---

<p align="center">
  <strong>⭐ Si te gusta este proyecto, ¡dale una estrella! ⭐</strong>
</p>

<p align="center">
  <img src="https://img.shields.io/github/stars/absanr/support-task-manager-ui?style=social" alt="Stars"/>
  <img src="https://img.shields.io/github/forks/absanr/support-task-manager-ui?style=social" alt="Forks"/>
  <img src="https://img.shields.io/github/watchers/absanr/support-task-manager-ui?style=social" alt="Watchers"/>
</p>

<p align="center">
  Desarrollado con ❤️ usando 
  <img src="https://img.shields.io/badge/Spring%20Boot-brightgreen?logo=springboot&logoColor=white" alt="Spring Boot"/>
</p>

<p align="center">
  <i>Última actualización: Noviembre 2025</i>
</p>

