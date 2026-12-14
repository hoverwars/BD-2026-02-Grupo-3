-- Validate luggage types, positive measurements
-- and allowed dimensions and weight.

ALTER TABLE Maleta

    ADD CONSTRAINT chk_maleta_tipo
        CHECK (
            tipo IN ('cabina', 'bodega')
            ),

ADD CONSTRAINT chk_maleta_medidas_positivas
CHECK (
    peso > 0
    AND largo > 0
    AND ancho > 0
    AND altura > 0
),

ADD CONSTRAINT chk_maleta_limites
CHECK (
    (
        tipo = 'cabina'
        AND peso <= 10
        AND largo <= 55
        AND ancho <= 35
        AND altura <= 25
    )
    OR
    (
        tipo = 'bodega'
        AND peso <= 23
        AND (largo + ancho + altura) <= 158
    )
);