package repro;

import java.io.IOException;

import jakarta.annotation.Resource;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.UserTransaction;

/** Runs the scenario inside Liberty, e.g. {@code GET /run?model=EmbeddedElementCollection&employee=new}. */
@WebServlet("/run")
public class RunServlet extends HttpServlet {

    @PersistenceContext EntityManager em;
    @Resource UserTransaction utx;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        try {
            Scenario.run(em, new Scenario.Tx(utx::begin, utx::commit, utx::rollback),
                    request.getParameter("model"), request.getParameter("employee"));
            response.getWriter().println("OK");
        } catch (Throwable t) {
            response.setStatus(500);
            t.printStackTrace(response.getWriter());
        }
    }
}
