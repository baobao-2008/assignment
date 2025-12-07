package Controller;

import Model.Banner;
import Model.User;
import Repository.BannerRepository;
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

@WebServlet({"/admin-banner", "/admin-banner-add", "/admin-banner-delete", "/admin-banner-toggle"})
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024 * 2, // 2MB
        maxFileSize = 1024 * 1024 * 10,      // 10MB
        maxRequestSize = 1024 * 1024 * 50    // 50MB
)
public class AdminBannerServlet extends HttpServlet {
    private BannerRepository bannerRepo = new BannerRepository();
    // Thư mục lưu ảnh (Đảm bảo folder này tồn tại trong webapp)
    private static final String UPLOAD_DIRECTORY = "Assignment/Banner";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkAdmin(req, resp)) return; // Nếu không phải admin thì dừng

        String path = req.getServletPath();

        if (path.equals("/admin-banner")) {
            req.setAttribute("banners", bannerRepo.getAll());
            req.getRequestDispatcher("/admin-banner.jsp").forward(req, resp);
        } else if (path.equals("/admin-banner-delete")) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                bannerRepo.delete(id);
            } catch (Exception e) {
                System.err.println("❌ Lỗi xóa banner: " + e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/admin-banner");
        } else if (path.equals("/admin-banner-toggle")) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                bannerRepo.toggleVisibility(id);
            } catch (Exception e) {
                System.err.println("❌ Lỗi ẩn/hiện banner: " + e.getMessage());
            }
            resp.sendRedirect(req.getContextPath() + "/admin-banner");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8"); // Đảm bảo tiếng Việt
        if (!checkAdmin(req, resp)) return;

        String path = req.getServletPath();

        if (path.equals("/admin-banner-add")) {
            try {
                System.out.println("🔍 Đang xử lý thêm Banner...");

                String title = req.getParameter("title");
                Part filePart = req.getPart("image");

                if (filePart == null || filePart.getSize() == 0) {
                    System.err.println("❌ Lỗi: Không có file ảnh được chọn!");
                    throw new Exception("Vui lòng chọn ảnh!");
                }

                String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

                // Lấy đường dẫn thực tế trên Server
                String applicationPath = req.getServletContext().getRealPath("");
                String uploadPath = applicationPath + File.separator + UPLOAD_DIRECTORY;

                System.out.println("📂 Đường dẫn lưu ảnh: " + uploadPath);

                // Tạo thư mục nếu chưa có
                File uploadDir = new File(uploadPath);
                if (!uploadDir.exists()) {
                    boolean created = uploadDir.mkdirs();
                    System.out.println("📁 Tạo thư mục mới: " + created);
                }

                // Lưu file
                String filePath = uploadPath + File.separator + fileName;
                filePart.write(filePath);
                System.out.println("✅ Đã lưu file tại: " + filePath);

                // Lưu vào DB
                Banner b = new Banner();
                b.setTitle(title);
                // Lưu đường dẫn tương đối để hiển thị trên web
                b.setImagePath("/" + UPLOAD_DIRECTORY + "/" + fileName);
                b.setVisible(true);
                b.setDisplayOrder(1);

                if (bannerRepo.add(b)) {
                    System.out.println("✅ Đã lưu Banner vào Database thành công!");
                    resp.sendRedirect(req.getContextPath() + "/admin-banner?success=1");
                } else {
                    System.err.println("❌ Lỗi Database: Không thể insert banner.");
                    resp.sendRedirect(req.getContextPath() + "/admin-banner?error=db");
                }

            } catch (Exception e) {
                System.err.println("❌ Lỗi xảy ra (Exception): " + e.getMessage());
                e.printStackTrace(); // In lỗi đầy đủ ra console để debug
                resp.sendRedirect(req.getContextPath() + "/admin-banner?error=exception");
            }
        }
    }

    // Hàm check quyền tách riêng, trả về true/false
    private boolean checkAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getRole() != User.UserRole.ADMIN) {
            System.out.println("⛔ Chặn truy cập Banner: User không phải Admin hoặc chưa login.");
            resp.sendRedirect(req.getContextPath() + "/login"); // Đưa về login thay vì lỗi 403 để dễ test
            return false;
        }
        return true;
    }
}