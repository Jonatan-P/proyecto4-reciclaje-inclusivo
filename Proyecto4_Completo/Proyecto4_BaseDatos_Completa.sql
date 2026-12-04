-- ============================================================
-- PROYECTO 4 - GESTIÓN DE RESIDUOS Y RECICLAJE INCLUSIVO
-- Base de datos completa | Java / NetBeans / PostgreSQL
-- ============================================================
-- PASO 1 (solo si la base aún no existe):
-- En pgAdmin, conectado a la base postgres, ejecutar por separado:
-- CREATE DATABASE reciclaje_inclusivo;
--
-- PASO 2:
-- Abrir Query Tool sobre la base reciclaje_inclusivo.
-- Abrir este archivo y ejecutar todo su contenido con F5.
-- Incluye los cinco módulos, funciones, vistas y 3 recicladores ficticios.
-- No elimina tablas ni registros existentes.
-- Si se detecta un esquema antiguo incompatible, se cancela la instalación.
-- ============================================================

BEGIN;

DO $$
BEGIN
    IF current_database() <> 'reciclaje_inclusivo' THEN
        RAISE EXCEPTION 'Abra Query Tool sobre la base reciclaje_inclusivo.';
    END IF;

    IF to_regclass('public.reciclador') IS NOT NULL THEN
        IF NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'reciclador'
              AND column_name = 'distrito'
        ) OR NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'reciclador'
              AND column_name = 'activo'
        ) OR NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'reciclador'
              AND column_name = 'id_reciclador' AND data_type = 'integer'
        ) OR NOT EXISTS (
            SELECT 1 FROM information_schema.columns
            WHERE table_schema = 'public' AND table_name = 'reciclador'
              AND column_name = 'dni' AND data_type = 'character'
              AND character_maximum_length = 8
        ) THEN
            RAISE EXCEPTION 'La tabla reciclador tiene una estructura antigua. Conserve la base anterior como respaldo y ejecute este archivo en una base limpia.';
        END IF;
    END IF;
END;
$$;

-- 1. Tabla de recicladores
CREATE TABLE IF NOT EXISTS public.reciclador (
    id_reciclador INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dni CHAR(8) NOT NULL UNIQUE CHECK (dni ~ '^[0-9]{8}$'),
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) CHECK (telefono IS NULL OR telefono ~ '^[0-9]{7,9}$'),
    direccion VARCHAR(180) NOT NULL,
    distrito VARCHAR(80) NOT NULL,
    correo VARCHAR(120),
    fecha_registro DATE NOT NULL DEFAULT CURRENT_DATE,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Índices de búsqueda (DNI ya tiene índice por UNIQUE)
CREATE INDEX IF NOT EXISTS idx_reciclador_apellidos
    ON public.reciclador(apellidos);
CREATE INDEX IF NOT EXISTS idx_reciclador_distrito
    ON public.reciclador(distrito);

-- 3. Función de registro: coincide con la llamada del DAO Java corregido.
-- SELECT public.fn_registrar_reciclador(CAST(? AS CHAR(8)),?,?,?,?,?,?)
CREATE OR REPLACE FUNCTION public.fn_registrar_reciclador(
    p_dni CHAR(8),
    p_nombres VARCHAR,
    p_apellidos VARCHAR,
    p_telefono VARCHAR,
    p_direccion VARCHAR,
    p_distrito VARCHAR,
    p_correo VARCHAR
) RETURNS INTEGER
LANGUAGE plpgsql
AS $$
DECLARE
    v_id INTEGER;
BEGIN
    INSERT INTO public.reciclador
        (dni, nombres, apellidos, telefono, direccion, distrito, correo)
    VALUES
        (p_dni, p_nombres, p_apellidos, NULLIF(p_telefono, ''),
         p_direccion, p_distrito, NULLIF(p_correo, ''))
    RETURNING id_reciclador INTO v_id;

    RETURN v_id;
END;
$$;

-- 4. Procedimiento de desactivación lógica (opcional).
-- El DAO Java original del proyecto conserva la eliminación física.
CREATE OR REPLACE PROCEDURE public.sp_desactivar_reciclador(p_id INTEGER)
LANGUAGE plpgsql
AS $$
BEGIN
    UPDATE public.reciclador
    SET activo = FALSE
    WHERE id_reciclador = p_id;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'No existe el reciclador con ID %', p_id;
    END IF;
