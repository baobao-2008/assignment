package Model;

import java.io.Serializable;

public class WebModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String tenAo;
    private String chatLieu;
    private String mauAo;
    private String sizeAo;
    private int soLuong;
    private double gia;
    private String hinhAnh;
    private boolean isHot;

    public WebModel() {
    }

    public WebModel(int id, String tenAo, String chatLieu, String mauAo, String sizeAo, int soLuong, double gia, String hinhAnh, boolean isHot) {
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

    public String getChatLieu() {
        return chatLieu;
    }

    public void setChatLieu(String chatLieu) {
        this.chatLieu = chatLieu;
    }

    public String getMauAo() {
        return mauAo;
    }

    public void setMauAo(String mauAo) {
        this.mauAo = mauAo;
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