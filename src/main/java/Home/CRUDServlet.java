package Home;

import Model.WebModel;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@WebServlet({"/admin-crud", "/admin-add", "/admin-edit", "/admin-delete", "/admin-detail"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2,
        maxFileSize = 1024 * 1024 * 10,
        maxRequestSize = 1024 * 1024 * 50
)
public class CRUDServlet extends HttpServlet {
    private WebRepository repository = new WebRepository();
    private static final String UPLOAD_DIRECTORY = "Assignment/Uploaded_Images";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        switch (path) {
            case "/admin-crud":
                showAdminPage(req, resp);
                break;
            case "/admin-add":
                showAddForm(req, resp);
                break;
            case "/admin-edit":
                showEditForm(req, resp);
                break;
            case "/admin-delete":
                deleteProduct(req, resp);
                break;
            case "/admin-detail":
                showDetail(req, resp);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        req.setCharacterEncoding("UTF-8");

        switch (path) {
            case "/admin-add":
                addProduct(req, resp);
                break;
            case "/admin-edit":
                updateProduct(req, resp);
                break;
        }
    }

    private void showAdminPage(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("danhSachAo", repository.getAll());
        req.getRequestDispatcher("/admin-crud.jsp").forward(req, resp);
    }

    private void showAddForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
    }

    private void showEditForm(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(req.getParameter("id"));
            WebModel ao = repository.getById(id);
            req.setAttribute("ao", ao);
            req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/admin-crud");
        }
    }

    private void addProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            // Lấy dữ liệu từ form
            String tenAo = req.getParameter("tenAo");
            String chatLieu = req.getParameter("chatLieu");
            String mauAo = req.getParameter("mauAo");
            String sizeAo = req.getParameter("sizeAo");
            String soLuongStr = req.getParameter("soLuong");
            String giaStr = req.getParameter("gia");
            String isHot = req.getParameter("isHot");

            // Validate dữ liệu
            if (tenAo == null || tenAo.trim().isEmpty()) {
                throw new Exception("Tên áo không được để trống!");
            }
            if (chatLieu == null || chatLieu.trim().isEmpty()) {
                throw new Exception("Chất liệu không được để trống!");
            }
            if (mauAo == null || mauAo.trim().isEmpty()) {
                throw new Exception("Màu áo không được để trống!");
            }
            if (sizeAo == null || sizeAo.trim().isEmpty()) {
                throw new Exception("Size áo không được để trống!");
            }

            // Parse số lượng
            int soLuong = 0;
            if (soLuongStr != null && !soLuongStr.trim().isEmpty()) {
                try {
                    soLuong = Integer.parseInt(soLuongStr.trim());
                } catch (NumberFormatException e) {
                    throw new Exception("Số lượng phải là số nguyên!");
                }
            }

            // Parse giá
            double gia = 0.0;
            if (giaStr != null && !giaStr.trim().isEmpty()) {
                try {
                    gia = Double.parseDouble(giaStr.trim());
                } catch (NumberFormatException e) {
                    throw new Exception("Giá phải là số!");
                }
            }

            // Tạo object WebModel
            WebModel ao = new WebModel();
            ao.setTenAo(tenAo.trim());
            ao.setChatLieu(chatLieu.trim());
            ao.setMauAo(mauAo.trim());
            ao.setSizeAo(sizeAo.trim());
            ao.setSoLuong(soLuong);
            ao.setGia(gia);
            ao.setHot(isHot != null && isHot.equals("on"));

            // Upload ảnh
            String imagePath = uploadImage(req);
            ao.setHinhAnh(imagePath);

            // Lưu vào repository
            repository.add(ao);

            // Redirect về trang danh sách
            resp.sendRedirect(req.getContextPath() + "/admin-crud");

        } catch (Exception e) {
            // Hiển thị lỗi
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
        }
    }

    private void updateProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        try {
            // Lấy ID
            String idStr = req.getParameter("id");
            if (idStr == null || idStr.trim().isEmpty()) {
                throw new Exception("ID không hợp lệ!");
            }
            int id = Integer.parseInt(idStr.trim());

            // Lấy dữ liệu từ form
            String tenAo = req.getParameter("tenAo");
            String chatLieu = req.getParameter("chatLieu");
            String mauAo = req.getParameter("mauAo");
            String sizeAo = req.getParameter("sizeAo");
            String soLuongStr = req.getParameter("soLuong");
            String giaStr = req.getParameter("gia");
            String isHot = req.getParameter("isHot");

            // Validate
            if (tenAo == null || tenAo.trim().isEmpty()) {
                throw new Exception("Tên áo không được để trống!");
            }

            // Parse số lượng
            int soLuong = 0;
            if (soLuongStr != null && !soLuongStr.trim().isEmpty()) {
                try {
                    soLuong = Integer.parseInt(soLuongStr.trim());
                } catch (NumberFormatException e) {
                    throw new Exception("Số lượng phải là số nguyên!");
                }
            }

            // Parse giá
            double gia = 0.0;
            if (giaStr != null && !giaStr.trim().isEmpty()) {
                try {
                    gia = Double.parseDouble(giaStr.trim());
                } catch (NumberFormatException e) {
                    throw new Exception("Giá phải là số!");
                }
            }

            // Tạo object
            WebModel ao = new WebModel();
            ao.setId(id);
            ao.setTenAo(tenAo.trim());
            ao.setChatLieu(chatLieu != null ? chatLieu.trim() : "");
            ao.setMauAo(mauAo != null ? mauAo.trim() : "");
            ao.setSizeAo(sizeAo != null ? sizeAo.trim() : "");
            ao.setSoLuong(soLuong);
            ao.setGia(gia);
            ao.setHot(isHot != null && isHot.equals("on"));

            // Xử lý ảnh
            Part filePart = req.getPart("hinhAnh");
            if (filePart != null && filePart.getSize() > 0) {
                String imagePath = uploadImage(req);
                ao.setHinhAnh(imagePath);
            } else {
                String oldPath = req.getParameter("oldHinhAnh");
                ao.setHinhAnh(oldPath != null ? oldPath : "/Assignment/default-image.jpg");
            }

            // Update
            repository.update(ao);
            resp.sendRedirect(req.getContextPath() + "/admin-crud");

        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                WebModel ao = repository.getById(id);
                req.setAttribute("ao", ao);
            } catch (Exception ex) {
                // Ignore
            }
            req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
        }
    }

    private void deleteProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.trim().isEmpty()) {
                int id = Integer.parseInt(idStr.trim());
                repository.delete(id);
            }
        } catch (Exception e) {
            // Log error
        }
        resp.sendRedirect(req.getContextPath() + "/admin-crud");
    }

    private void showDetail(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            String idStr = req.getParameter("id");
            if (idStr != null && !idStr.trim().isEmpty()) {
                int id = Integer.parseInt(idStr.trim());
                WebModel ao = repository.getById(id);
                req.setAttribute("ao", ao);
            }
            req.getRequestDispatcher("/detail.jsp").forward(req, resp);
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/admin-crud");
        }
    }

    private String uploadImage(HttpServletRequest req) throws IOException, ServletException {
        try {
            Part filePart = req.getPart("hinhAnh");

            if (filePart == null || filePart.getSize() == 0) {
                return "/Assignment/default-image.jpg";
            }

            String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String timeStamp = String.valueOf(System.currentTimeMillis());
            String extension = fileName.substring(fileName.lastIndexOf("."));
            String uniqueFileName = "product_" + timeStamp + extension;

            String applicationPath = req.getServletContext().getRealPath("");
            String uploadPath = applicationPath + File.separator + UPLOAD_DIRECTORY;

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String filePath = uploadPath + File.separator + uniqueFileName;
            filePart.write(filePath);

            return "/" + UPLOAD_DIRECTORY + "/" + uniqueFileName;

        } catch (Exception e) {
            return "/Assignment/default-image.jpg";
        }
    }
}