END;
$$;

-- 5. Datos de prueba ficticios.
-- Si un DNI ya existe, se conserva su registro sin modificaciones.
INSERT INTO public.reciclador
    (dni, nombres, apellidos, telefono, direccion, distrito, correo)
VALUES
    ('70000001', 'María Elena', 'Quispe Rojas', '987654321',
     'Av. Los Olivos 120', 'Los Olivos', 'maria.quispe@example.com'),
    ('70000002', 'José Luis', 'Paredes Soto', '912345678',
     'Jr. Lima 450', 'San Martín de Porres', 'jose.paredes@example.com'),
    ('70000003', 'Rosa Milagros', 'Huamán Díaz', '976543210',
     'Calle Las Flores 230', 'Independencia', 'rosa.huaman@example.com')
ON CONFLICT (dni) DO NOTHING;

-- 6. Nuevos módulos: ciudadanos, solicitudes, rutas e incentivos.
--    Ampliación no destructiva de la base existente.
CREATE TABLE IF NOT EXISTS public.ciudadano (
    dni VARCHAR(8) PRIMARY KEY CHECK (dni ~ '^[0-9]{8}$'),
    nombre VARCHAR(120) NOT NULL CHECK (btrim(nombre) <> '')
);
CREATE TABLE IF NOT EXISTS public.solicitud_recojo (
    id_solicitud INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dni_ciudadano VARCHAR(8) NOT NULL REFERENCES public.ciudadano(dni),
    id_reciclador INTEGER REFERENCES public.reciclador(id_reciclador),
    direccion VARCHAR(180) NOT NULL CHECK (btrim(direccion) <> ''),
    distrito VARCHAR(80) NOT NULL CHECK (btrim(distrito) <> ''),
    material VARCHAR(30) NOT NULL CHECK (material IN ('Papel/cartón','Plástico','Vidrio','Metal','Otros')),
    kg_estimados NUMERIC(10,2) NOT NULL CHECK (kg_estimados > 0 AND kg_estimados <= 10000),
    fecha_solicitud TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(15) NOT NULL DEFAULT 'PENDIENTE'
        CHECK (estado IN ('PENDIENTE','ASIGNADA','COMPLETADA','CANCELADA')),
    CHECK ((estado IN ('ASIGNADA','COMPLETADA') AND id_reciclador IS NOT NULL) OR
           estado IN ('PENDIENTE','CANCELADA'))
);
CREATE TABLE IF NOT EXISTS public.ruta_recojo (
    id_ruta INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    id_solicitud INTEGER NOT NULL UNIQUE REFERENCES public.solicitud_recojo(id_solicitud),
    descripcion VARCHAR(240) NOT NULL CHECK (btrim(descripcion) <> ''),
    fecha_programada DATE NOT NULL,
    estado VARCHAR(15) NOT NULL DEFAULT 'PLANIFICADA'
        CHECK (estado IN ('PLANIFICADA','EN_RUTA','COMPLETADA','CANCELADA')),
    kg_reales NUMERIC(10,2) CHECK (kg_reales > 0 AND kg_reales <= 10000),
    fecha_actualizacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK ((estado = 'COMPLETADA' AND kg_reales IS NOT NULL) OR
           (estado <> 'COMPLETADA' AND kg_reales IS NULL))
);
CREATE TABLE IF NOT EXISTS public.movimiento_incentivo (
    id_movimiento INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dni_ciudadano VARCHAR(8) NOT NULL REFERENCES public.ciudadano(dni),
    id_ruta INTEGER UNIQUE REFERENCES public.ruta_recojo(id_ruta),
    puntos INTEGER NOT NULL CHECK (puntos <> 0),
    concepto VARCHAR(120) NOT NULL,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CHECK ((id_ruta IS NOT NULL AND puntos > 0) OR (id_ruta IS NULL AND puntos < 0))
);
CREATE INDEX IF NOT EXISTS idx_solicitud_estado ON public.solicitud_recojo(estado);
CREATE INDEX IF NOT EXISTS idx_movimiento_ciudadano ON public.movimiento_incentivo(dni_ciudadano);

