package Home;

import Model.WebModel; // Import Model
import Repository.BannerRepository;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@WebServlet("/trang-chu")
public class MainWeb extends HttpServlet {
    private WebRepository webRepo = new WebRepository();
    private BannerRepository bannerRepo = new BannerRepository(); // Mới

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("danhSachAo", webRepo.getAll());
        req.setAttribute("goiYSanPham", webRepo.getSuggestedHotProducts(50));

        // Load Banner động
        req.setAttribute("listBanners", bannerRepo.getActiveBanners());

        req.getRequestDispatcher("/trang-chu.jsp").forward(req, resp);
    }
}