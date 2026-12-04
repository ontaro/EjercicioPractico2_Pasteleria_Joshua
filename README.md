
# Dulce Antojo - Caso Práctico 2

## Descripción

Aplicación web para la pastelería artesanal Dulce Antojo,
desarrollada para el curso de Desarrollo de Aplicaciones
Web y Patrones.

El sistema permite consultar el catálogo de postres,
registrar clientes, gestionar carritos de compras y
generar pedidos. Además, cuenta con funcionalidades
administrativas para gestionar categorías, postres,
usuarios y consultar reportes de ventas.

## Tecnologías utilizadas

- Java 26
- Spring Boot 4.0.6
- Spring Data JPA
- Spring Security
- Spring Mail
- Thymeleaf
- Bootstrap 5
- MySQL
- Maven
- Lombok
- Apache NetBeans

## Paquete base

com.pasteleria

## Arquitectura del proyecto

- domain: entidades y relaciones de la base de datos.
- repository: acceso a datos y consultas.
- service: interfaces e implementaciones de la lógica de negocio.
- controller: controladores y gestión de solicitudes HTTP.
- dto: transferencia de datos y gestión del carrito.

## Configuración de la base de datos

- Motor: MySQL
- Servidor: localhost
- Puerto: 3306
- Base de datos: pasteleria_ventas
- Usuario: usuario_caso_practico_02
- Contraseña local de prueba: 123456

Ejecutar previamente el script de base de datos:

[Script SQL - pasteleria_ventas](database/pasteleria_ventas.sql)

## Ejecución

1. Clonar el repositorio.
2. Ejecutar el script de base de datos.
3. Abrir el proyecto Pasteleria en NetBeans.
4. Configurar las variables de entorno del correo.
5. Realizar Clean and Build.
6. Ejecutar la aplicación.

URL: http://localhost:8087

## Credenciales de prueba

| Usuario | Contraseña | Rol |
|---|---|---|
| admin | Admin123* | ADMIN |
| cliente | Cliente123* | CLIENTE |

## Funcionalidades implementadas

### Catálogo y consultas

- CRUD de categorías.
- CRUD de postres.
- Catálogo público.
- Consulta derivada por categoría.
- Consulta JPQL por rango de precios.
- Reporte de ventas mediante SQL nativo.

### Autenticación y autorización

- Inicio y cierre de sesión.
- Contraseñas protegidas mediante BCrypt.
- Control de acceso por roles.
- Página de acceso denegado.

### Registro y administración de usuarios

- Registro público con validaciones.
- Activación de cuentas mediante correo electrónico.
- Administración de usuarios.
- Asignación de roles.
- Activación y desactivación de cuentas.

### Carrito y pedidos

- Carrito de compras almacenado en sesión.
- Validación de existencias.
- Cálculo de subtotal, impuesto, envío y total.
- Registro transaccional de pedidos.
- Conservación del precio histórico.
- Actualización de existencias.
- Historial individual de pedidos.

## Configuración del correo electrónico

El sistema utiliza Gmail mediante Spring Mail.

Se deben configurar las siguientes variables de entorno:

- MAIL_USUARIO: dirección de correo electrónico.
- MAIL_CLAVE: contraseña de aplicación de Gmail.

Las credenciales SMTP no se almacenan en el repositorio.

## Evidencia del correo de activación

![Correo de activación](evidencias/correo_activacion.png)

## Alcance y consideraciones

Se implementaron los apartados A, B, C y D.

El apartado E, correspondiente a la administración
dinámica de parámetros, no fue implementado.

El IVA se establece en un 13% y el costo de envío
en ₡1.500.

El proyecto utiliza Java 26 en lugar de Java 21.
