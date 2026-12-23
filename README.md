# 🐪 Cocky Camel Hospital: API de enfermería

[![Tests](https://github.com/marcfg2002/hospital-nurse-api/actions/workflows/ci.yml/badge.svg)](https://github.com/marcfg2002/hospital-nurse-api/actions/workflows/ci.yml)

API REST en Spring Boot para el equipo de enfermería de un hospital: cuentas, agenda de consultas, pacientes e historial de visitas con constantes vitales. La usa la [app Android](https://github.com/marcfg2002/hospital-nurse-app).

## Probarla sin instalar MySQL

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Arranca en `http://localhost:8080` con personas inventadas. Entra con `aina.soler` y `camello123`. Al pararla se borra todo.

## Con MySQL

Los datos de conexión van en variables de entorno, nunca en el repo:

| Variable | Por defecto |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/hospital?createDatabaseIfNotExist=true` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | vacía |

Las tablas se crean solas. Con una base de la versión anterior, las cuentas siguen valiendo: cada contraseña se cifra la primera vez que su dueño entra.

## Endpoints

Todo pide la cabecera `Authorization: Bearer <token>` menos el login y el registro. Los errores llegan como `{"message": "..."}`.

| Método | Ruta | Qué hace |
|---|---|---|
| `POST` | `/nurse/login` | Entrar con `user` y `password`. Devuelve `token` y `nurse` |
| `POST` | `/nurse/logout` | Cerrar la sesión |
| `POST` | `/nurse` | Crear una cuenta: `name`, `user` y `password` |
| `GET` | `/nurse?name=` | El equipo, con búsqueda opcional |
| `GET` | `/nurse/{id}` | Una persona del equipo |
| `PUT` | `/nurse/{id}` | Cambiar tu nombre o tu contraseña (`currentPassword` y `newPassword`) |
| `DELETE` | `/nurse/{id}` | Eliminar tu cuenta |
| `GET` | `/patient?name=` | Pacientes, con búsqueda opcional |
| `POST` | `/patient` | Añadir: `name`, `birthDate`, `allergies` y `background` |
| `GET`, `PUT` | `/patient/{id}` | Ver o cambiar una ficha |
| `GET` | `/patient/{id}/visits` | El historial, de lo más nuevo a lo más antiguo |
| `POST` | `/patient/{id}/visits` | Añadir una visita. Con `appointmentId`, marca la consulta como atendida |
| `GET` | `/appointment?from=&to=` | Tu agenda entre dos días |
| `POST` | `/appointment` | Nueva consulta: `patientId`, `startsAt`, `minutes` y `reason` |
| `PUT`, `DELETE` | `/appointment/{id}` | Cambiar o cancelar una consulta pendiente |

## Seguridad

- Las contraseñas se guardan con BCrypt y la API nunca las devuelve.
- La sesión dura 12 horas y en la base solo se guarda el hash del token.
- Cada enfermero cambia solo su cuenta y ve solo su agenda. Las fichas y los historiales son comunes a todo el equipo.
- El historial no se modifica ni se borra desde la API.

Es un proyecto de clase: el registro está abierto a cualquiera, así que no guardes en él datos de pacientes reales.

## Tests

```bash
./mvnw verify
```

Prueban la API entera con una base en memoria. GitHub Actions los pasa en cada push.

## Equipo

Eric Rodríguez Rojo, Marc Fernández González y Abril Palau Pardillos.
