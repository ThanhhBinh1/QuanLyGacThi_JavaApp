<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.util.List" %>
<%@ page import="models.VatTu" %>
<!DOCTYPE html>
<html>
<head>
    <title>Quản lý vật tư</title>
    <style>
        table { width: 80%; border-collapse: collapse; margin: 20px auto; }
        th, td { border: 1px solid #ddd; padding: 8px; text-align: center; }
        th { background-color: #f2f2f2; }
        .container { width: 80%; margin: auto; }
        .btn { text-decoration: none; padding: 5px 10px; background: #007bff; color: white; border-radius: 3px; }
        .btn-danger { background: #dc3545; }
    </style>
</head>
<body>
    <div class="container">
        <h2 style="text-align:center;">Danh sách Vật Tư</h2>
        <div style="text-align:center; margin-bottom: 10px;">
            <a href="new" class="btn">Thêm Vật Tư Mới</a>
        </div>
        <table>
            <tr>
                <th>Mã VT</th>
                <th>Tên Vật Tư</th>
                <th>Đơn Vị Tính</th>
                <th>Đơn Giá</th>
                <th>Số Lượng Tồn</th>
                <th>Hành động</th>
            </tr>
            <%
                List<VatTu> list = (List<VatTu>) request.getAttribute("listVatTu");
                if(list != null) {
                    for(VatTu vt : list) {
            %>
            <tr>
                <td><%= vt.getMaVT() %></td>
                <td><%= vt.getTenVT() %></td>
                <td><%= vt.getDonViTinh() %></td>
                <td><%= String.format("%,.0f", vt.getDonGia()) %> đ</td>
                <td><%= vt.getSoLuongTon() %></td>
                <td>
                    <a href="edit?maVT=<%= vt.getMaVT() %>" class="btn">Sửa</a>
                    <a href="delete?maVT=<%= vt.getMaVT() %>" class="btn btn-danger" onclick="return confirm('Bạn có chắc muốn xóa?');">Xóa</a>
                </td>
            </tr>
            <%      } 
                } %>
        </table>
    </div>
</body>
</html>