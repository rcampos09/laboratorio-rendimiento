CREATE TABLE IF NOT EXISTS productos (
  id     BIGINT PRIMARY KEY,
  nombre TEXT NOT NULL,
  precio INT NOT NULL
);

-- Catálogo de ejemplo: 100 artículos de computación
INSERT INTO productos (id, nombre, precio)
SELECT n,
       (ARRAY['Teclado mecánico', 'Mouse inalámbrico', 'Monitor 24 pulgadas', 'Disco SSD 1 TB', 'Memoria RAM 16 GB',
              'Audífonos con micrófono', 'Cámara web', 'Router WiFi', 'Tarjeta de video', 'Fuente de poder'])[1 + (n - 1) % 10]
         || ' modelo ' || n,
       14990 + (n % 10) * 5000
FROM generate_series(1, 100) AS n
ON CONFLICT (id) DO NOTHING;
