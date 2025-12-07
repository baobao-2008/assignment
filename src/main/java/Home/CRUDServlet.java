package Home;

import Model.User;
import Model.WebModel;
import Repository.WebRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;

@WebServlet({"/admin-crud", "/admin-add", "/admin-edit", "/admin-delete", "/admin-detail"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10,      // 10MB
        maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class CRUDServlet extends HttpServlet {
    private WebRepository repository = new WebRepository();
    private static final String UPLOAD_DIRECTORY = "Assignment/Uploaded_Images";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        // Kiểm tra quyền truy cập (bắt buộc phải đăng nhập và có quyền quản lý)
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.canManageProducts()) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }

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

        // Kiểm tra quyền POST
        HttpSession session = req.getSession();
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null || !currentUser.canManageProducts()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        switch (path) {
            case "/admin-add":
                addProduct(req, resp, currentUser);
                break;
            case "/admin-edit":
                updateProduct(req, resp, currentUser);
                break;
        }
    }

    // ==================== VIEW METHODS ====================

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
            if (ao != null) {
                req.setAttribute("ao", ao);
                req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin-crud?error=ProductNotFound");
            }
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/admin-crud");
        }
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

    // ==================== ACTION METHODS (CRUD) ====================

    private void addProduct(HttpServletRequest req, HttpServletResponse resp, User user)
            throws IOException, ServletException {
        try {
            // 1. Lấy dữ liệu TIẾNG VIỆT
            String tenAo = req.getParameter("tenAo");
            String chatLieu = req.getParameter("chatLieu");
            String mauAo = req.getParameter("mauAo");

            // ✅ 2. LẤY DỮ LIỆU TIẾNG ANH
            String tenAo_EN = req.getParameter("tenAo_EN");
            String chatLieu_EN = req.getParameter("chatLieu_EN");
            String mauAo_EN = req.getParameter("mauAo_EN");

            // 3. Các trường khác
            String sizeAo = req.getParameter("sizeAo");
            String soLuongStr = req.getParameter("soLuong");
            String giaStr = req.getParameter("gia");
            String isHot = req.getParameter("isHot");

            // 4. Validate
            if (tenAo == null || tenAo.trim().isEmpty()) {
                throw new Exception("Tên áo không được để trống!");
            }

            int soLuong = Integer.parseInt(soLuongStr.trim());
            double gia = Double.parseDouble(giaStr.trim());

            // 5. Tạo object WebModel
            WebModel ao = new WebModel();
            ao.setTenAo(tenAo.trim());
            ao.setChatLieu(chatLieu.trim());
            ao.setMauAo(mauAo.trim());

            // ✅ SET CÁC TRƯỜNG TIẾNG ANH
            ao.setTenAo_EN(tenAo_EN != null ? tenAo_EN.trim() : null);
            ao.setChatLieu_EN(chatLieu_EN != null ? chatLieu_EN.trim() : null);
            ao.setMauAo_EN(mauAo_EN != null ? mauAo_EN.trim() : null);

            ao.setSizeAo(sizeAo.trim());
            ao.setSoLuong(soLuong);
            ao.setGia(gia);
            ao.setHot("on".equals(isHot));

            // 6. Xử lý Upload ảnh
            String imagePath = uploadImage(req);
            ao.setHinhAnh(imagePath);

            // 7. Lưu vào DB
            if (repository.add(ao)) {
                repository.logProductChange("INSERT", ao.getTenAo(),
                        "Thêm sản phẩm mới (SL: " + soLuong + ", Giá: " + gia + ")", user.getUsername());

                resp.sendRedirect(req.getContextPath() + "/admin-crud?success=Added");
            } else {
                throw new Exception("Lỗi Database: Không thể thêm sản phẩm");
            }

        } catch (Exception e) {
            req.setAttribute("error", e.getMessage());
            req.getRequestDispatcher("/admin-form.jsp").forward(req, resp);
        }
    }

    // ==================== CẬP NHẬT PHƯƠNG THỨC updateProduct ====================
    private void updateProduct(HttpServletRequest req, HttpServletResponse resp, User user)
            throws IOException, ServletException {
        try {
            // 1. Lấy ID và check tồn tại
            int id = Integer.parseInt(req.getParameter("id"));
            WebModel oldProduct = repository.getById(id);

            // 2. Lấy dữ liệu TIẾNG VIỆT
            String tenAo = req.getParameter("tenAo");
            String chatLieu = req.getParameter("chatLieu");
            String mauAo = req.getParameter("mauAo");

            // ✅ 3. LẤY DỮ LIỆU TIẾNG ANH
            String tenAo_EN = req.getParameter("tenAo_EN");
            String chatLieu_EN = req.getParameter("chatLieu_EN");
            String mauAo_EN = req.getParameter("mauAo_EN");

            String sizeAo = req.getParameter("sizeAo");
            int soLuong = Integer.parseInt(req.getParameter("soLuong"));
            double gia = Double.parseDouble(req.getParameter("gia"));
            boolean isHot = "on".equals(req.getParameter("isHot"));

            // 4. Cập nhật object
            WebModel ao = new WebModel();
            ao.setId(id);
            ao.setTenAo(tenAo.trim());
            ao.setChatLieu(chatLieu);
            ao.setMauAo(mauAo);

            // ✅ SET CÁC TRƯỜNG TIẾNG ANH
            ao.setTenAo_EN(tenAo_EN != null ? tenAo_EN.trim() : null);
            ao.setChatLieu_EN(chatLieu_EN != null ? chatLieu_EN.trim() : null);
            ao.setMauAo_EN(mauAo_EN != null ? mauAo_EN.trim() : null);

            ao.setSizeAo(sizeAo);
            ao.setSoLuong(soLuong);
            ao.setGia(gia);
            ao.setHot(isHot);

            // 5. Xử lý ảnh
            Part filePart = req.getPart("hinhAnh");
            if (filePart != null && filePart.getSize() > 0) {
                ao.setHinhAnh(uploadImage(req));
            } else {
                ao.setHinhAnh(req.getParameter("oldHinhAnh"));
            }

            // 6. Update DB
            if (repository.update(ao)) {
                String changeLog = "Cập nhật thông tin. ";
                if (oldProduct.getSoLuong() != soLuong) {
                    changeLog += "SL: " + oldProduct.getSoLuong() + "->" + soLuong + ". ";
                }
                if (oldProduct.getGia() != gia) {
                    changeLog += "Giá: " + oldProduct.getGia() + "->" + gia + ".";
                }

                repository.logProductChange("UPDATE", ao.getTenAo(), changeLog, user.getUsername());
                resp.sendRedirect(req.getContextPath() + "/admin-crud?success=Updated");
            } else {
                throw new Exception("Lỗi Database: Không thể cập nhật");
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.sendRedirect(req.getContextPath() + "/admin-crud?error=" + e.getMessage());
        }
    }

    private void deleteProduct(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession();
            User user = (User) session.getAttribute("currentUser");

            int id = Integer.parseInt(req.getParameter("id"));
            WebModel product = repository.getById(id); // Lấy tên trước khi xóa để ghi log

            if (product != null && repository.delete(id)) {
                // ✅ GHI LOG: Xóa
                repository.logProductChange("DELETE", product.getTenAo(),
                        "Đã xóa sản phẩm ID: " + id, user.getUsername());

                resp.sendRedirect(req.getContextPath() + "/admin-crud?success=Deleted");
            } else {
                resp.sendRedirect(req.getContextPath() + "/admin-crud?error=Failed");
            }
        } catch (Exception e) {
            resp.sendRedirect(req.getContextPath() + "/admin-crud?error=Error");
        }
    }

    // ==================== HELPER METHODS ====================

    private String uploadImage(HttpServletRequest req) throws IOException, ServletException {
        try {
            Part filePart = req.getPart("hinhAnh");
            if (filePart == null || filePart.getSize() == 0) {
                return "/Assignment/default-image.jpg";
            }

            String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String timeStamp = String.valueOf(System.currentTimeMillis());
            // Lấy đuôi file (jpg, png...)
            String extension = "";
            int i = fileName.lastIndexOf('.');
            if (i > 0) {
                extension = fileName.substring(i);
            }

            String uniqueFileName = "prod_" + timeStamp + extension;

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
            System.err.println("Upload Error: " + e.getMessage());
            return "/Assignment/default-image.jpg";
        }
    }

}