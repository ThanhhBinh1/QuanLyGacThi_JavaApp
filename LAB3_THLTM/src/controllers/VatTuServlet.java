package controllers;

import dao.VatTuDAO;
import models.VatTu;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet(urlPatterns = {"/list", "/new", "/insert", "/delete", "/edit", "/update"})
public class VatTuServlet extends HttpServlet {
    private VatTuDAO vatTuDAO;

    public void init() {
        vatTuDAO = new VatTuDAO();
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        doGet(request, response);
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html; charset=UTF-8");
        
        String action = request.getServletPath();

        try {
            switch (action) {
                case "/new":
                    showNewForm(request, response);
                    break;
                case "/insert":
                    insertVatTu(request, response);
                    break;
                case "/delete":
                    deleteVatTu(request, response);
                    break;
                case "/edit":
                    showEditForm(request, response);
                    break;
                case "/update":
                    updateVatTu(request, response);
                    break;
                default:
                    listVatTu(request, response);
                    break;
            }
        } catch (SQLException ex) {
            throw new ServletException(ex);
        }
    }

    private void listVatTu(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException, ServletException {
        List<VatTu> listVatTu = vatTuDAO.selectAllVatTu();
        request.setAttribute("listVatTu", listVatTu);
        RequestDispatcher dispatcher = request.getRequestDispatcher("listVatTu.jsp");
        dispatcher.forward(request, response);
    }

    private void showNewForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher("formVatTu.jsp");
        dispatcher.forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String maVT = request.getParameter("maVT");
        VatTu existingVatTu = vatTuDAO.selectVatTu(maVT);
        RequestDispatcher dispatcher = request.getRequestDispatcher("formVatTu.jsp");
        request.setAttribute("vattu", existingVatTu);
        dispatcher.forward(request, response);
    }

    private void insertVatTu(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String maVT = request.getParameter("maVT");
        String tenVT = request.getParameter("tenVT");
        String donViTinh = request.getParameter("donViTinh");
        double donGia = Double.parseDouble(request.getParameter("donGia"));
        int soLuongTon = Integer.parseInt(request.getParameter("soLuongTon"));

        VatTu newVatTu = new VatTu(maVT, tenVT, donViTinh, donGia, soLuongTon);
        vatTuDAO.insertVatTu(newVatTu);
        response.sendRedirect("list");
    }

    private void updateVatTu(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String maVT = request.getParameter("maVT");
        String tenVT = request.getParameter("tenVT");
        String donViTinh = request.getParameter("donViTinh");
        double donGia = Double.parseDouble(request.getParameter("donGia"));
        int soLuongTon = Integer.parseInt(request.getParameter("soLuongTon"));

        VatTu vt = new VatTu(maVT, tenVT, donViTinh, donGia, soLuongTon);
        vatTuDAO.updateVatTu(vt);
        response.sendRedirect("list");
    }

    private void deleteVatTu(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, IOException {
        String maVT = request.getParameter("maVT");
        vatTuDAO.deleteVatTu(maVT);
        response.sendRedirect("list");
    }
}