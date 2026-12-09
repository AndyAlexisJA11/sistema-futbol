ALTER TABLE partido
ADD COLUMN definido_por_penales BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN id_equipo_ganador_penales BIGINT NULL,
ADD CONSTRAINT fk_partido_ganador_penales
FOREIGN KEY (id_equipo_ganador_penales)
REFERENCES equipo(id_equipo);