package Home;

import Model.WebModel;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@WebServlet("/filter")
public class FilterServlet extends HttpServlet {
    private WebRepository repository = new WebRepository();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String mauSac = req.getParameter("mauSac");
        String chatLieu = req.getParameter("chatLieu");
        String size = req.getParameter("size");

        List<WebModel> danhSachAo = repository.getAll();

        // Lọc theo màu sắc
        if (mauSac != null && !mauSac.isEmpty()) {
            danhSachAo = danhSachAo.stream()
                    .filter(ao -> ao.getMauAo().toLowerCase().contains(mauSac.toLowerCase()))
                    .collect(Collectors.toList());
        }

        // Lọc theo chất liệu
        if (chatLieu != null && !chatLieu.isEmpty()) {
            danhSachAo = danhSachAo.stream()
                    .filter(ao -> ao.getChatLieu().equalsIgnoreCase(chatLieu))
                    .collect(Collectors.toList());
        }

        // Lọc theo size
        if (size != null && !size.isEmpty()) {
            danhSachAo = danhSachAo.stream()
                    .filter(ao -> ao.getSizeAo().contains(size))
                    .collect(Collectors.toList());
        }

        req.setAttribute("danhSachAo", danhSachAo);
        req.setAttribute("selectedMau", mauSac);
        req.setAttribute("selectedChatLieu", chatLieu);
        req.setAttribute("selectedSize", size);
        req.getRequestDispatcher("/trang-chu.jsp").forward(req, resp);
    }
}