package lab.pool;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** Simula un servicio externo (la empresa de despacho) que tarda en responder. */
@Component
public class CotizadorEnvios {

    private final long demoraMs;

    public CotizadorEnvios(@Value("${lab.demora-ms}") long demoraMs) {
        this.demoraMs = demoraMs;
    }

    public int cotizar(long productoId) {
        try {
            Thread.sleep(demoraMs);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 2990 + (int) (productoId % 5) * 500;
    }
}
