<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="models.VatTu" %>
<%
    VatTu vt = (VatTu) request.getAttribute("vattu");
    boolean isEdit = (vt != null);
%>
<!DOCTYPE html>
<html>
<head>
    <title><%= isEdit ? "Sửa Vật Tư" : "Thêm Vật Tư Mới" %></title>
    <style>
        .container { width: 50%; margin: 20px auto; font-family: Arial, sans-serif;}
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; }
        input[type="text"], input[type="number"] { width: 100%; padding: 8px; box-sizing: border-box;}
        button { padding: 10px 15px; background: #28a745; color: white; border: none; cursor: pointer;}
    </style>
</head>
<body>
    <div class="container">
        <h2><%= isEdit ? "Sửa Vật Tư" : "Thêm Vật Tư Mới" %></h2>
        <form action="<%= isEdit ? "update" : "insert" %>" method="post">
            <div class="form-group">
                <label>Mã Vật Tư:</label>
                <input type="text" name="maVT" value="<%= isEdit ? vt.getMaVT() : "" %>" <%= isEdit ? "readonly" : "required" %>>
            </div>
            <div class="form-group">
                <label>Tên Vật Tư:</label>
                <input type="text" name="tenVT" value="<%= isEdit ? vt.getTenVT() : "" %>" required>
            </div>
            <div class="form-group">
                <label>Đơn Vị Tính:</label>
                <input type="text" name="donViTinh" value="<%= isEdit ? vt.getDonViTinh() : "" %>" required>
            </div>
            <div class="form-group">
                <label>Đơn Giá:</label>
                <input type="number" step="0.01" name="donGia" value="<%= isEdit ? vt.getDonGia() : "" %>" required>
            </div>
            <div class="form-group">
                <label>Số Lượng Tồn:</label>
                <input type="number" name="soLuongTon" value="<%= isEdit ? vt.getSoLuongTon() : "" %>" required>
            </div>
            <button type="submit"><%= isEdit ? "Cập Nhật" : "Lưu" %></button>
            <a href="${pageContext.request.contextPath}/" style="margin-left: 10px;">Quay lại</a>
        </form>
    </div>
</body>
</html>