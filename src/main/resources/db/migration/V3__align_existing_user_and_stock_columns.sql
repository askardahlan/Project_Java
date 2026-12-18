ALTER TABLE `users`
  ADD COLUMN IF NOT EXISTS `email` varchar(160) NULL,
  ADD COLUMN IF NOT EXISTS `supplier_id` bigint(20) NULL,
  ADD UNIQUE INDEX IF NOT EXISTS `uq_users_email` (`email`),
  ADD UNIQUE INDEX IF NOT EXISTS `uq_users_supplier` (`supplier_id`);

ALTER TABLE `users`
  ADD CONSTRAINT `fk_users_supplier` FOREIGN KEY (`supplier_id`) REFERENCES `suppliers` (`id`);

ALTER TABLE `cashier_transactions`
  MODIFY COLUMN `created_at` timestamp(6) NOT NULL;

ALTER TABLE `stock_movements`
  MODIFY COLUMN `item_sku` varchar(40) NOT NULL;
