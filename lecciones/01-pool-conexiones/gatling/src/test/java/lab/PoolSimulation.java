package lab;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class PoolSimulation extends Simulation {

    // Cambia estos valores para experimentar
    private static final String URL = System.getProperty("url", "http://host.docker.internal:8088");
    private static final int PETICIONES_POR_SEGUNDO = Integer.getInteger("rps", 50);
    private static final int SEGUNDOS = Integer.getInteger("segundos", 90);

    HttpProtocolBuilder protocolo = http.baseUrl(URL).acceptHeader("application/json").shareConnections();

    ScenarioBuilder verProducto = scenario("Ver un producto")
            .exec(session -> session.set("id", ThreadLocalRandom.current().nextInt(1, 101)))
            .exec(http("Detalle de producto").get("/api/productos/#{id}").check(status().is(200)));

    {
        setUp(verProducto.injectOpen(
                rampUsersPerSec(5).to(PETICIONES_POR_SEGUNDO).during(Duration.ofSeconds(30)),
                constantUsersPerSec(PETICIONES_POR_SEGUNDO).during(Duration.ofSeconds(SEGUNDOS))))
            .protocols(protocolo)
            .assertions(
                global().responseTime().percentile(95.0).lt(1000),
                global().failedRequests().percent().lt(1.0));
    }
}
