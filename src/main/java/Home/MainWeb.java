package Home;

import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/trang-chu")
public class MainWeb extends HttpServlet {
    private WebRepository repository = new WebRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("danhSachAo", repository.getAll());
        req.getRequestDispatcher("/trang-chu.jsp").forward(req, resp);
    }
}