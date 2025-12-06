<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html>
<head>
    <title>${ao != null ? 'Sửa' : 'Thêm'} sản phẩm</title>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <link rel="stylesheet" href="trangchu.css">
    <link rel="stylesheet" href="adminform.css">

    <script>
        function previewImage(input) {
            const preview = document.getElementById('imagePreview');
            const uploadContainer = document.querySelector('.image-upload-container');

            if (input.files && input.files[0]) {
                const reader = new FileReader();

                reader.onload = function(e) {
                    document.getElementById('previewImg').src = e.target.result;
                    preview.style.display = 'block';
                    uploadContainer.style.display = 'none';
                }

                reader.readAsDataURL(input.files[0]);
            }
        }

        function removeImage() {
            document.getElementById('hinhAnh').value = '';
            document.getElementById('imagePreview').style.display = 'none';
            document.querySelector('.image-upload-container').style.display = 'block';
        }

        function handleDragOver(e) {
            e.preventDefault();
            e.currentTarget.classList.add('dragover');
        }

        function handleDragLeave(e) {
            e.preventDefault();
            e.currentTarget.classList.remove('dragover');
        }

        function handleDrop(e) {
            e.preventDefault();
            e.currentTarget.classList.remove('dragover');

            const files = e.dataTransfer.files;
            if (files.length > 0) {
                document.getElementById('hinhAnh').files = files;
                previewImage(document.getElementById('hinhAnh'));
            }
        }
    </script>
</head>
<body>
<div class="container">
    <jsp:include page="view/header.jsp"/>

    <div class="form-container">
        <h2 class="form-title">${ao != null ? 'Cập nhật' : 'Thêm mới'} sản phẩm</h2>

        <!-- Hiển thị lỗi nếu có -->
        <c:if test="${not empty error}">
            <div style="background-color: #fee; border: 1px solid #fcc; color: #c33; padding: 15px; border-radius: 5px; margin-bottom: 20px;">
                ⚠️ ${error}
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/${ao != null ? 'admin-edit' : 'admin-add'}"
              method="post"
              enctype="multipart/form-data">

            <c:if test="${ao != null}">
                <input type="hidden" name="id" value="${ao.id}">
                <input type="hidden" name="oldHinhAnh" value="${ao.hinhAnh}">
            </c:if>

            <div class="form-group">
                <label for="tenAo">Tên áo: <span style="color: red;">*</span></label>
                <input type="text" id="tenAo" name="tenAo" value="${ao.tenAo}" required>
            </div>

            <div class="form-group">
                <label for="chatLieu">Chất liệu: <span style="color: red;">*</span></label>
                <select id="chatLieu" name="chatLieu" required>
                    <option value="">-- Chọn chất liệu --</option>
                    <option value="Cotton" ${ao.chatLieu == 'Cotton' ? 'selected' : ''}>Cotton</option>
                    <option value="Bamboo" ${ao.chatLieu == 'Bamboo' ? 'selected' : ''}>Bamboo</option>
                    <option value="Thun lạnh" ${ao.chatLieu == 'Thun lạnh' ? 'selected' : ''}>Thun lạnh</option>
                </select>
            </div>

            <div class="form-group">
                <label for="mauAo">Màu sắc: <span style="color: red;">*</span></label>
                <input type="text" id="mauAo" name="mauAo" value="${ao.mauAo}" placeholder="VD: Đen, Trắng, Đỏ..." required>
            </div>

            <div class="form-group">
                <label for="sizeAo">Size (cách nhau bằng dấu phẩy): <span style="color: red;">*</span></label>
                <input type="text" id="sizeAo" name="sizeAo" value="${ao.sizeAo}" placeholder="VD: S, M, L, XL" required>
            </div>

            <div class="form-group">
                <label for="soLuong">Số lượng: <span style="color: red;">*</span></label>
                <input type="number"
                       id="soLuong"
                       name="soLuong"
                       value="${ao != null ? ao.soLuong : 0}"
                       min="0"
                       required
                       placeholder="Nhập số lượng">
            </div>

            <div class="form-group">
                <label for="gia">Giá (VNĐ): <span style="color: red;">*</span></label>
                <input type="number"
                       id="gia"
                       name="gia"
                       value="${ao != null ? ao.gia : 0}"
                       min="0"
                       step="1000"
                       required
                       placeholder="Nhập giá">
            </div>

            <div class="form-group">
                <label>Hình ảnh: <span style="color: red;">*</span></label>

                <!-- Upload Container -->
                <div class="image-upload-container"
                     onclick="document.getElementById('hinhAnh').click()"
                     ondragover="handleDragOver(event)"
                     ondragleave="handleDragLeave(event)"
                     ondrop="handleDrop(event)"
                     style="${ao != null && ao.hinhAnh != null ? 'display: none;' : ''}">
                    <div class="upload-icon">📷</div>
                    <div class="upload-text">
                        <strong>Click để chọn ảnh</strong> hoặc kéo thả ảnh vào đây
                    </div>
                    <div style="color: #999; font-size: 12px;">
                        Hỗ trợ: JPG, PNG, WEBP (Tối đa 10MB)
                    </div>
                </div>

                <!-- File Input -->
                <input type="file"
                       id="hinhAnh"
                       name="hinhAnh"
                       class="file-input"
                       accept="image/*"
                       onchange="previewImage(this)"
                ${ao == null ? 'required' : ''}>

                <!-- Image Preview -->
                <div class="image-preview" id="imagePreview" style="${ao != null && ao.hinhAnh != null ? 'display: block;' : ''}">
                    <img id="previewImg" src="${ao != null ? pageContext.request.contextPath += ao.hinhAnh : ''}" alt="Preview">
                    <div>
                        <span class="remove-image" onclick="removeImage()">🗑️ Xóa ảnh</span>
                    </div>
                </div>
            </div>

            <div class="form-group">
                <div class="checkbox-group">
                    <input type="checkbox" id="isHot" name="isHot" ${ao.hot ? 'checked' : ''}>
                    <label for="isHot" style="margin: 0;">🔥 Đánh dấu là sản phẩm HOT</label>
                </div>
            </div>

            <div style="text-align: center; margin-top: 30px;">
                <button type="submit" class="btn-submit">
                    ${ao != null ? '✏️ Cập nhật' : '➕ Thêm mới'}
                </button>
                <a href="${pageContext.request.contextPath}/admin-crud" class="btn-cancel">❌ Hủy</a>
            </div>
        </form>
    </div>

    <jsp:include page="view/footer.jsp"/>
</div>
</body>
</html>