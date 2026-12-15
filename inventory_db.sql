-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 14, 2026 at 03:37 PM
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
-- Database: `inventory_db`
--
CREATE DATABASE IF NOT EXISTS `inventory_db` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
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

-- --------------------------------------------------------

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
CREATE TABLE `categories` (
  `code` varchar(30) NOT NULL,
  `name` varchar(80) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `categories` (`code`, `name`) VALUES
  ('RAW_MATERIAL', 'Bahan Baku'),
  ('PACKAGING', 'Kemasan'),
  ('FINISHED_GOOD', 'Barang Jadi');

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
  `image_path` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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

-- --------------------------------------------------------

--
-- Table structure for table `stock_movements`
--

DROP TABLE IF EXISTS `stock_movements`;
CREATE TABLE `stock_movements` (
  `id` bigint(20) NOT NULL,
  `item_sku` varchar(40) DEFAULT NULL,
  `batch_id` bigint(20) DEFAULT NULL,
  `type` varchar(30) NOT NULL,
  `quantity` decimal(14,3) NOT NULL,
  `reference_note` varchar(200) DEFAULT NULL,
  `reason` varchar(40) DEFAULT NULL,
  `created_at` timestamp(6) NOT NULL DEFAULT current_timestamp(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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

-- --------------------------------------------------------

--
-- Table structure for table `units`
--

DROP TABLE IF EXISTS `units`;
CREATE TABLE `units` (
  `code` varchar(20) NOT NULL,
  `name` varchar(40) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `units` (`code`, `name`) VALUES
  ('KG', 'Kilogram'),
  ('G', 'Gram'),
  ('Liter', 'Liter'),
  ('ML', 'Mililiter'),
  ('Pcs', 'Pcs'),
  ('Porsi', 'Porsi');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL,
  `username` varchar(80) NOT NULL,
  `password_hash` varchar(100) NOT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
CREATE TABLE `user_roles` (
  `user_id` bigint(20) NOT NULL,
  `role_id` bigint(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Structure for view `inventory_logs`
--
DROP TABLE IF EXISTS `inventory_logs`;

DROP VIEW IF EXISTS `inventory_logs`;
CREATE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `inventory_logs` AS
SELECT `stock_movements`.`id` AS `id`, `stock_movements`.`item_sku` AS `item_sku`,
       `stock_movements`.`batch_id` AS `batch_id`, `stock_movements`.`type` AS `type`,
       `stock_movements`.`quantity` AS `quantity`, `stock_movements`.`reference_note` AS `reference_note`,
       `stock_movements`.`reason` AS `reason`, `stock_movements`.`created_at` AS `created_at`
FROM `stock_movements`;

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
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`code`),
  ADD UNIQUE KEY `name` (`name`);

--
-- Indexes for table `items`
--
ALTER TABLE `items`
  ADD UNIQUE KEY `sku` (`sku`),
  ADD UNIQUE KEY `uq_items_name` (`name`),
  ADD KEY `fk_items_category` (`category`),
  ADD KEY `fk_items_base_unit` (`base_unit`),
  ADD KEY `idx_items_sku` (`sku`);

--
-- Indexes for table `item_batches`
--
ALTER TABLE `item_batches`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_item_batches_expired_date` (`expired_date`),
  ADD KEY `fk_item_batch_supplier` (`supplier_id`),
  ADD KEY `fk_item_batch_sku` (`item_sku`);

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
  ADD UNIQUE KEY `uq_package_component_sku` (`recipe_id`,`item_sku`),
  ADD KEY `fk_package_components_sku` (`item_sku`);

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
  ADD KEY `fk_stock_movement_sku` (`item_sku`);

--
-- Indexes for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_stock_opnames_status_created` (`status`,`created_at`),
  ADD KEY `fk_stock_opnames_sku` (`item_sku`);

--
-- Indexes for table `suppliers`
--
ALTER TABLE `suppliers`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `name` (`name`);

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
  ADD UNIQUE KEY `username` (`username`);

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
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=71;

--
-- AUTO_INCREMENT for table `item_batches`
--
ALTER TABLE `item_batches`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=18;

--
-- AUTO_INCREMENT for table `menu_packages`
--
ALTER TABLE `menu_packages`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=33;

--
-- AUTO_INCREMENT for table `package_components`
--
ALTER TABLE `package_components`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=53;

--
-- AUTO_INCREMENT for table `roles`
--
ALTER TABLE `roles`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `stock_movements`
--
ALTER TABLE `stock_movements`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `suppliers`
--
ALTER TABLE `suppliers`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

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
  ADD CONSTRAINT `fk_stock_movement_batch` FOREIGN KEY (`batch_id`) REFERENCES `item_batches` (`id`),
  ADD CONSTRAINT `fk_stock_movement_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_stock_movements_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE;

--
-- Constraints for table `stock_opnames`
--
ALTER TABLE `stock_opnames`
  ADD CONSTRAINT `fk_stock_opnames_sku` FOREIGN KEY (`item_sku`) REFERENCES `items` (`sku`) ON UPDATE CASCADE;

--
-- Constraints for table `user_roles`
--
ALTER TABLE `user_roles`
  ADD CONSTRAINT `fk_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  ADD CONSTRAINT `fk_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
