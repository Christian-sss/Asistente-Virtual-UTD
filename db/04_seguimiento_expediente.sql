-- =====================================================================
-- Migración: seguimiento de expedientes (RF-10).
--
-- Solo es necesaria en una base creada ANTES de este cambio. Una base nueva
-- creada con 01_esquema.sql y 02_datos.sql ya tiene las tablas y los datos.
-- Se puede ejecutar más de una vez: no duplica tablas ni datos.
-- =====================================================================
BEGIN;

CREATE TABLE IF NOT EXISTS expediente (
    numero          CHAR(7)      PRIMARY KEY CHECK (numero ~ '^[0-9]{7}$'),
    dni_hash        CHAR(64)     NOT NULL,
    id_tramite      INTEGER      REFERENCES tramite ON DELETE SET NULL,
    fecha_recepcion TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS movimiento_expediente (
    id_movimiento   SERIAL PRIMARY KEY,
    numero          CHAR(7)      NOT NULL REFERENCES expediente ON DELETE CASCADE,
    estado          VARCHAR(20)  NOT NULL
                    CHECK (estado IN ('RECIBIDO', 'DERIVADO', 'EN_TRAMITE', 'OBSERVADO', 'ATENDIDO', 'ARCHIVADO')),
    id_dependencia  INTEGER      REFERENCES dependencia ON DELETE SET NULL,
    detalle         VARCHAR(300),
    fecha           TIMESTAMP    NOT NULL DEFAULT now()
);
CREATE INDEX IF NOT EXISTS idx_movimiento_expediente ON movimiento_expediente (numero, fecha);

-- Expedientes de demostración para el seguimiento (RF-10). DNI de prueba: 70451236.
-- Las fechas son relativas al día de carga para que el ejemplo siempre se vea reciente.
INSERT INTO expediente (numero, dni_hash, id_tramite, fecha_recepcion) VALUES
    ('0123456', encode(sha256(convert_to('70451236', 'UTF8')), 'hex'), 1, current_date - 2 + time '09:12'),
    ('0234567', encode(sha256(convert_to('70451236', 'UTF8')), 'hex'), 2, current_date - 5 + time '10:05'),
    ('0345678', encode(sha256(convert_to('70451236', 'UTF8')), 'hex'), 3, current_date - 9 + time '08:47')
ON CONFLICT (numero) DO NOTHING;

INSERT INTO movimiento_expediente (numero, estado, id_dependencia, detalle, fecha)
SELECT m.numero, m.estado, (SELECT id_dependencia FROM dependencia WHERE sigla = m.sigla), m.detalle, m.fecha
FROM (VALUES
    ('0123456', 'RECIBIDO',   'UTD',   'Mesa de partes de la UTD registró el expediente y entregó el cargo.', current_date - 2 + time '09:12'),
    ('0123456', 'DERIVADO',   'DSARC', 'Enviado a la oficina responsable de emitir la constancia.',           current_date - 2 + time '11:40'),
    ('0123456', 'EN_TRAMITE', 'DSARC', 'La oficina está evaluando la solicitud dentro del plazo del TUPA.',   current_date - 1 + time '08:30'),
    ('0234567', 'RECIBIDO',   'UTD',   'Mesa de partes de la UTD registró el expediente y entregó el cargo.', current_date - 5 + time '10:05'),
    ('0234567', 'DERIVADO',   'DSARC', 'Enviado a la oficina responsable de emitir el certificado.',          current_date - 5 + time '12:20'),
    ('0234567', 'OBSERVADO',  'DSARC', 'Falta el recibo de pago de un semestre. Preséntelo en la UTD dentro de los dos días hábiles siguientes.', current_date - 3 + time '09:15'),
    ('0345678', 'RECIBIDO',   'UTD',   'Mesa de partes de la UTD registró el expediente y entregó el cargo.', current_date - 9 + time '08:47'),
    ('0345678', 'DERIVADO',   'DEC',   'Enviado al Decanato de la facultad.',                                 current_date - 9 + time '10:30'),
    ('0345678', 'EN_TRAMITE', 'DEC',   'El Decanato está verificando la culminación del currículo de estudios.', current_date - 8 + time '09:00'),
    ('0345678', 'ATENDIDO',   'UTD',   'Constancia lista: recójala en la ventanilla de la UTD con su cargo y DNI.', current_date - 1 + time '14:10')
) AS m (numero, estado, sigla, detalle, fecha)
WHERE NOT EXISTS (SELECT 1 FROM movimiento_expediente x WHERE x.numero = m.numero);

COMMIT;
