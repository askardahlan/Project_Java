-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 17, 2026 at 05:31 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";
SET FOREIGN_KEY_CHECKS = 0;


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `inventory_db`
--
CREATE DATABASE IF NOT EXISTS `inventory_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER DATABASE `inventory_db` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `inventory_db`;

-- --------------------------------------------------------

--
-- Table structure for table `alert_notifications`
--

DROP TABLE IF EXISTS `alert_notifications`;
CREATE TABLE `alert_notifications` (
  `id` bigint(20) NOT NULL,
  `alert_key` varchar(180) NOT NULL,
  `kind` varchar(20) NOT NULL,
  `item_sku` varchar(40) DEFAULT NULL,
  `batch_id` bigint(20) DEFAULT NULL,
  `message` varchar(300) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6),
  `resolved_at` timestamp(6) NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `alert_notifications`
--

INSERT INTO `alert_notifications` (`id`, `alert_key`, `kind`, `item_sku`, `batch_id`, `message`, `active`, `created_at`, `resolved_at`) VALUES
(12, 'LOW_STOCK:1', 'LOW_STOCK', 'AGB-1', NULL, 'Stok Ati Ampela mencapai batas minimum (0.000 Liter).', 0, '2026-12-11 09:28:14.679968', '2026-12-13 02:19:52.358314'),
(13, 'LOW_STOCK:2', 'LOW_STOCK', 'AGB-2', NULL, 'Stok Ayam Goreng Basah 1 Ekor mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.702424', '2026-12-13 02:19:52.358314'),
(14, 'LOW_STOCK:3', 'LOW_STOCK', 'AGB-3', NULL, 'Stok Ayam Goreng Basah 1 Potong mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.704440', '2026-12-13 02:19:52.358314'),
(15, 'LOW_STOCK:4', 'LOW_STOCK', 'AGB-4', NULL, 'Stok Ayam Goreng Basah 1/2 Ekor mencapai batas minimum (0.000 Porsi).', 0, '2026-12-11 09:28:14.708027', '2026-12-13 02:19:52.358314'),
(16, 'LOW_STOCK:5', 'LOW_STOCK', 'AGB-5', NULL, 'Stok Extra Sambal mencapai batas minimum (0.000 Porsi).', 0, '2026-12-11 09:28:14.709552', '2026-12-13 02:19:52.358314'),
(17, 'LOW_STOCK:6', 'LOW_STOCK', 'AGB-6', NULL, 'Stok Jukut Goreng mencapai batas minimum (0.000 Porsi).', 0, '2026-12-11 09:28:14.710834', '2026-12-13 02:19:52.358314'),
(18, 'LOW_STOCK:7', 'LOW_STOCK', 'AGB-7', NULL, 'Stok Kerupuk Coklat mencapai batas minimum (0.000 KG).', 0, '2026-12-11 09:28:14.712836', '2026-12-13 02:19:52.358314'),
(19, 'LOW_STOCK:8', 'LOW_STOCK', 'AGB-8', NULL, 'Stok Kerupuk Putih mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.712836', '2026-12-13 02:19:52.358314'),
(20, 'LOW_STOCK:11', 'LOW_STOCK', 'AGB-9', NULL, 'Stok Nasi Ayam Tumbuk Basah mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.713840', '2026-12-13 02:19:52.358314'),
(21, 'LOW_STOCK:12', 'LOW_STOCK', 'AGB-10', NULL, 'Stok Nasi Jeruk mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.714924', '2026-12-13 02:19:52.358314'),
(22, 'LOW_STOCK:13', 'LOW_STOCK', 'AGB-11', NULL, 'Stok Nasi Putih mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.719607', '2026-12-13 02:19:52.358314'),
(23, 'LOW_STOCK:14', 'LOW_STOCK', 'AGB-12', NULL, 'Stok Nasi Uduk mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.721126', '2026-12-13 02:19:52.358314'),
(24, 'LOW_STOCK:15', 'LOW_STOCK', 'AGB-13', NULL, 'Stok Paket Lengkap mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.722140', '2026-12-13 02:19:52.358314'),
(25, 'LOW_STOCK:16', 'LOW_STOCK', 'AGB-14', NULL, 'Stok Sambal Hijau mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.723306', '2026-12-13 02:19:52.358314'),
(26, 'LOW_STOCK:17', 'LOW_STOCK', 'AGB-15', NULL, 'Stok Sambal Merah mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.724307', '2026-12-13 02:19:52.358314'),
(27, 'LOW_STOCK:18', 'LOW_STOCK', 'AGB-16', NULL, 'Stok Tahu Goreng mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.724307', '2026-12-13 02:19:52.358314'),
(28, 'LOW_STOCK:20', 'LOW_STOCK', 'AGB-18', NULL, 'Stok Coffee Beer mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.725816', '2026-12-13 02:19:52.358314'),
(29, 'LOW_STOCK:21', 'LOW_STOCK', 'AGB-19', NULL, 'Stok Es batu mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.726716', '2026-12-13 02:19:52.358314'),
(30, 'LOW_STOCK:22', 'LOW_STOCK', 'AGB-20', NULL, 'Stok Es Jeruk mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.726716', '2026-12-13 02:19:52.358314'),
(31, 'LOW_STOCK:23', 'LOW_STOCK', 'AGB-21', NULL, 'Stok Fanta Susu mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.728722', '2026-12-13 02:19:52.358314'),
(32, 'LOW_STOCK:24', 'LOW_STOCK', 'AGB-22', NULL, 'Stok Sarsaparilla mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.729723', '2026-12-13 02:19:52.358314'),
(33, 'LOW_STOCK:25', 'LOW_STOCK', 'AGB-23', NULL, 'Stok Teh Manis mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.730228', '2026-12-13 02:19:52.358314'),
(34, 'LOW_STOCK:26', 'LOW_STOCK', 'AGB-24', NULL, 'Stok Teh Tawar mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.730996', '2026-12-13 02:19:52.358314'),
(35, 'LOW_STOCK:27', 'LOW_STOCK', 'AGB-25', NULL, 'Stok Packaging Take Away mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.732004', '2026-12-13 02:19:52.358314'),
(36, 'LOW_STOCK:28', 'LOW_STOCK', 'AGB-26', NULL, 'Stok TEST FOOD SM mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.734005', '2026-12-13 02:19:52.358314'),
(37, 'LOW_STOCK:29', 'LOW_STOCK', 'AGB-27', NULL, 'Stok Kulit balacan kecil mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.735535', '2026-12-13 02:19:52.358314'),
(38, 'LOW_STOCK:30', 'LOW_STOCK', 'AGB-28', NULL, 'Stok kulit balacan basar mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.736579', '2026-12-13 02:19:52.358314'),
(39, 'LOW_STOCK:31', 'LOW_STOCK', 'AGB-29', NULL, 'Stok kulit krispy kecil mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.737644', '2026-12-13 02:19:52.358314'),
(40, 'LOW_STOCK:32', 'LOW_STOCK', 'AGB-30', NULL, 'Stok kulit krispy besar mencapai batas minimum (0.000 Pcs).', 0, '2026-12-11 09:28:14.738617', '2026-12-13 02:19:52.358314'),
(41, 'LOW_STOCK:33', 'LOW_STOCK', 'AGB-40', NULL, 'Stok Es Kelapa mencapai batas minimum (0.000 Liter).', 0, '2026-12-11 09:28:14.740128', '2026-12-13 02:19:52.358314'),
(43, 'LOW_STOCK:AGB-10', 'LOW_STOCK', 'AGB-10', NULL, 'Stok Nasi Jeruk mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.257638', NULL),
(44, 'LOW_STOCK:AGB-101', 'LOW_STOCK', 'AGB-101', NULL, 'Stok Air Lemon mencapai batas minimum (0.000 ML).', 0, '2026-12-13 02:19:52.291971', '2026-12-16 01:45:28.896743'),
(45, 'LOW_STOCK:AGB-11', 'LOW_STOCK', 'AGB-11', NULL, 'Stok Nasi Putih mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.294958', NULL),
(46, 'LOW_STOCK:AGB-12', 'LOW_STOCK', 'AGB-12', NULL, 'Stok Nasi Uduk mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.296955', NULL),
(47, 'LOW_STOCK:AGB-13', 'LOW_STOCK', 'AGB-13', NULL, 'Stok Paket Lengkap mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.297999', NULL),
(48, 'LOW_STOCK:AGB-14', 'LOW_STOCK', 'AGB-14', NULL, 'Stok Sambal Hijau mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.299955', NULL),
(49, 'LOW_STOCK:AGB-15', 'LOW_STOCK', 'AGB-15', NULL, 'Stok Sambal Merah mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.308649', NULL),
(50, 'LOW_STOCK:AGB-16', 'LOW_STOCK', 'AGB-16', NULL, 'Stok Tahu Goreng mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.310652', NULL),
(51, 'LOW_STOCK:AGB-19', 'LOW_STOCK', 'AGB-19', NULL, 'Stok Es batu mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.312687', NULL),
(52, 'LOW_STOCK:AGB-2', 'LOW_STOCK', 'AGB-2', NULL, 'Stok Ayam Goreng Basah 1 Ekor mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.313647', NULL),
(53, 'LOW_STOCK:AGB-21', 'LOW_STOCK', 'AGB-21', NULL, 'Stok Fanta Susu mencapai batas minimum (0.000 ML).', 1, '2026-12-13 02:19:52.314651', NULL),
(54, 'LOW_STOCK:AGB-22', 'LOW_STOCK', 'AGB-22', NULL, 'Stok Sarsaparilla mencapai batas minimum (0.000 ML).', 1, '2026-12-13 02:19:52.315651', NULL),
(55, 'LOW_STOCK:AGB-23', 'LOW_STOCK', 'AGB-23', NULL, 'Stok Teh Manis mencapai batas minimum (0.000 ML).', 1, '2026-12-13 02:19:52.316655', NULL),
(56, 'LOW_STOCK:AGB-24', 'LOW_STOCK', 'AGB-24', NULL, 'Stok Teh Tawar mencapai batas minimum (0.000 ML).', 1, '2026-12-13 02:19:52.319677', NULL),
(57, 'LOW_STOCK:AGB-25', 'LOW_STOCK', 'AGB-25', NULL, 'Stok Packaging Take Away mencapai batas minimum (0.000 Pcs).', 1, '2026-12-13 02:19:52.321748', NULL),
(58, 'LOW_STOCK:AGB-26', 'LOW_STOCK', 'AGB-26', NULL, 'Stok TEST FOOD SM mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.324848', NULL),
(59, 'LOW_STOCK:AGB-27', 'LOW_STOCK', 'AGB-27', NULL, 'Stok Kulit balacan kecil mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.326822', NULL),
(60, 'LOW_STOCK:AGB-28', 'LOW_STOCK', 'AGB-28', NULL, 'Stok kulit balacan basar mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.328253', NULL),
(61, 'LOW_STOCK:AGB-3', 'LOW_STOCK', 'AGB-3', NULL, 'Stok Ayam Goreng Basah 1 Potong mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.329275', NULL),
(62, 'LOW_STOCK:AGB-30', 'LOW_STOCK', 'AGB-30', NULL, 'Stok kulit krispy besar mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.331280', NULL),
(63, 'LOW_STOCK:AGB-4', 'LOW_STOCK', 'AGB-4', NULL, 'Stok Ayam Goreng Basah 1/2 Ekor mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.332262', NULL),
(64, 'LOW_STOCK:AGB-40', 'LOW_STOCK', 'AGB-40', NULL, 'Stok Es Kelapa mencapai batas minimum (0.000 ML).', 1, '2026-12-13 02:19:52.334266', NULL),
(65, 'LOW_STOCK:AGB-5', 'LOW_STOCK', 'AGB-5', NULL, 'Stok Extra Sambal mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.336260', NULL),
(66, 'LOW_STOCK:AGB-6', 'LOW_STOCK', 'AGB-6', NULL, 'Stok Jukut Goreng mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.338523', NULL),
(67, 'LOW_STOCK:AGB-7', 'LOW_STOCK', 'AGB-7', NULL, 'Stok Kerupuk Coklat mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.339532', NULL),
(68, 'LOW_STOCK:AGB-8', 'LOW_STOCK', 'AGB-8', NULL, 'Stok Kerupuk Putih mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.340526', NULL),
(69, 'LOW_STOCK:AGB-9', 'LOW_STOCK', 'AGB-9', NULL, 'Stok Nasi Ayam Tumbuk Basah mencapai batas minimum (0.000 G).', 1, '2026-12-13 02:19:52.341532', NULL),
(70, 'BATCH_EXPIRY:14', 'EXPIRING', 'AGB-20', 14, 'Batch 22-01-19 untuk Es Jeruk kedaluwarsa dalam 5 hari.', 1, '2026-12-13 02:19:52.356314', NULL),
(71, 'BATCH_EXPIRY:16', 'EXPIRING', 'AGB-29', 16, 'Batch 12-12-2026 untuk kulit krispy kecil kedaluwarsa dalam 7 hari.', 1, '2026-12-16 01:45:28.890837', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `alert_notification_reads`
--

DROP TABLE IF EXISTS `alert_notification_reads`;
CREATE TABLE `alert_notification_reads` (
  `id` bigint(20) NOT NULL,
  `alert_id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `read_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `cashier_transactions`
--

DROP TABLE IF EXISTS `cashier_transactions`;
CREATE TABLE `cashier_transactions` (
  `id` bigint(20) NOT NULL,
  `created_at` timestamp(6) NOT NULL,
  `menu_name` varchar(100) NOT NULL,
  `no_meja` varchar(40) NOT NULL,
  `nomor_struk` varchar(80) NOT NULL,
  `portions` decimal(14,3) NOT NULL,
  `menu_paket_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories` (
  `code` varchar(30) NOT NULL,
  `name` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `categories`
--

INSERT INTO `categories` (`code`, `name`) VALUES
('RAW_MATERIAL', 'Bahan Baku'),
('FINISHED_GOOD', 'Barang Jadi'),
('PACKAGING', 'Kemasan');

-- --------------------------------------------------------

--
-- Stand-in structure for view `inventory_logs`
-- (See below for the actual view)
--
DROP VIEW IF EXISTS `inventory_logs`;
CREATE TABLE `inventory_logs` (
`id` bigint(20)
,`item_sku` varchar(40)
,`batch_id` bigint(20)
,`type` varchar(30)
,`quantity` decimal(14,3)
,`reference_note` varchar(200)
,`reason` varchar(40)
,`created_at` timestamp(6)
);

-- --------------------------------------------------------

--
-- Table structure for table `items`
--

DROP TABLE IF EXISTS `items`;
CREATE TABLE `items` (
  `sku` varchar(40) NOT NULL,
  `name` varchar(80) NOT NULL,
  `category` varchar(30) NOT NULL,
  `base_unit` varchar(20) NOT NULL,
  `conversion_unit` varchar(20) NOT NULL,
  `conversion_factor` decimal(14,3) NOT NULL CHECK (`conversion_factor` > 0),
  `current_stock` decimal(14,3) NOT NULL DEFAULT 0.000 CHECK (`current_stock` >= 0),
  `min_stock` decimal(14,3) NOT NULL DEFAULT 0.000 CHECK (`min_stock` >= 0),
  `is_perishable` tinyint(1) NOT NULL DEFAULT 0,
  `active` tinyint(1) NOT NULL DEFAULT 1,
  `image_path` varchar(255) DEFAULT NULL,
  `default_expired_date` date DEFAULT NULL,
  `unit_price` decimal(14,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `items`
--

INSERT INTO `items` (`sku`, `name`, `category`, `base_unit`, `conversion_unit`, `conversion_factor`, `current_stock`, `min_stock`, `is_perishable`, `active`, `image_path`, `default_expired_date`, `unit_price`) VALUES
('AGB-1', 'Ati Ampela', 'RAW_MATERIAL', 'GR', 'Batch', 100.000, 5000.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-10', 'Nasi Jeruk', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-101', 'Air Lemon', 'RAW_MATERIAL', 'ML', 'ML', 1.000, 0.000, 1500.000, 0, 0, NULL, NULL, 0.00),
('AGB-11', 'Nasi Putih', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-12', 'Nasi Uduk', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-13', 'Paket Lengkap', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-14', 'Sambal Hijau', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-15', 'Sambal Merah', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-16', 'Tahu Goreng', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-17', 'Air Mineral', 'RAW_MATERIAL', 'Pcs', 'Batch', 1.000, 15.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-18', 'Coffee Beer', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 999999.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-19', 'Es batu', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-2', 'Ayam Goreng Basah 1 Ekor', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-20', 'Es Jeruk', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 400.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-21', 'Fanta Susu', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-22', 'Sarsaparilla', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-23', 'Teh Manis', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-24', 'Teh Tawar', 'RAW_MATERIAL', 'ML', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-25', 'Packaging Take Away', 'RAW_MATERIAL', 'PCS', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-26', 'TEST FOOD SM', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-27', 'Kulit balacan kecil', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-28', 'kulit balacan basar', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-29', 'kulit krispy kecil', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 1500.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-3', 'Ayam Goreng Basah 1 Potong', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-30', 'kulit krispy besar', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00),
('AGB-4', 'Ayam Goreng Basah 1/2 Ekor', 'RAW_MATERIAL', 'GR', 'Batch', 50.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-40', 'Es Kelapa', 'RAW_MATERIAL', 'ML', 'Box', 10.000, 0.000, 5.000, 1, 1, NULL, NULL, 0.00),
('AGB-5', 'Extra Sambal', 'RAW_MATERIAL', 'GR', 'Batch', 30.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-6', 'Jukut Goreng', 'RAW_MATERIAL', 'GR', 'Batch', 30.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-7', 'Kerupuk Coklat', 'RAW_MATERIAL', 'GR', 'Batch', 100.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-8', 'Kerupuk Putih', 'RAW_MATERIAL', 'GR', 'Batch', 6.000, 0.000, 0.000, 1, 1, NULL, NULL, 0.00),
('AGB-9', 'Nasi Ayam Tumbuk Basah', 'RAW_MATERIAL', 'GR', 'Batch', 1.000, 0.000, 0.000, 0, 1, NULL, NULL, 0.00);

-- --------------------------------------------------------

--
-- Table structure for table `item_batches`
--

DROP TABLE IF EXISTS `item_batches`;
CREATE TABLE `item_batches` (
  `id` bigint(20) NOT NULL,
  `item_sku` varchar(40) NOT NULL,
  `supplier_id` bigint(20) DEFAULT NULL,
  `batch_number` varchar(80) NOT NULL,
  `initial_qty` decimal(14,3) NOT NULL CHECK (`initial_qty` > 0),
  `remaining_qty` decimal(14,3) NOT NULL CHECK (`remaining_qty` >= 0),
  `purchase_price` decimal(14,2) NOT NULL DEFAULT 0.00 CHECK (`purchase_price` >= 0),
  `expired_date` date DEFAULT NULL,
  `version` bigint(20) NOT NULL DEFAULT 0,
  `Referensi_dokumen` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `item_batches`
--

INSERT INTO `item_batches` (`id`, `item_sku`, `supplier_id`, `batch_number`, `initial_qty`, `remaining_qty`, `purchase_price`, `expired_date`, `version`, `Referensi_dokumen`) VALUES
(11, 'AGB-17', 4, '1', 100.000, 15.000, 5.00, '2027-03-11', 3, NULL),
(12, 'AGB-1', 4, '55-00-12', 5000.000, 5000.000, 200.00, '2026-12-31', 0, NULL),
(13, 'AGB-18', 4, '77-001-21', 25.000, 25.000, 10.00, '2026-12-31', 0, NULL),
(14, 'AGB-20', 4, '22-01-19', 150.000, 150.000, 10.00, '2026-12-18', 0, NULL),
(15, 'AGB-20', 4, '12-10-2026', 250.000, 250.000, 10.00, '2026-12-30', 0, '/batch-references/f9fc7ef1-cbe1-416a-be21-66f334c7853e.jpg'),
(16, 'AGB-29', 4, '12-12-2026', 1500.000, 1500.000, 15.00, '2026-12-23', 0, '/batch-references/e94e5897-8015-4c92-8693-ff22cd0b4b3f.jpg'),
(17, 'AGB-18', 4, '15-12-2026', 150.000, 150.000, 10000.00, '2026-12-25', 0, '/batch-references/5717003a-9664-4531-9b30-7c86b5c00753.jpg'),
(18, 'AGB-18', NULL, 'ADJ-82C63932-5C4', 999824.000, 999824.000, 0.00, NULL, 0, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `menu_packages`
--

DROP TABLE IF EXISTS `menu_packages`;
CREATE TABLE `menu_packages` (
  `id` bigint(20) NOT NULL,
  `name` varchar(100) NOT NULL,
  `active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `menu_packages`
