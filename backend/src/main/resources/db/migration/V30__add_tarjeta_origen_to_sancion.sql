ALTER TABLE sancion
    ADD COLUMN id_tarjeta_origen BIGINT NULL;

ALTER TABLE sancion
    ADD CONSTRAINT fk_sancion_tarjeta_origen
        FOREIGN KEY (id_tarjeta_origen)
            REFERENCES tarjeta(id_tarjeta);