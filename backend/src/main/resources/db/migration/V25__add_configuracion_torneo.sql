ALTER TABLE torneo
    ADD COLUMN cantidad_equipos INT NOT NULL DEFAULT 32,
    ADD COLUMN cantidad_vueltas INT NOT NULL DEFAULT 1;