--

INSERT INTO `menu_packages` (`id`, `name`, `active`) VALUES
(1, 'Ati Ampela', 1),
(2, 'Extra Sambal', 1),
(3, 'Jukut Goreng', 1),
(4, 'Kerupuk Coklat', 1),
(5, 'Kerupuk Putih', 1),
(6, 'Nasi Ayam Tumbuk Basah', 1),
(7, 'Nasi Jeruk', 1),
(8, 'Nasi Putih', 1),
(9, 'Nasi Uduk', 1),
(10, 'Paket Lengkap', 1),
(11, 'Sambal Hijau', 1),
(12, 'Sambal Merah', 1),
(13, 'Tahu Goreng', 1),
(14, 'Air Mineral', 1),
(15, 'Coffee Beer', 1),
(16, 'Es batu', 1),
(17, 'Es Jeruk', 1),
(18, 'Fanta Susu', 1),
(19, 'Sarsaparilla', 1),
(20, 'Teh Manis', 1),
(21, 'Teh Tawar', 1),
(22, 'Packaging Take Away', 1),
(23, 'TEST FOOD SM', 1),
(24, 'Kulit balacan kecil', 1),
(25, 'kulit balacan basar', 1),
(26, 'kulit krispy kecil', 1),
(27, 'kulit krispy besar', 1),
(31, 'paketayam1', 1);

