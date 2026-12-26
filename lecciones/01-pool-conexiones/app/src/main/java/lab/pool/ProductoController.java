package lab.pool;

import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductoController {

    private static final Logger log = LoggerFactory.getLogger(ProductoController.class);
    private static final String BUSCAR = "SELECT id, nombre, precio FROM productos WHERE id = ?";

    private final JdbcTemplate jdbc;
    private final TransactionTemplate transaccion;
    private final CotizadorEnvios cotizador;
    private final boolean llamadaDentroDeTransaccion;

    public ProductoController(JdbcTemplate jdbc, TransactionTemplate transaccion, CotizadorEnvios cotizador,
                            @Value("${lab.llamada-dentro-de-transaccion}") boolean llamadaDentroDeTransaccion) {
        this.jdbc = jdbc;
        this.transaccion = transaccion;
        this.cotizador = cotizador;
        this.llamadaDentroDeTransaccion = llamadaDentroDeTransaccion;
    }

    @GetMapping("/api/productos/{id}")
    public Map<String, Object> detalle(@PathVariable long id) {
        return llamadaDentroDeTransaccion ? conFallo(id) : corregido(id);
    }

    /** La conexión queda tomada mientras esperamos al servicio externo. */
    private Map<String, Object> conFallo(long id) {
        return transaccion.execute(estado -> {
            Map<String, Object> producto = jdbc.queryForMap(BUSCAR, id);
            producto.put("envio", cotizador.cotizar(id));
            return producto;
        });
    }

    /** Se usa la conexión, se devuelve al pool y recién entonces se llama al servicio externo. */
    private Map<String, Object> corregido(long id) {
        Map<String, Object> producto = transaccion.execute(estado -> jdbc.queryForMap(BUSCAR, id));
        producto.put("envio", cotizador.cotizar(id));
        return producto;
    }

    @ExceptionHandler(CannotCreateTransactionException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> sinConexiones(CannotCreateTransactionException e) {
        log.error("No se pudo obtener una conexión: {}", e.getMostSpecificCause().getMessage());
        return Map.of("error", "No hay conexiones disponibles");
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> noExiste() {
        return Map.of("error", "Producto no encontrado");
    }
}