-- Registrar una solicitud y al ciudadano en una sola transacción.
CREATE OR REPLACE FUNCTION public.fn_rb_solicitar(
    p_dni VARCHAR, p_nombre VARCHAR, p_direccion VARCHAR, p_distrito VARCHAR,
    p_material VARCHAR, p_kg NUMERIC
) RETURNS INTEGER LANGUAGE plpgsql AS $$
DECLARE v_id INTEGER;
BEGIN
    INSERT INTO public.ciudadano(dni,nombre) VALUES (p_dni,p_nombre)
    ON CONFLICT (dni) DO NOTHING;
    IF NOT EXISTS (SELECT 1 FROM public.ciudadano WHERE dni=p_dni AND nombre=p_nombre) THEN
        RAISE EXCEPTION 'El DNI ya está registrado con otro nombre';
    END IF;
    INSERT INTO public.solicitud_recojo(dni_ciudadano,direccion,distrito,material,kg_estimados)
    VALUES (p_dni,p_direccion,p_distrito,p_material,p_kg)
    RETURNING id_solicitud INTO v_id;
    RETURN v_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_rb_asignar(p_solicitud INTEGER,p_reciclador INTEGER)
RETURNS VOID LANGUAGE plpgsql AS $$
BEGIN
    -- Bloquea la fila de reciclador para que no cambie de estado durante la asignación.
    PERFORM 1 FROM public.reciclador WHERE id_reciclador=p_reciclador AND activo FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Seleccione un reciclador activo'; END IF;
    UPDATE public.solicitud_recojo SET id_reciclador=p_reciclador,estado='ASIGNADA'
    WHERE id_solicitud=p_solicitud AND estado='PENDIENTE';
    IF NOT FOUND THEN RAISE EXCEPTION 'La solicitud debe estar pendiente'; END IF;
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_rb_cancelar(p_solicitud INTEGER)
RETURNS VOID LANGUAGE plpgsql AS $$
BEGIN
    UPDATE public.solicitud_recojo SET estado='CANCELADA'
    WHERE id_solicitud=p_solicitud AND estado IN ('PENDIENTE','ASIGNADA');
    IF NOT FOUND THEN RAISE EXCEPTION 'La solicitud ya está cerrada'; END IF;
    UPDATE public.ruta_recojo SET estado='CANCELADA',fecha_actualizacion=CURRENT_TIMESTAMP
    WHERE id_solicitud=p_solicitud AND estado IN ('PLANIFICADA','EN_RUTA');
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_rb_planificar(p_solicitud INTEGER,p_descripcion VARCHAR,p_fecha DATE)
RETURNS INTEGER LANGUAGE plpgsql AS $$
DECLARE v_id INTEGER;
BEGIN
    PERFORM 1 FROM public.solicitud_recojo WHERE id_solicitud=p_solicitud AND estado='ASIGNADA' FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Asigne primero un reciclador a la solicitud'; END IF;
    INSERT INTO public.ruta_recojo(id_solicitud,descripcion,fecha_programada)
    VALUES(p_solicitud,p_descripcion,p_fecha) RETURNING id_ruta INTO v_id;
    RETURN v_id;
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_rb_iniciar(p_ruta INTEGER)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE v_solicitud INTEGER;
BEGIN
    SELECT id_solicitud INTO v_solicitud FROM public.ruta_recojo WHERE id_ruta=p_ruta;
    PERFORM 1 FROM public.solicitud_recojo WHERE id_solicitud=v_solicitud AND estado='ASIGNADA' FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Solicitud no disponible'; END IF;
    UPDATE public.ruta_recojo SET estado='EN_RUTA',fecha_actualizacion=CURRENT_TIMESTAMP
    WHERE id_ruta=p_ruta AND estado='PLANIFICADA';
    IF NOT FOUND THEN RAISE EXCEPTION 'La ruta debe estar planificada'; END IF;
END;
$$;