-- --------------------------------------------------------

--
-- Table structure for table `package_components`
--

DROP TABLE IF EXISTS `package_components`;
CREATE TABLE `package_components` (
  `id` bigint(20) NOT NULL,
  `recipe_id` bigint(20) NOT NULL,
  `item_sku` varchar(40) NOT NULL,
  `quantity` decimal(14,3) NOT NULL CHECK (`quantity` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `package_components`
--

INSERT INTO `package_components` (`id`, `recipe_id`, `item_sku`, `quantity`) VALUES
(23, 6, 'AGB-2', 1.000),
(24, 6, 'AGB-4', 1.000),
(25, 6, 'AGB-5', 1.000),
(26, 10, 'AGB-2', 1.000),
(27, 10, 'AGB-4', 1.000),
(28, 10, 'AGB-5', 1.000),
(29, 10, 'AGB-6', 1.000),
(30, 11, 'AGB-6', 1.000),
(31, 12, 'AGB-5', 1.000),
(33, 23, 'AGB-2', 1.000),
(34, 23, 'AGB-3', 1.000),
(35, 23, 'AGB-4', 1.000),
(36, 23, 'AGB-5', 1.000),
(37, 23, 'AGB-6', 1.000),
(38, 23, 'AGB-7', 0.300),
(39, 23, 'AGB-8', 1.000),
(50, 31, 'AGB-6', 1.000),
(51, 31, 'AGB-28', 1.000),
(52, 31, 'AGB-24', 250.000),
(53, 1, 'AGB-1', 1.000),
(54, 13, 'AGB-16', 1.000);

-- --------------------------------------------------------

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
CREATE TABLE `roles` (
  `id` bigint(20) NOT NULL,
  `role_name` varchar(40) NOT NULL,
  `description` varchar(160) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `roles`
--

INSERT INTO `roles` (`id`, `role_name`, `description`) VALUES
(1, 'ROLE_SUPER_ADMIN', 'Administrator sistem'),
(2, 'ROLE_HEAD_WAREHOUSE', 'Kepala gudang'),
(3, 'ROLE_PURCHASING', 'Staff purchasing'),
(4, 'ROLE_CASHIER', 'Kasir dan POS'),
(5, 'ROLE_OPERATIONAL_MANAGER', 'Manajer operasional'),
(6, 'ROLE_USER', 'Pengguna standar');

-- --------------------------------------------------------

--
-- Table structure for table `stock_movements`
--

DROP TABLE IF EXISTS `stock_movements`;
CREATE TABLE `stock_movements` (
  `id` bigint(20) NOT NULL,
  `item_sku` varchar(40) NOT NULL,
  `batch_id` bigint(20) DEFAULT NULL,
  `type` varchar(30) NOT NULL,
  `quantity` decimal(14,3) NOT NULL,
  `reference_note` varchar(200) DEFAULT NULL,
  `reason` varchar(40) DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6),
  `no_meja` varchar(40) DEFAULT NULL,
  `nomor_struk` varchar(80) DEFAULT NULL,
  `cashier_transaction_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `stock_movements`
--

INSERT INTO `stock_movements` (`id`, `item_sku`, `batch_id`, `type`, `quantity`, `reference_note`, `reason`, `created_at`, `no_meja`, `nomor_struk`, `cashier_transaction_id`) VALUES
(11, 'AGB-17', 11, 'IN', 100.000, '001-02', NULL, '2026-12-11 08:54:41.241140', NULL, NULL, NULL),
(12, 'AGB-17', 11, 'OUT_MANUAL', -50.000, 'kepake', NULL, '2026-12-11 08:56:53.200312', NULL, NULL, NULL),
(13, 'AGB-17', 11, 'ADJUSTMENT', -25.000, '', 'EXPIRED', '2026-12-11 09:02:31.582658', NULL, NULL, NULL),
(14, 'AGB-1', 12, 'IN', 5000.000, '', NULL, '2026-12-12 12:24:53.523133', NULL, NULL, NULL),
(15, 'AGB-18', 13, 'IN', 25.000, 'gambar', NULL, '2026-12-12 12:51:44.885179', NULL, NULL, NULL),
(16, 'AGB-20', 14, 'IN', 150.000, 'kode gambar', NULL, '2026-12-12 12:54:17.066479', NULL, NULL, NULL),
(17, 'AGB-20', 15, 'IN', 250.000, NULL, NULL, '2026-12-12 13:10:58.855050', NULL, NULL, NULL),
(18, 'AGB-29', 16, 'IN', 1500.000, NULL, NULL, '2026-12-12 13:35:20.336156', NULL, NULL, NULL),
(19, 'AGB-18', 17, 'IN', 150.000, NULL, NULL, '2026-12-13 20:00:57.685313', NULL, NULL, NULL),
(20, 'AGB-18', 18, 'ADJUSTMENT', 999824.000, NULL, 'DAMAGED', '2026-12-16 01:44:15.122826', NULL, NULL, NULL),
(21, 'AGB-17', 11, 'OUT_MANUAL', -10.000, '', 'OTHER', '2026-12-16 02:13:58.628793', NULL, NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `stock_opnames`
--

DROP TABLE IF EXISTS `stock_opnames`;
CREATE TABLE `stock_opnames` (
  `id` bigint(20) NOT NULL,
  `item_sku` varchar(40) NOT NULL,
  `book_qty` decimal(14,3) NOT NULL,
  `physical_qty` decimal(14,3) NOT NULL,
  `variance` decimal(14,3) NOT NULL,
  `reason` varchar(40) NOT NULL,
  `reference_note` varchar(200) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'pending',
  `submitted_by` varchar(80) NOT NULL,
  `approved_by` varchar(80) DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6),
  `approved_at` timestamp(6) NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `stock_opnames`
--

INSERT INTO `stock_opnames` (`id`, `item_sku`, `book_qty`, `physical_qty`, `variance`, `reason`, `reference_note`, `status`, `submitted_by`, `approved_by`, `created_at`, `approved_at`) VALUES
(1, 'AGB-17', 50.000, 10.000, -40.000, 'LOST', '', 'rejected', 'superadmin', 'manager', '2026-12-11 09:01:08.980203', '2026-12-11 09:02:40.912554'),
(2, 'AGB-17', 50.000, 25.000, -25.000, 'EXPIRED', '', 'approved', 'warehouse', 'manager', '2026-12-11 09:01:37.721328', '2026-12-11 09:02:31.585715'),
(3, 'AGB-1', 5000.000, 25.000, -4975.000, 'EXPIRED', NULL, 'rejected', 'warehouse', 'manager', '2026-12-12 12:26:16.648994', '2026-12-12 12:26:39.774333'),
(4, 'AGB-20', 400.000, 15.000, -385.000, 'EXPIRED', NULL, 'pending', 'warehouse', NULL, '2026-12-12 14:09:08.774626', NULL),
(5, 'AGB-18', 175.000, 999999.000, 999824.000, 'DAMAGED', NULL, 'approved', 'askar', 'manager', '2026-12-13 20:01:50.555161', '2026-12-16 01:44:15.125417'),
(6, 'AGB-17', 25.000, 100.000, 75.000, 'DAMAGED', NULL, 'pending', 'askar', NULL, '2026-12-16 01:52:44.195791', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `suppliers`
--

DROP TABLE IF EXISTS `suppliers`;
CREATE TABLE `suppliers` (
  `id` bigint(20) NOT NULL,
  `name` varchar(80) NOT NULL,
  `contact_name` varchar(100) DEFAULT NULL,
  `phone` varchar(40) DEFAULT NULL,
  `email` varchar(160) DEFAULT NULL,
  `lead_time_days` int(11) NOT NULL CHECK (`lead_time_days` >= 0),
  `active` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `suppliers`
--

INSERT INTO `suppliers` (`id`, `name`, `contact_name`, `phone`, `email`, `lead_time_days`, `active`) VALUES
(4, 'Fahri', 'Fizi', '08117220612', 'Alfarizi@gmail.com', 10, 1);

-- --------------------------------------------------------

--
-- Table structure for table `supplier_item_prices`
--

DROP TABLE IF EXISTS `supplier_item_prices`;
CREATE TABLE `supplier_item_prices` (
  `id` bigint(20) NOT NULL,
  `unit_price` decimal(14,2) NOT NULL,
  `item_sku` varchar(40) NOT NULL,
  `supplier_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `units`
--

DROP TABLE IF EXISTS `units`;
CREATE TABLE `units` (
  `code` varchar(20) NOT NULL,
  `name` varchar(40) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `units`
--

INSERT INTO `units` (`code`, `name`) VALUES
('G', 'Gram'),
('GR', 'GRAM'),
('KG', 'KILOGRAM'),
('L', 'LITER'),
('Liter', 'Liter'),
('ML', 'MILILITER'),
('PCS', 'PCS'),
('PORSI', 'PORSI');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `username` varchar(80) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `email` varchar(160) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `supplier_id` bigint(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Table structure for table `password_reset_tokens`
--

DROP TABLE IF EXISTS `password_reset_tokens`;
CREATE TABLE `password_reset_tokens` (
  `id` bigint(20) NOT NULL,
  `user_id` bigint(20) NOT NULL,
  `token_hash` varchar(64) NOT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6),
  `expires_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6),
  `used_at` timestamp(6) NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password_hash`, `enabled`) VALUES
(1, 'superadmin', '$2a$10$KOGuWseAsUOTNlVHX9e1fOjaHTXwCeeXTktcMyMEKs5JJUxRLhsTm', 1),
(2, 'warehouse', '$2a$10$/XQRS0CKGv/sYD5ouN.pQ.qeQYFJ6trWuO3iFBSyDpysTy4blLxFG', 1),
(3, 'purchasing', '$2a$10$pMmF/juT4/CMNJg1Hv5J.e9ifhKnWx./2TvmjieJEFzWUVV.gayxa', 1),
(4, 'cashier', '$2a$10$.GF59S3ZuFhtMBSNPaylCu0cmaVtiNqDMY10sL88vHNGgRuCTF6z6', 1),
(5, 'manager', '$2a$10$Grb7riEcEQB67GhAAJAA.ex8SIk8JIGgN0Y3V8MfQHwernzQvRd3G', 1),
(7, 'askar', '$2a$10$R9Y0wyrRt48EuLNwpJTjo.TdHAzaDlQn1NsUdNKtn7BhEv6/IobMe', 1),
(8, 'demo', '$2a$10$0moQYaJtrnapYEB7iRd10O.GU1Ujaam7L/yE09B55GLTiMYeN7i3K', 1);

-- --------------------------------------------------------

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
CREATE TABLE `user_roles` (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `user_roles`
--

INSERT INTO `user_roles` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 2),
(3, 3),
(4, 4),
(5, 5),
(7, 1),
(8, 1);

-- --------------------------------------------------------

--
-- Structure for view `inventory_logs`
--
DROP TABLE IF EXISTS `inventory_logs`;

DROP VIEW IF EXISTS `inventory_logs`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `inventory_logs` AS SELECT `stock_movements`.`id` AS `id`, `stock_movements`.`item_sku` AS `item_sku`, `stock_movements`.`batch_id` AS `batch_id`, `stock_movements`.`type` AS `type`, `stock_movements`.`quantity` AS `quantity`, `stock_movements`.`reference_note` AS `reference_note`, `stock_movements`.`reason` AS `reason`, `stock_movements`.`created_at` AS `created_at` FROM `stock_movements`;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `alert_notifications`
--
ALTER TABLE `alert_notifications`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `alert_key` (`alert_key`),
  ADD KEY `fk_alert_batch` (`batch_id`),
  ADD KEY `idx_alert_active` (`active`,`kind`),
  ADD KEY `fk_alert_sku` (`item_sku`);

--
-- Indexes for table `alert_notification_reads`
--
ALTER TABLE `alert_notification_reads`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_alert_read_user` (`alert_id`,`user_id`),
  ADD KEY `idx_alert_read_user` (`user_id`);

--
-- Indexes for table `cashier_transactions`
--
ALTER TABLE `cashier_transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `FKoiljj3tkke37xne1cwes6hia2` (`menu_paket_id`);

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`code`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `items`
--
ALTER TABLE `items`
  ADD PRIMARY KEY (`sku`),
  ADD UNIQUE KEY `uq_items_name` (`name`),
  ADD KEY `fk_items_category` (`category`),
  ADD KEY `fk_items_base_unit` (`base_unit`);

--
-- Indexes for table `item_batches`
--
ALTER TABLE `item_batches`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_item_batches_expired_date` (`expired_date`),
  ADD KEY `fk_item_batch_supplier` (`supplier_id`),
  ADD KEY `fk_item_batch_sku` (`item_sku`),
  ADD KEY `idx_item_batches_fefo` (`item_sku`,`expired_date`,`id`);

--
-- Indexes for table `menu_packages`
--
ALTER TABLE `menu_packages`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `package_components`
--
ALTER TABLE `package_components`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `UK5tigs4ka398hv7ai327ejvd8p` (`recipe_id`,`item_sku`),
  ADD KEY `fk_package_components_sku` (`item_sku`);

--
-- Indexes for table `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_password_reset_user` (`user_id`),
  ADD UNIQUE KEY `uq_password_reset_hash` (`token_hash`);

--
-- Indexes for table `roles`
--
ALTER TABLE `roles`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Indexes for table `stock_movements`
--
ALTER TABLE `stock_movements`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_stock_movements_ingredient_created` (`created_at`),
  ADD KEY `idx_stock_movements_batch_created` (`batch_id`,`created_at`),
  ADD KEY `fk_stock_movement_sku` (`item_sku`),
  ADD KEY `FKgi20v1vhk1uf2r3gq5djl0dnt` (`cashier_transaction_id`);

--
-- Indexes for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_stock_opnames_status_created` (`status`,`created_at`),
  ADD KEY `idx_stock_opnames_item` (`item_sku`);

--
-- Indexes for table `suppliers`
--
ALTER TABLE `suppliers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `supplier_item_prices`
--
ALTER TABLE `supplier_item_prices`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_supplier_item_price` (`supplier_id`,`item_sku`);

--
-- Indexes for table `units`
--
ALTER TABLE `units`
  ADD PRIMARY KEY (`code`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `uq_users_email` (`email`),
  ADD UNIQUE KEY `uq_users_supplier` (`supplier_id`);

--
-- Indexes for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD PRIMARY KEY (`user_id`,`role_id`),
  ADD KEY `fk_user_role_role` (`role_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `alert_notifications`
--
ALTER TABLE `alert_notifications`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=72;

--
-- AUTO_INCREMENT for table `alert_notification_reads`
--
ALTER TABLE `alert_notification_reads`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `cashier_transactions`
--
ALTER TABLE `cashier_transactions`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `item_batches`
--
ALTER TABLE `item_batches`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=19;

--
-- AUTO_INCREMENT for table `menu_packages`
--
ALTER TABLE `menu_packages`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `package_components`
--
ALTER TABLE `package_components`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- AUTO_INCREMENT for table `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `stock_movements`
--
ALTER TABLE `stock_movements`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=22;

--
-- AUTO_INCREMENT for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `suppliers`
--
ALTER TABLE `suppliers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `supplier_item_prices`
--
ALTER TABLE `supplier_item_prices`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `alert_notifications`
--
ALTER TABLE `alert_notifications`
  ADD CONSTRAINT `fk_alert_batch` FOREIGN KEY (`batch_id`) REFERENCES `item_batches` (`id`),
  ADD CONSTRAINT `fk_alert_notifications_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_alert_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `alert_notification_reads`
--
ALTER TABLE `alert_notification_reads`
  ADD CONSTRAINT `fk_alert_read_alert` FOREIGN KEY (`alert_id`) REFERENCES `alert_notifications` (`id`),
  ADD CONSTRAINT `fk_alert_read_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `cashier_transactions`
--
ALTER TABLE `cashier_transactions`
  ADD CONSTRAINT `FKoiljj3tkke37xne1cwes6hia2` FOREIGN KEY (`menu_paket_id`) REFERENCES `menu_packages` (`id`);

--
-- Constraints for table `items`
--
ALTER TABLE `items`
  ADD CONSTRAINT `fk_items_base_unit` FOREIGN KEY (`base_unit`) REFERENCES `units` (`code`),
  ADD CONSTRAINT `fk_items_category` FOREIGN KEY (`category`) REFERENCES `categories` (`code`);

--
-- Constraints for table `item_batches`
--
ALTER TABLE `item_batches`
  ADD CONSTRAINT `fk_item_batch_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_item_batch_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`),
  ADD CONSTRAINT `fk_item_batches_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE;

--
-- Constraints for table `package_components`
--
ALTER TABLE `package_components`
  ADD CONSTRAINT `fk_package_components_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_recipe_ingredient_recipe` FOREIGN KEY (`recipe_id`) REFERENCES `menu_packages` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `stock_movements`
--
ALTER TABLE `stock_movements`
  ADD CONSTRAINT `FKgi20v1vhk1uf2r3gq5djl0dnt` FOREIGN KEY (`cashier_transaction_id`) REFERENCES `cashier_transactions` (`id`),
  ADD CONSTRAINT `fk_stock_movement_batch` FOREIGN KEY (`batch_id`) REFERENCES `item_batches` (`id`),
  ADD CONSTRAINT `fk_stock_movement_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_stock_movements_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE;

--
-- Constraints for table `password_reset_tokens`
--
ALTER TABLE `password_reset_tokens`
  ADD CONSTRAINT `fk_password_reset_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  ADD CONSTRAINT `fk_stock_opnames_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE;

--
-- Constraints for table `supplier_item_prices`
--
ALTER TABLE `supplier_item_prices`
  ADD CONSTRAINT `FKltkbl2xwfyd0n5a35dw71nfwj` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`);

--
-- Constraints for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  ADD CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`);
SET FOREIGN_KEY_CHECKS = 1;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
