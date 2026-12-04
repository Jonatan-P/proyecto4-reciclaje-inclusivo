# Proyecto 4: Plataforma de gestión de residuos sólidos y reciclaje inclusivo

## Instalación (PostgreSQL 14+, NetBeans, JDK 17+)

1. Descomprima el ZIP y cierre el proyecto anterior en NetBeans.
2. Antes de actualizar, respalde su base de datos en pgAdmin. No elimine la base ni sus registros.
3. Si ya instaló la base corregida `reciclaje_inclusivo`, abra Query Tool **sobre esa base**. Si no existe, desde la base `postgres` ejecute por separado `CREATE DATABASE reciclaje_inclusivo;`, actualice Databases y abra la nueva base.
4. Abra **Proyecto4_BaseDatos_Completa.sql** y ejecute el archivo completo una sola vez. Contiene la tabla original, nuevas tablas, funciones y vistas, en una transacción. No utiliza DROP ni TRUNCATE. Los 3 recicladores ficticios se insertan si no existen. Si detecta la estructura antigua (asociación en lugar de distrito, ID BIGINT, etc.), la instalación se cancela; conserve esa base como respaldo y use una base limpia.
5. NetBeans: File > Open Project > Proyecto4_Java_NetBeans_RB. Ajuste host, puerto, usuario y contraseña local en `config/RBConexion.java`. No publique credenciales reales.
6. Clean and Build, después Run (`pe.edu.utp.reciclaje.Main`). Se abre una sola ventana de cinco pestañas.

## Módulos y recorrido demostrativo

| Pestaña | Acción |
|---|---|
| 1 Recicladores | CRUD, búsqueda y estado activo (conserva el módulo original). |
| 2 Solicitudes | Registrar ciudadano y solicitud, asignar un reciclador activo, cancelar. |
| 3 Rutas | Planificar para una solicitud asignada, copiar borrador, iniciar y completar con kg reales. Seguimiento por estados manuales, sin GPS. |
| 4 Incentivos | Saldo por ciudadano, historial de abonos y canjes simulados. 10 puntos/kg redondeados hacia abajo, mínimo 1; bono de 20 puntos a partir de 10 kg. |
| 5 Reportes | Totales de solicitudes, recolecciones y kg recuperados, agrupados por material y distrito; exportación CSV. |

### Prueba de integración para grabar y fotografiar

- En Recicladores, confirme que exista un reciclador activo de prueba.
- En Solicitudes, registre DNI ficticio 80000001, nombre Ciudadano Demo, dirección Calle Prueba 123, distrito Los Olivos, material Plástico, peso estimado 12 kg. (Si el DNI existe, use el mismo nombre o un DNI ficticio distinto.)
- Seleccione la solicitud PENDIENTE y asigne un reciclador activo. Debe quedar ASIGNADA.
- En Rutas, seleccione esa solicitud, descripción Recojo de prueba, fecha actual, y planifique. Seleccione la ruta y pulse Iniciar ruta: EN_RUTA.
- Ingrese kg reales 12 y pulse Completar recojo, confirme. Debe quedar COMPLETADA y acreditarse 140 puntos (120 + 20). La solicitud también queda completada.
- En Incentivos, seleccione el ciudadano, consulte movimientos y canjee 40 puntos: si era nuevo, el saldo pasa de 140 a 100. Un canje mayor al saldo debe rechazarse.
- En Reportes, actualice; debe aumentar en 1 el número de recolecciones y en 12 los kg de Plástico/Los Olivos. Exporte CSV.
- Pruebe cancelar otra solicitud pendiente. No se puede completar una ruta dos veces; tampoco asignar una solicitud que ya cerró.
- Utilice datos ficticios y no publique nombres, direcciones o DNI reales. Eliminar un reciclador referenciado por solicitudes está restringido por clave foránea; puede actualizarlo a inactivo.

## Patrones

Singleton (RBConexion), Factory simple (RBRecicladorFactory), DAO (dos contratos/implementaciones), Facade (servicios), Command (comandos originales y nuevas operaciones con lambdas RBComando), Prototype (RBRutaBorrador.copiar), Decorator (RBBonoVolumen), Composite (RBGrupoReporte), Bridge (RBReporteAmbiental y formatos texto/CSV), Proxy de caché (RBReporteProxy), Observer (RBCambios). Cuatro capas lógicas y GRASP. No se implementa GPS, notificaciones externas, pagos, autenticación, ni estimaciones de CO₂.

## Verificaciones

Código compilado con OpenJDK 21 usando sintaxis y bytecode objetivo Java 17; se ejecutaron las comprobaciones de lógica de RBPruebaPatrones sin PostgreSQL. Revise Resultado_Pruebas_Logica.txt. La integración real JDBC/PostgreSQL debe verificarse en su PC. No se han inventado resultados de pruebas de la interfaz.

## Informe

El informe ampliado respeta la numeración anterior de figuras 1–19. Puede reutilizar las capturas de clases sin cambios y recapturar la ventana principal (ahora muestra cinco pestañas), más las evidencias nuevas 20–32. Complete portada, resultados reales, video, repositorio y póster.
