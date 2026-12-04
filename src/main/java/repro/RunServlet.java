package repro;

import java.io.IOException;

import javax.annotation.Resource;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.transaction.UserTransaction;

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
