package Service;

import Model.Cart;
import Model.CartItem;
import until.email;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class OrderEmailService {

    /**
     * Gửi email cảm ơn khách hàng sau khi đặt hàng
     */
    public static void sendOrderThankYouEmail(
            String customerEmail,
            String customerName,
            String orderCode,
            String phone,
            String address,
            Cart cart,
            double totalAmount
    ) {
        // Tạo tiêu đề email
        String subject = "🎉 Cảm ơn bạn đã mua hàng - Đơn hàng #" + orderCode;

        // Tạo nội dung email HTML
        String content = createThankYouEmailHTML(
                customerName,
                orderCode,
                phone,
                address,
                cart,
                totalAmount
        );

        // Gửi email bất đồng bộ (không chờ)
        email.sendEmailAsync(customerEmail, subject, content);

        System.out.println("📧 Đã gửi email cảm ơn đến: " + customerEmail);
    }

    /**
     * Tạo nội dung HTML cho email cảm ơn
     */
    private static String createThankYouEmailHTML(
            String customerName,
            String orderCode,
            String phone,
            String address,
            Cart cart,
            double totalAmount
    ) {
        NumberFormat currencyFormat = NumberFormat.getInstance(new Locale("vi", "VN"));
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        String orderDate = LocalDateTime.now().format(dateFormatter);

        StringBuilder html = new StringBuilder();

        html.append("<!DOCTYPE html>");
        html.append("<html lang='vi'>");
        html.append("<head>");
        html.append("<meta charset='UTF-8'>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; background-color: #f4f4f4; margin: 0; padding: 20px; }");
        html.append(".container { max-width: 600px; margin: 0 auto; background: white; border-radius: 10px; overflow: hidden; box-shadow: 0 0 20px rgba(0,0,0,0.1); }");
        html.append(".header { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 40px 20px; text-align: center; }");
        html.append(".header h1 { margin: 0 0 10px 0; font-size: 28px; }");
        html.append(".header p { margin: 0; font-size: 16px; opacity: 0.9; }");
        html.append(".content { padding: 30px; }");
        html.append(".greeting { font-size: 18px; margin-bottom: 20px; }");
        html.append(".order-box { background: #f8f9fa; border-left: 4px solid #667eea; padding: 20px; margin: 20px 0; border-radius: 5px; }");
        html.append(".order-box h2 { color: #667eea; margin-top: 0; font-size: 20px; }");
        html.append(".info-row { margin: 10px 0; font-size: 15px; }");
        html.append(".info-label { font-weight: bold; color: #555; min-width: 150px; display: inline-block; }");
        html.append(".product-table { width: 100%; border-collapse: collapse; margin: 20px 0; }");
        html.append(".product-table th { background: #667eea; color: white; padding: 12px; text-align: left; font-size: 14px; }");
        html.append(".product-table td { padding: 12px; border-bottom: 1px solid #ddd; font-size: 14px; }");
        html.append(".total-row { background: #f8f9fa; font-weight: bold; font-size: 18px; }");
        html.append(".footer { background: #2c3e50; color: white; padding: 20px; text-align: center; font-size: 14px; }");
        html.append(".footer p { margin: 5px 0; }");
        html.append(".highlight { color: #667eea; font-weight: bold; }");
        html.append(".thank-you-box { background: #e8f5e9; border: 2px solid #4caf50; padding: 20px; border-radius: 10px; margin: 20px 0; text-align: center; }");
        html.append(".thank-you-box h3 { color: #2e7d32; margin: 0 0 10px 0; font-size: 22px; }");
        html.append(".thank-you-box p { color: #1b5e20; margin: 0; font-size: 16px; }");
        html.append("</style>");
        html.append("</head>");
        html.append("<body>");

        html.append("<div class='container'>");

        // Header
        html.append("<div class='header'>");
        html.append("<h1>🎉 Đặt Hàng Thành Công!</h1>");
        html.append("<p>Cảm ơn bạn đã tin tưởng và mua sắm tại cửa hàng chúng tôi</p>");
        html.append("</div>");

        // Content
        html.append("<div class='content'>");

        // Thank you message
        html.append("<div class='thank-you-box'>");
        html.append("<h3>💝 Cảm ơn bạn rất nhiều!</h3>");
        html.append("<p>Chúng tôi rất vui khi được phục vụ bạn.<br>");
        html.append("Đơn hàng của bạn đang được xử lý và sẽ sớm được giao đến tay bạn!</p>");
        html.append("</div>");

        // Greeting
        html.append("<p class='greeting'>Xin chào <strong>").append(customerName).append("</strong>,</p>");
        html.append("<p>Đơn hàng của bạn đã được đặt thành công! Dưới đây là thông tin chi tiết:</p>");

        // Order Information
        html.append("<div class='order-box'>");
        html.append("<h2>📦 Thông Tin Đơn Hàng</h2>");
        html.append("<div class='info-row'><span class='info-label'>Mã đơn hàng:</span> <span class='highlight'>").append(orderCode).append("</span></div>");
        html.append("<div class='info-row'><span class='info-label'>Ngày đặt:</span> ").append(orderDate).append("</div>");
        html.append("<div class='info-row'><span class='info-label'>Họ tên:</span> ").append(customerName).append("</div>");
        html.append("<div class='info-row'><span class='info-label'>Số điện thoại:</span> ").append(phone).append("</div>");
        html.append("<div class='info-row'><span class='info-label'>Địa chỉ giao hàng:</span> ").append(address).append("</div>");
        html.append("</div>");

        // Product Table
        html.append("<h2 style='color: #2c3e50; margin-top: 30px;'>🛍️ Sản Phẩm Đã Đặt</h2>");
        html.append("<table class='product-table'>");
        html.append("<thead>");
        html.append("<tr>");
        html.append("<th>Sản phẩm</th>");
        html.append("<th style='text-align: center;'>SL</th>");
        html.append("<th style='text-align: right;'>Đơn giá</th>");
        html.append("<th style='text-align: right;'>Thành tiền</th>");
        html.append("</tr>");
        html.append("</thead>");
        html.append("<tbody>");

        for (CartItem item : cart.getItems()) {
            html.append("<tr>");
            html.append("<td>");
            html.append("<strong>").append(item.getProduct().getTenAo()).append("</strong><br>");
            html.append("<small style='color: #777;'>Màu: ").append(item.getProduct().getMauAo());
            html.append(" | Size: ").append(item.getProduct().getSizeAo()).append("</small>");
            html.append("</td>");
            html.append("<td style='text-align: center;'>").append(item.getQuantity()).append("</td>");
            html.append("<td style='text-align: right;'>").append(currencyFormat.format(item.getProduct().getGia())).append("đ</td>");
            html.append("<td style='text-align: right; font-weight: bold;'>").append(currencyFormat.format(item.getTotalPrice())).append("đ</td>");
            html.append("</tr>");
        }

        html.append("<tr class='total-row'>");
        html.append("<td colspan='3' style='text-align: right; padding-right: 20px;'>TỔNG CỘNG:</td>");
        html.append("<td style='text-align: right; color: #e74c3c; font-size: 20px;'>").append(currencyFormat.format(totalAmount)).append("đ</td>");
        html.append("</tr>");
        html.append("</tbody>");
        html.append("</table>");

        // Next Steps
        html.append("<div class='order-box' style='margin-top: 30px;'>");
        html.append("<h2>📋 Các Bước Tiếp Theo</h2>");
        html.append("<ol style='margin: 0; padding-left: 20px;'>");
        html.append("<li style='margin: 10px 0;'><strong>Xác nhận:</strong> Chúng tôi sẽ gọi điện xác nhận đơn hàng trong 30 phút</li>");
        html.append("<li style='margin: 10px 0;'><strong>Đóng gói:</strong> Sản phẩm sẽ được đóng gói cẩn thận</li>");
        html.append("<li style='margin: 10px 0;'><strong>Giao hàng:</strong> Dự kiến giao hàng trong 2-3 ngày làm việc</li>");
        html.append("</ol>");
        html.append("</div>");

        // Contact Info
        html.append("<p style='margin-top: 30px; text-align: center; font-size: 15px;'>");
        html.append("Nếu có bất kỳ thắc mắc nào, vui lòng liên hệ:<br>");
        html.append("📞 <strong>0964250706</strong> | 📧 <strong>vbao1923@example.com</strong>");
        html.append("</p>");

        html.append("</div>");

        // Footer
        html.append("<div class='footer'>");
        html.append("<p><strong>🏬 Cửa Hàng Áo Thời Trang</strong></p>");
        html.append("<p>Đường Tân Xuân, Phường Đông Ngạc, Bắc Từ Liêm, Hà Nội</p>");
        html.append("<p>Email: vbao1923@gmail.com | Hotline: 0964250706</p>");
        html.append("<p style='font-size: 12px; margin-top: 15px; opacity: 0.8;'>© 2025 Cửa Hàng Áo Thời Trang. All rights reserved.</p>");
        html.append("</div>");

        html.append("</div>");
        html.append("</body>");
        html.append("</html>");

        return html.toString();
    }

    /**
     * Test gửi email (cho developer test)
     */
    public static void main(String[] args) {
        // Test gửi email
        email.sendSimpleEmail(
                "baovnqth06015@gmail.com",
                "Test Email - Cảm ơn đã mua hàng",
                "<h1>Cảm ơn bạn!</h1><p>Đây là email test.</p>"
        );

        System.out.println("✅ Test email hoàn tất!");
    }
}