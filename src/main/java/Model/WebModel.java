package Model;

import java.io.Serializable;

public class WebModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;

    // Tiếng Việt
    private String tenAo;
    private String chatLieu;
    private String mauAo;

    // Tiếng Anh
    private String tenAo_EN;
    private String chatLieu_EN;
    private String mauAo_EN;

    // Common fields
    private String sizeAo;
    private int soLuong;
    private double gia;
    private String hinhAnh;
    private boolean isHot;

    public WebModel() {
    }

    public WebModel(int id, String tenAo, String chatLieu, String mauAo, String sizeAo,
                    int soLuong, double gia, String hinhAnh, boolean isHot) {
        this.id = id;
        this.tenAo = tenAo;
        this.chatLieu = chatLieu;
        this.mauAo = mauAo;
        this.sizeAo = sizeAo;
        this.soLuong = soLuong;
        this.gia = gia;
        this.hinhAnh = hinhAnh;
        this.isHot = isHot;
    }

    // ==================== PHƯƠNG THỨC ĐA NGÔN NGỮ ====================

    /**
     * Lấy tên áo theo ngôn ngữ
     * @param lang "vi" hoặc "en"
     * @return Tên áo theo ngôn ngữ
     */
    public String getDisplayTenAo(String lang) {
        if ("en".equals(lang) && tenAo_EN != null && !tenAo_EN.isEmpty()) {
            return tenAo_EN;
        }
        return tenAo;
    }

    /**
     * Lấy chất liệu theo ngôn ngữ
     */
    public String getDisplayChatLieu(String lang) {
        if ("en".equals(lang) && chatLieu_EN != null && !chatLieu_EN.isEmpty()) {
            return chatLieu_EN;
        }
        return chatLieu;
    }

    /**
     * Lấy màu áo theo ngôn ngữ
     */
    public String getDisplayMauAo(String lang) {
        if ("en".equals(lang) && mauAo_EN != null && !mauAo_EN.isEmpty()) {
            return mauAo_EN;
        }
        return mauAo;
    }

    // ==================== GETTERS & SETTERS ====================

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTenAo() {
        return tenAo;
    }

    public void setTenAo(String tenAo) {
        this.tenAo = tenAo;
    }

    public String getTenAo_EN() {
        return tenAo_EN;
    }

    public void setTenAo_EN(String tenAo_EN) {
        this.tenAo_EN = tenAo_EN;
    }

    public String getChatLieu() {
        return chatLieu;
    }

    public void setChatLieu(String chatLieu) {
        this.chatLieu = chatLieu;
    }

    public String getChatLieu_EN() {
        return chatLieu_EN;
    }

    public void setChatLieu_EN(String chatLieu_EN) {
        this.chatLieu_EN = chatLieu_EN;
    }

    public String getMauAo() {
        return mauAo;
    }

    public void setMauAo(String mauAo) {
        this.mauAo = mauAo;
    }

    public String getMauAo_EN() {
        return mauAo_EN;
    }

    public void setMauAo_EN(String mauAo_EN) {
        this.mauAo_EN = mauAo_EN;
    }

    public String getSizeAo() {
        return sizeAo;
    }

    public void setSizeAo(String sizeAo) {
        this.sizeAo = sizeAo;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public double getGia() {
        return gia;
    }

    public void setGia(double gia) {
        this.gia = gia;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public boolean isHot() {
        return isHot;
    }

    public void setHot(boolean hot) {
        isHot = hot;
    }
}