package repro;

import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.stream.Stream;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.spi.PersistenceProvider;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * The same scenario on three runtimes. Every case asserts the correct behaviour, so a bug shows up as a failure.
 * Expected: EmbeddedElementCollection with a new employee fails on EclipseLink, inside and outside Liberty;
 * everything else passes, and Hibernate passes everything.
 */
class MergeIT {

    static Stream<Arguments> cases() {
        return Stream.of("EmbeddedElementCollection", "DirectElementCollection", "EmbeddedOneToMany")
                .flatMap(model -> Stream.of("new", "existing").map(employee -> arguments(model, employee)));
    }

    @ParameterizedTest(name = "{0}, {1} employee")
    @MethodSource("cases")
    void liberty(String model, String employee) throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create("http://localhost:9080/run?model=" + model + "&employee=" + employee)).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            fail(response.body());
        }
    }

    @ParameterizedTest(name = "{0}, {1} employee")
    @MethodSource("cases")
    void eclipselink(String model, String employee) throws Exception {
        outsideLiberty(new org.eclipse.persistence.jpa.PersistenceProvider(), model, employee);
    }

    @ParameterizedTest(name = "{0}, {1} employee")
    @MethodSource("cases")
    void hibernate(String model, String employee) throws Exception {
        outsideLiberty(new org.hibernate.jpa.HibernatePersistenceProvider(), model, employee);
    }

    static void outsideLiberty(PersistenceProvider provider, String model, String employee) throws Exception {
        EntityManagerFactory emf = provider.createEntityManagerFactory("repro", Map.of(
                "jakarta.persistence.provider", provider.getClass().getName(),
                "jakarta.persistence.transactionType", "RESOURCE_LOCAL",
                "jakarta.persistence.jdbc.driver", "org.hsqldb.jdbc.JDBCDriver",
                "jakarta.persistence.jdbc.url", "jdbc:hsqldb:mem:repro",
                "jakarta.persistence.jdbc.user", "SA",
                "eclipselink.logging.level.sql", "FINE",
                "eclipselink.logging.parameters", "true"));
        try {
            EntityManager em = emf.createEntityManager();
            EntityTransaction tx = em.getTransaction();
            // Liberty's EntityManager is transaction-scoped; clearing after each commit does the same here
            Scenario.run(em, new Scenario.Tx(tx::begin, () -> { tx.commit(); em.clear(); }, tx::rollback), model, employee);
        } finally {
            emf.close();
        }
    }
}
