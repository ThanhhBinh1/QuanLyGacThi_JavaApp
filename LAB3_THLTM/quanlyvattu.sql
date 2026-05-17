-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: May 14, 2026 at 05:04 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `quanlyvattu`
--

-- --------------------------------------------------------

--
-- Table structure for table `ctphieunhap`
--

CREATE TABLE `ctphieunhap` (
  `MaPN` varchar(10) NOT NULL,
  `MaVT` varchar(10) NOT NULL,
  `SoLuong` int(11) DEFAULT NULL,
  `DonGiaNhap` double DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `ctphieunhap`
--

INSERT INTO `ctphieunhap` (`MaPN`, `MaVT`, `SoLuong`, `DonGiaNhap`) VALUES
('PN01', 'VT01', 50, 82000),
('PN01', 'VT02', 20, 145000),
('PN02', 'VT03', 2000, 1000),
('PN03', 'VT06', 500, 17500),
('PN04', 'VT01', 100, 81000),
('PN05', 'VT04', 20, 290000),
('PN05', 'VT05', 15, 240000),
('PN06', 'VT07', 10, 830000),
('PN06', 'VT08', 10, 1150000),
('PN07', 'VT10', 50, 72000);

-- --------------------------------------------------------

--
-- Table structure for table `nhacungcap`
--

CREATE TABLE `nhacungcap` (
  `MaNCC` varchar(10) NOT NULL,
  `TenNCC` varchar(100) NOT NULL,
  `DiaChi` varchar(200) DEFAULT NULL,
  `DienThoai` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `nhacungcap`
--

INSERT INTO `nhacungcap` (`MaNCC`, `TenNCC`, `DiaChi`, `DienThoai`) VALUES
('NCC01', 'Công ty Hòa Phát', 'Đà Nẵng', '0905123456'),
('NCC02', 'VLXD Minh Tâm', 'Huế', '0912345678'),
('NCC03', 'Thép Việt Úc', 'Hà Nội', '0987654321'),
('NCC04', 'Xi măng Xuân Thành', 'Hà Nam', '0909111222'),
('NCC05', 'Cát đá Miền Trung', 'Quảng Nam', '0933444555'),
('NCC06', 'Sơn Jotun VN', 'TP HCM', '0977888999'),
('NCC07', 'Nhựa Bình Minh', 'TP HCM', '0911222333'),
('NCC08', 'Cáp điện CADIVI', 'Đà Nẵng', '0944555666'),
('NCC09', 'VLXD Thành Đạt', 'Quảng Trị', '0966777888'),
('NCC10', 'Gạch men Đồng Tâm', 'Long An', '0922333444');

-- --------------------------------------------------------

--
-- Table structure for table `phieunhap`
--

CREATE TABLE `phieunhap` (
  `MaPN` varchar(10) NOT NULL,
  `NgayNhap` date DEFAULT NULL,
  `MaNCC` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `phieunhap`
--

INSERT INTO `phieunhap` (`MaPN`, `NgayNhap`, `MaNCC`) VALUES
('PN01', '2026-05-12', 'NCC01'),
('PN02', '2026-05-13', 'NCC02'),
('PN03', '2026-05-14', 'NCC03'),
('PN04', '2026-05-15', 'NCC04'),
('PN05', '2026-05-16', 'NCC05'),
('PN06', '2026-05-17', 'NCC06'),
('PN07', '2026-05-18', 'NCC07'),
('PN08', '2026-05-19', 'NCC08'),
('PN09', '2026-05-20', 'NCC09'),
('PN10', '2026-05-21', 'NCC10');

-- --------------------------------------------------------

--
-- Table structure for table `vattu`
--

CREATE TABLE `vattu` (
  `MaVT` varchar(10) NOT NULL,
  `TenVT` varchar(100) NOT NULL,
  `DonViTinh` varchar(50) DEFAULT NULL,
  `DonGia` double DEFAULT NULL,
  `SoLuongTon` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `vattu`
--

INSERT INTO `vattu` (`MaVT`, `TenVT`, `DonViTinh`, `DonGia`, `SoLuongTon`) VALUES
('VT01', 'Xi măng', 'Bao', 85000, 120),
('VT02', 'Sắt phi 10', 'Cây', 150000, 80),
('VT03', 'Gạch xây', 'Viên', 1200, 5000),
('VT04', 'Cát vàng', 'Khối', 300000, 50),
('VT05', 'Đá 1x2', 'Khối', 250000, 40),
('VT06', 'Thép cuộn', 'Kg', 18000, 1000),
('VT07', 'Sơn lót', 'Thùng', 850000, 30),
('VT08', 'Sơn phủ', 'Thùng', 1200000, 25),
('VT09', 'Dây điện', 'Cuộn', 450000, 60),
('VT10', 'Ống nước PVC', 'Ống', 75000, 100);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `ctphieunhap`
--
ALTER TABLE `ctphieunhap`
  ADD PRIMARY KEY (`MaPN`,`MaVT`),
  ADD KEY `MaVT` (`MaVT`);

--
-- Indexes for table `nhacungcap`
--
ALTER TABLE `nhacungcap`
  ADD PRIMARY KEY (`MaNCC`);

--
-- Indexes for table `phieunhap`
--
ALTER TABLE `phieunhap`
  ADD PRIMARY KEY (`MaPN`),
  ADD KEY `MaNCC` (`MaNCC`);

--
-- Indexes for table `vattu`
--
ALTER TABLE `vattu`
  ADD PRIMARY KEY (`MaVT`);

--
-- Constraints for dumped tables
--

--
-- Constraints for table `ctphieunhap`
--
ALTER TABLE `ctphieunhap`
  ADD CONSTRAINT `ctphieunhap_ibfk_1` FOREIGN KEY (`MaPN`) REFERENCES `phieunhap` (`MaPN`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `ctphieunhap_ibfk_2` FOREIGN KEY (`MaVT`) REFERENCES `vattu` (`MaVT`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `phieunhap`
--
ALTER TABLE `phieunhap`
  ADD CONSTRAINT `phieunhap_ibfk_1` FOREIGN KEY (`MaNCC`) REFERENCES `nhacungcap` (`MaNCC`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
