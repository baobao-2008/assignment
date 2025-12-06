package until;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Date;
import java.util.Properties;

public class email {
    // Thông tin email gửi
    private static final String FROM_EMAIL = "vbao1923@gmail.com";
    private static final String PASSWORD = "bdjryluirlkafxjl";

    /**
     * Gửi email đơn giản (text thuần)
     */
    public static boolean sendSimpleEmail(String toEmail, String subject, String content) {
        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        // Tạo Authenticator
        Authenticator auth = new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, PASSWORD);
            }
        };

        // Tạo phiên làm việc
        Session session = Session.getInstance(props, auth);

        try {
            // Tạo message
            MimeMessage msg = new MimeMessage(session);

            // Thiết lập header
            msg.addHeader("Content-type", "text/HTML; charset=UTF-8");

            // Người gửi
            msg.setFrom(new InternetAddress(FROM_EMAIL));

            // Người nhận
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail, false));

            // Tiêu đề
            msg.setSubject(subject, "UTF-8");

            // Ngày gửi
            msg.setSentDate(new Date());

            // Nội dung (HTML)
            msg.setContent(content, "text/html; charset=UTF-8");

            // Gửi email
            Transport.send(msg);

            System.out.println("✅ Đã gửi email thành công đến: " + toEmail);
            return true;

        } catch (Exception ex) {
            System.err.println("❌ Lỗi gửi email: " + ex.getMessage());
            ex.printStackTrace();
            return false;
        }
    }

    /**
     * Gửi email bất đồng bộ (không chờ)
     */
    public static void sendEmailAsync(String toEmail, String subject, String content) {
        new Thread(() -> {
            sendSimpleEmail(toEmail, subject, content);
        }).start();
    }
}