-- Cerrar ruta, completar solicitud y abonar puntos de forma atómica.
-- Política académica: 10 puntos por kg (redondeo hacia abajo del total),
-- más 20 puntos por recolección de 10 kg o más; mínimo 1 punto.
CREATE OR REPLACE FUNCTION public.fn_rb_completar(p_ruta INTEGER,p_kg NUMERIC,p_puntos INTEGER)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE v_solicitud INTEGER; v_dni VARCHAR(8); v_esperados INTEGER;
BEGIN
    IF p_kg IS NULL OR p_kg <= 0 OR p_kg > 10000 OR p_kg <> round(p_kg,2) THEN
        RAISE EXCEPTION 'Peso inválido';
    END IF;
    v_esperados := greatest(1,floor(p_kg*10)::INTEGER) + CASE WHEN p_kg >= 10 THEN 20 ELSE 0 END;
    IF p_puntos IS DISTINCT FROM v_esperados THEN RAISE EXCEPTION 'Cálculo de puntos inválido'; END IF;
    SELECT id_solicitud INTO v_solicitud FROM public.ruta_recojo WHERE id_ruta=p_ruta;
    SELECT dni_ciudadano INTO v_dni FROM public.solicitud_recojo
    WHERE id_solicitud=v_solicitud AND estado='ASIGNADA' FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Solicitud no disponible'; END IF;
    PERFORM 1 FROM public.ciudadano WHERE dni=v_dni FOR UPDATE;
    UPDATE public.ruta_recojo SET estado='COMPLETADA',kg_reales=p_kg,fecha_actualizacion=CURRENT_TIMESTAMP
    WHERE id_ruta=p_ruta AND estado='EN_RUTA';
    IF NOT FOUND THEN RAISE EXCEPTION 'Inicie la ruta antes de completarla'; END IF;
    UPDATE public.solicitud_recojo SET estado='COMPLETADA' WHERE id_solicitud=v_solicitud;
    INSERT INTO public.movimiento_incentivo(dni_ciudadano,id_ruta,puntos,concepto)
    VALUES(v_dni,p_ruta,p_puntos,'Recojo completado');
END;
$$;

CREATE OR REPLACE FUNCTION public.fn_rb_canjear(p_dni VARCHAR,p_puntos INTEGER)
RETURNS VOID LANGUAGE plpgsql AS $$
DECLARE v_saldo BIGINT;
BEGIN
    IF p_puntos IS NULL OR p_puntos <= 0 THEN RAISE EXCEPTION 'Puntos inválidos'; END IF;
    PERFORM 1 FROM public.ciudadano WHERE dni=p_dni FOR UPDATE;
    IF NOT FOUND THEN RAISE EXCEPTION 'Ciudadano no registrado'; END IF;
    SELECT coalesce(sum(puntos),0) INTO v_saldo FROM public.movimiento_incentivo WHERE dni_ciudadano=p_dni;
    IF v_saldo < p_puntos THEN RAISE EXCEPTION 'Saldo de puntos insuficiente'; END IF;
    INSERT INTO public.movimiento_incentivo(dni_ciudadano,puntos,concepto)
    VALUES(p_dni,-p_puntos,'Canje académico');
END;
$$;

CREATE OR REPLACE VIEW public.v_rb_saldos AS
SELECT c.dni,c.nombre,coalesce(sum(m.puntos),0) AS saldo
FROM public.ciudadano c LEFT JOIN public.movimiento_incentivo m ON m.dni_ciudadano=c.dni
GROUP BY c.dni,c.nombre;

CREATE OR REPLACE VIEW public.v_rb_reporte_material AS
SELECT s.material,count(*) AS recolecciones,sum(r.kg_reales) AS kg
FROM public.solicitud_recojo s JOIN public.ruta_recojo r USING (id_solicitud)
WHERE r.estado='COMPLETADA' GROUP BY s.material;
CREATE OR REPLACE VIEW public.v_rb_reporte_distrito AS
SELECT s.distrito,count(*) AS recolecciones,sum(r.kg_reales) AS kg
FROM public.solicitud_recojo s JOIN public.ruta_recojo r USING (id_solicitud)
WHERE r.estado='COMPLETADA' GROUP BY s.distrito;

COMMIT;

-- 6. Verificación de la instalación (solo lectura).
SELECT current_database() AS base_de_datos,
       to_regprocedure('public.fn_registrar_reciclador(character,character varying,character varying,character varying,character varying,character varying,character varying)')
       AS funcion_instalada;

SELECT * FROM public.reciclador ORDER BY id_reciclador;

-- Consultas opcionales (seleccionar y ejecutar si se necesitan):
-- SELECT * FROM public.reciclador WHERE dni = '70000001';
-- SELECT distrito, COUNT(*) AS total_recicladores
-- FROM public.reciclador GROUP BY distrito ORDER BY total_recicladores DESC;

-- Verificar nuevos módulos:
SELECT * FROM public.v_rb_saldos;
SELECT * FROM public.v_rb_reporte_material;
SELECT * FROM public.v_rb_reporte_distrito;
