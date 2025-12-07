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

    // ✅ SỬA ĐỔI: Lưu vào thư mục Uploaded_Images như bạn yêu cầu
    private static final String UPLOAD_DIRECTORY = "Assignment/Uploaded_Images";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!checkAdmin(req, resp)) return;

        String path = req.getServletPath();

        if (path.equals("/admin-banner")) {
            req.setAttribute("banners", bannerRepo.getAll());
            req.getRequestDispatcher("/admin-banner.jsp").forward(req, resp);
        } else if (path.equals("/admin-banner-delete")) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                bannerRepo.delete(id);
            } catch (Exception e) { e.printStackTrace(); }
            resp.sendRedirect(req.getContextPath() + "/admin-banner");
        } else if (path.equals("/admin-banner-toggle")) {
            try {
                int id = Integer.parseInt(req.getParameter("id"));
                bannerRepo.toggleVisibility(id);
            } catch (Exception e) { e.printStackTrace(); }
            resp.sendRedirect(req.getContextPath() + "/admin-banner");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!checkAdmin(req, resp)) return;

        String path = req.getServletPath();

        if (path.equals("/admin-banner-add")) {
            try {
                String title = req.getParameter("title");
                Part filePart = req.getPart("image");

                if (filePart == null || filePart.getSize() == 0) {
                    throw new Exception("Chưa chọn file ảnh!");
                }

                // Xử lý tên file (thêm thời gian để không trùng)
                String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
                String uniqueName = System.currentTimeMillis() + "_" + originalName;

                // 1. Đường dẫn thực trên ổ cứng
                String appPath = req.getServletContext().getRealPath("");
                String savePath = appPath + File.separator + UPLOAD_DIRECTORY;

                // 2. Tạo thư mục nếu chưa có
                File uploadDir = new File(savePath);
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }

                // 3. Ghi file ảnh vào thư mục Uploaded_Images
                filePart.write(savePath + File.separator + uniqueName);
                System.out.println("✅ Đã lưu Banner tại: " + savePath + File.separator + uniqueName);

                // 4. Lưu vào Database
                Banner b = new Banner();
                b.setTitle(title); // Hết lỗi đỏ nhờ Bước 1
                b.setImagePath("/" + UPLOAD_DIRECTORY + "/" + uniqueName);
                b.setVisible(true);
                b.setDisplayOrder(1);

                bannerRepo.add(b);
                resp.sendRedirect(req.getContextPath() + "/admin-banner?success=1");

            } catch (Exception e) {
                e.printStackTrace();
                resp.sendRedirect(req.getContextPath() + "/admin-banner?error=1");
            }
        }
    }

    private boolean checkAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession();
        User user = (User) session.getAttribute("currentUser");
        if (user == null || user.getRole() != User.UserRole.ADMIN) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}