CREATE TABLE reapertura_reporte (
                                    id_reapertura BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    id_partido BIGINT NOT NULL,
                                    motivo VARCHAR(255) NOT NULL,
                                    fecha_reapertura DATETIME NOT NULL,

                                    CONSTRAINT fk_reapertura_partido
                                        FOREIGN KEY (id_partido)
                                            REFERENCES partido(id_partido)
);