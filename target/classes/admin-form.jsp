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

                <!-- THÊM CÁC TRƯỜNG TIẾNG ANH VÀO FORM -->
                <!-- Chèn sau các trường tiếng Việt trong admin-form.jsp -->

                <!-- TÊN ÁO -->
                <div class="form-group">
                    <label for="tenAo">
                        <fmt:message key="admin.label_name"/> (Tiếng Việt):
                        <span style="color: red;">*</span>
                    </label>
                    <input type="text" id="tenAo" name="tenAo" value="${ao.tenAo}" required>
                </div>

                <!-- ✅ THÊM: TÊN TIẾNG ANH -->
                <div class="form-group">
                    <label for="tenAo_EN">
                        <fmt:message key="admin.label_name"/> (English):
                    </label>
                    <input type="text" id="tenAo_EN" name="tenAo_EN" value="${ao.tenAo_EN}"
                           placeholder="e.g., Black Cotton T-Shirt">
                </div>

                <!-- CHẤT LIỆU -->
                <div class="form-group">
                    <label for="chatLieu">
                        <fmt:message key="admin.label_material"/> (Tiếng Việt):
                        <span style="color: red;">*</span>
                    </label>
                    <select id="chatLieu" name="chatLieu" required>
                        <option value="">-- Chọn chất liệu --</option>
                        <option value="Cotton" ${ao.chatLieu == 'Cotton' ? 'selected' : ''}>Cotton</option>
                        <option value="Bamboo" ${ao.chatLieu == 'Bamboo' ? 'selected' : ''}>Bamboo</option>
                        <option value="Thun lạnh" ${ao.chatLieu == 'Thun lạnh' ? 'selected' : ''}>Thun lạnh</option>
                    </select>
                </div>

                <!-- ✅ THÊM: CHẤT LIỆU TIẾNG ANH -->
                <div class="form-group">
                    <label for="chatLieu_EN">
                        <fmt:message key="admin.label_material"/> (English):
                    </label>
                    <select id="chatLieu_EN" name="chatLieu_EN">
                        <option value="">-- Select Material --</option>
                        <option value="Cotton" ${ao.chatLieu_EN == 'Cotton' ? 'selected' : ''}>Cotton</option>
                        <option value="Bamboo" ${ao.chatLieu_EN == 'Bamboo' ? 'selected' : ''}>Bamboo</option>
                        <option value="Cold Spandex" ${ao.chatLieu_EN == 'Cold Spandex' ? 'selected' : ''}>Cold Spandex</option>
                    </select>
                </div>

                <!-- MÀU SẮC -->
                <div class="form-group">
                    <label for="mauAo">
                        <fmt:message key="admin.label_color"/> (Tiếng Việt):
                        <span style="color: red;">*</span>
                    </label>
                    <input type="text" id="mauAo" name="mauAo" value="${ao.mauAo}"
                           placeholder="VD: Đen, Trắng, Đỏ..." required>
                </div>

                <!-- ✅ THÊM: MÀU SẮC TIẾNG ANH -->
                <div class="form-group">
                    <label for="mauAo_EN">
                        <fmt:message key="admin.label_color"/> (English):
                    </label>
                    <input type="text" id="mauAo_EN" name="mauAo_EN" value="${ao.mauAo_EN}"
                           placeholder="e.g., Black, White, Red...">
                </div>

                <style>
                    /* Style cho các label phân biệt ngôn ngữ */
                    .form-group label {
                        font-weight: 600;
                    }
                    .form-group:has(input[name$="_EN"]) {
                        background: #f0f8ff;
                        padding: 15px;
                        border-radius: 8px;
                        border-left: 4px solid #4a90e2;
                    }
                </style>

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