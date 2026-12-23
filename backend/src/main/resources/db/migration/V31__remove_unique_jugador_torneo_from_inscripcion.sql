CREATE INDEX idx_inscripcion_jugador
    ON inscripcion(id_jugador);

ALTER TABLE inscripcion
DROP INDEX uk_inscripcion_jugador_torneo;