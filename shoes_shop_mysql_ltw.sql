-- MySQL dump 10.13  Distrib 8.0.43, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: btlweb
-- ------------------------------------------------------
-- Server version	8.0.43

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `cart_items`
--

DROP TABLE IF EXISTS `cart_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `cart_items` (
  `cart_item_id` int NOT NULL AUTO_INCREMENT,
  `cart_id` int NOT NULL,
  `variant_id` int NOT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_item_id`),
  UNIQUE KEY `uk_cart_items_cart_variant` (`cart_id`,`variant_id`),
  KEY `idx_cart_items_cart` (`cart_id`),
  KEY `fk_cart_items_variant` (`variant_id`),
  CONSTRAINT `fk_cart_items_cart` FOREIGN KEY (`cart_id`) REFERENCES `carts` (`cart_id`) ON DELETE CASCADE,
  CONSTRAINT `fk_cart_items_variant` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`) ON DELETE RESTRICT,
  CONSTRAINT `ck_cart_items_quantity_positive` CHECK ((`quantity` > 0))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `cart_items`
--

LOCK TABLES `cart_items` WRITE;
/*!40000 ALTER TABLE `cart_items` DISABLE KEYS */;
/*!40000 ALTER TABLE `cart_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `carts`
--

DROP TABLE IF EXISTS `carts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `carts` (
  `cart_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `status` enum('active','checked_out','abandoned') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`cart_id`),
  UNIQUE KEY `uk_carts_user_active` (`user_id`,`status`),
  KEY `idx_carts_user` (`user_id`),
  CONSTRAINT `fk_carts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `carts`
--

LOCK TABLES `carts` WRITE;
/*!40000 ALTER TABLE `carts` DISABLE KEYS */;
INSERT INTO `carts` VALUES (1,2,'active','2026-04-08 00:08:41','2026-04-08 00:08:41'),(2,6,'active','2026-04-12 22:43:38','2026-04-12 22:43:38');
/*!40000 ALTER TABLE `carts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `categories`
--

DROP TABLE IF EXISTS `categories`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `categories` (
  `category_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  PRIMARY KEY (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `categories`
--

LOCK TABLES `categories` WRITE;
/*!40000 ALTER TABLE `categories` DISABLE KEYS */;
INSERT INTO `categories` VALUES (1,'Nike','Just Do It'),(2,'Adidas','Impossible is Nothing'),(3,'Converse','Classic Canvas'),(4,'Vans','Off The Wall'),(5,'Bitis','Nâng niu bàn chân Việt'),(6,'New Balance','Retro Style'),(7,'Puma','Forever Faster'),(8,'testing','test');
/*!40000 ALTER TABLE `categories` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `colors`
--

DROP TABLE IF EXISTS `colors`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `colors` (
  `color_id` int NOT NULL AUTO_INCREMENT,
  `color_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `hex_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`color_id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `colors`
--

LOCK TABLES `colors` WRITE;
/*!40000 ALTER TABLE `colors` DISABLE KEYS */;
INSERT INTO `colors` VALUES (1,'Trắng','#FFFFFF'),(2,'Đen','#000000'),(3,'Đỏ','#FF0000'),(4,'Xanh Dương','#0000FF'),(5,'Xám','#808080'),(6,'Vàng','#FFFF00'),(7,'Kem','#FFFDD0'),(8,'sample color','#943939');
/*!40000 ALTER TABLE `colors` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_items`
--

DROP TABLE IF EXISTS `order_items`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_items` (
  `order_item_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int DEFAULT NULL,
  `variant_id` int DEFAULT NULL,
  `quantity` int NOT NULL,
  `unit_price` decimal(10,2) NOT NULL,
  `subtotal` decimal(15,2) NOT NULL,
  PRIMARY KEY (`order_item_id`),
  KEY `order_id` (`order_id`),
  KEY `variant_id` (`variant_id`),
  CONSTRAINT `order_items_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`),
  CONSTRAINT `order_items_ibfk_2` FOREIGN KEY (`variant_id`) REFERENCES `product_variants` (`variant_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_items`
--

LOCK TABLES `order_items` WRITE;
/*!40000 ALTER TABLE `order_items` DISABLE KEYS */;
INSERT INTO `order_items` VALUES (1,1,1,2,2900000.00,5800000.00),(2,2,6,1,3200000.00,3200000.00),(3,3,12,1,1600000.00,1600000.00),(4,4,4,2,4500000.00,9000000.00),(5,5,14,1,999000.00,999000.00),(6,6,1,1,2900000.00,2900000.00),(7,7,8,2,2100000.00,4200000.00),(8,8,12,4,1600000.00,6400000.00),(9,9,12,3,1600000.00,4800000.00),(10,10,13,3,1600000.00,4800000.00),(11,11,12,3,1600000.00,4800000.00),(12,12,13,3,1600000.00,4800000.00),(13,13,23,2,2400000.00,4800000.00),(14,13,28,1,2800000.00,2800000.00),(15,14,30,2,799000.00,1598000.00);
/*!40000 ALTER TABLE `order_items` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `orders`
--

DROP TABLE IF EXISTS `orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `orders` (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int DEFAULT NULL,
  `customer_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `shipping_address` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone_number` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `total_amount` decimal(15,2) DEFAULT NULL,
  `status` enum('pending','processing','shipped','cancelled') COLLATE utf8mb4_unicode_ci DEFAULT 'pending',
  `order_date` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `orders`
--

LOCK TABLES `orders` WRITE;
/*!40000 ALTER TABLE `orders` DISABLE KEYS */;
INSERT INTO `orders` VALUES (1,2,'Nguyễn Văn A',NULL,NULL,5800000.00,'pending','2026-01-28 21:23:14'),(2,2,'Trần Thị B',NULL,NULL,3200000.00,'pending','2026-01-29 21:23:14'),(3,2,'Lê Văn C',NULL,NULL,1600000.00,'pending','2026-01-30 21:23:14'),(4,2,'Phạm D',NULL,NULL,9000000.00,'pending','2026-01-31 21:23:14'),(5,2,'Hoàng E',NULL,NULL,999000.00,'pending','2026-02-01 21:23:14'),(6,2,'Khách Vãng Lai',NULL,NULL,2900000.00,'pending','2026-02-02 21:23:14'),(7,3,'naruto',NULL,NULL,4200000.00,'pending','2026-02-02 22:16:12'),(8,3,'Khách Vãng Lai',NULL,NULL,6400000.00,'pending','2026-02-02 23:53:55'),(9,3,'Khách Vãng Lai',NULL,NULL,4800000.00,'pending','2026-02-02 23:54:35'),(10,3,'Khách Vãng Lai',NULL,NULL,4800000.00,'pending','2026-02-02 23:55:40'),(11,3,'Khách Vãng Lai',NULL,NULL,4800000.00,'pending','2026-02-02 23:56:05'),(12,3,'Khách Vãng Lai',NULL,NULL,4800000.00,'pending','2026-02-02 23:56:33'),(13,6,'Goku god',NULL,'09120064223',7600000.00,'pending','2026-04-12 23:52:13'),(14,6,'Goku god',NULL,'09120064223',1598000.00,'pending','2026-04-12 23:53:22');
/*!40000 ALTER TABLE `orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_images`
--

DROP TABLE IF EXISTS `product_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_images` (
  `image_id` int NOT NULL AUTO_INCREMENT,
  `product_id` int NOT NULL,
  `source_type` enum('URL','UPLOAD') COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'URL',
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `file_path` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_primary` tinyint(1) NOT NULL DEFAULT '0',
  `sort_order` int NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`),
  KEY `idx_product_images_product` (`product_id`),
  CONSTRAINT `fk_product_images_product` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`) ON DELETE CASCADE,
  CONSTRAINT `ck_product_images_source_data` CHECK ((((`source_type` = _utf8mb4'URL') and (`image_url` is not null) and ((`file_path` is null) or (`file_path` = _utf8mb4''))) or ((`source_type` = _utf8mb4'UPLOAD') and (`file_path` is not null) and ((`image_url` is null) or (`image_url` = _utf8mb4'')))))
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_images`
--

LOCK TABLES `product_images` WRITE;
/*!40000 ALTER TABLE `product_images` DISABLE KEYS */;
INSERT INTO `product_images` VALUES (1,1,'URL','https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(2,2,'URL','https://images.unsplash.com/photo-1552346154-21d32810aba3?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(3,3,'URL','https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/29602e3589a54e4aad28ba0090edbf94_9366/Giay_Ultraboost_1.0_Xam_IE8976_HM1.jpg',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(4,4,'URL','https://images.unsplash.com/photo-1539185441755-769473a23570?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(5,5,'URL','https://images.unsplash.com/photo-1607522370275-f14206abe5d3?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(6,6,'URL','https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(7,7,'URL','https://images.unsplash.com/photo-1618677831708-0e7fda3148b4?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(8,8,'URL','https://images.unsplash.com/photo-1593081891731-fda0877988da?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(9,9,'URL','https://images.unsplash.com/photo-1608231387042-66d1773070a5?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(10,10,'URL','https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(11,11,'URL','https://images.unsplash.com/photo-1512374382149-233c42b6a83b?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(12,12,'URL','https://www.converse.vn/media/catalog/product/cache/fd0e379f89890db9af2334e8ce8c85ef/0/8/0882-CON166800C000007-1.jpg',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(13,13,'URL','https://bizweb.dktcdn.net/100/140/774/products/vans-slip-on-checkerboard-black-off-white-vn000eyebww-1.png?v=1625923436960',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(14,14,'URL','https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15'),(15,15,'URL','https://images.unsplash.com/photo-1617606002779-51d866bdd1d1?q=80&w=600',NULL,1,0,'2026-04-13 20:43:15','2026-04-13 20:43:15');
/*!40000 ALTER TABLE `product_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `product_variants`
--

DROP TABLE IF EXISTS `product_variants`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `product_variants` (
  `variant_id` int NOT NULL AUTO_INCREMENT,
  `product_id` int DEFAULT NULL,
  `color_id` int DEFAULT NULL,
  `size_id` int DEFAULT NULL,
  `stock_quantity` int DEFAULT '0',
  `sku` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('active','inactive','deleted') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'active',
  PRIMARY KEY (`variant_id`),
  UNIQUE KEY `sku` (`sku`),
  KEY `product_id` (`product_id`),
  KEY `color_id` (`color_id`),
  KEY `size_id` (`size_id`),
  CONSTRAINT `product_variants_ibfk_1` FOREIGN KEY (`product_id`) REFERENCES `products` (`product_id`),
  CONSTRAINT `product_variants_ibfk_2` FOREIGN KEY (`color_id`) REFERENCES `colors` (`color_id`),
  CONSTRAINT `product_variants_ibfk_3` FOREIGN KEY (`size_id`) REFERENCES `sizes` (`size_id`)
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `product_variants`
--

LOCK TABLES `product_variants` WRITE;
/*!40000 ALTER TABLE `product_variants` DISABLE KEYS */;
INSERT INTO `product_variants` VALUES (1,1,1,4,50,'NK-AF1-W-39','active'),(2,1,1,5,45,'NK-AF1-W-40','active'),(3,1,1,6,29,'NK-AF1-W-41','active'),(4,2,3,5,5,'NK-JD-R-40','active'),(5,2,2,6,3,'NK-JD-B-41','active'),(6,3,2,5,20,'AD-UB-B-40','active'),(7,3,5,6,15,'AD-UB-G-41','active'),(8,4,1,4,28,'AD-SS-W-39','active'),(9,4,1,5,25,'AD-SS-W-40','active'),(10,5,2,4,100,'CV-C70-B-39','active'),(11,5,6,5,50,'CV-C70-Y-40','active'),(12,6,2,5,50,'VN-OS-B-40','active'),(13,6,2,6,34,'VN-OS-B-41','active'),(14,7,4,5,80,'BT-HT-BL-40','active'),(15,7,4,6,70,'BT-HT-BL-41','active'),(16,8,1,5,10,'NB-550-W-40','active'),(17,8,7,6,8,'NB-550-C-41','active'),(18,9,3,5,12,'PM-SD-R-40','active'),(19,9,2,6,10,'PM-SD-B-41','active'),(20,10,4,5,20,'NK-PG-BL-40','active'),(21,10,5,6,18,'NK-PG-G-41','active'),(22,11,1,4,25,'AD-SP-W-39','active'),(23,11,1,5,20,'AD-SP-W-40','active'),(24,12,2,4,15,'CV-RS-B-39','active'),(25,12,1,5,10,'CV-RS-W-40','active'),(26,13,1,4,40,'VN-SL-W-39','active'),(27,13,1,5,35,'VN-SL-W-40','active'),(28,14,5,5,12,'NB-327-G-40','active'),(29,14,6,6,10,'NB-327-Y-41','active'),(30,15,2,4,50,'BT-ST-B-39','active'),(31,15,5,5,45,'BT-ST-G-40','active'),(32,16,8,9,6,'TE-T-SA-38.5','deleted');
/*!40000 ALTER TABLE `product_variants` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `products`
--

DROP TABLE IF EXISTS `products`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `products` (
  `product_id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `category_id` int DEFAULT NULL,
  `base_price` decimal(10,2) NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci,
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` enum('active','inactive','deleted') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'active',
  PRIMARY KEY (`product_id`),
  KEY `category_id` (`category_id`),
  CONSTRAINT `products_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `products`
--

LOCK TABLES `products` WRITE;
/*!40000 ALTER TABLE `products` DISABLE KEYS */;
INSERT INTO `products` VALUES (1,'Nike Air Force 1 Low',1,2900000.00,'Best Seller.','https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?q=80&w=600','active'),(2,'Nike Jordan 1 High',1,4500000.00,'Huyền thoại.','https://images.unsplash.com/photo-1552346154-21d32810aba3?q=80&w=600','active'),(3,'Adidas Ultraboost',2,3200000.00,'Êm ái.','https://assets.adidas.com/images/h_2000,f_auto,q_auto,fl_lossy,c_fill,g_auto/29602e3589a54e4aad28ba0090edbf94_9366/Giay_Ultraboost_1.0_Xam_IE8976_HM1.jpg','active'),(4,'Adidas Stan Smith',2,2100000.00,'Kinh điển.','https://images.unsplash.com/photo-1539185441755-769473a23570?q=80&w=600','active'),(5,'Converse Chuck 70',3,1800000.00,'Canvas.','https://images.unsplash.com/photo-1607522370275-f14206abe5d3?q=80&w=600','active'),(6,'Vans Old Skool',4,1600000.00,'Skater.','https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?q=80&w=600','active'),(7,'Bitis Hunter X',5,999000.00,'Việt Nam.','https://images.unsplash.com/photo-1618677831708-0e7fda3148b4?q=80&w=600','active'),(8,'New Balance 550',6,3500000.00,'Retro.','https://images.unsplash.com/photo-1593081891731-fda0877988da?q=80&w=600','active'),(9,'Puma Suede',7,1900000.00,'Da lộn.','https://images.unsplash.com/photo-1608231387042-66d1773070a5?q=80&w=600','active'),(10,'Nike Pegasus 40',1,3100000.00,'Chạy bộ.','https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=600','active'),(11,'Adidas Superstar',2,2400000.00,'Mũi sò.','https://images.unsplash.com/photo-1512374382149-233c42b6a83b?q=80&w=600','active'),(12,'Converse Run Star',3,2500000.00,'Đế cao.','https://www.converse.vn/media/catalog/product/cache/fd0e379f89890db9af2334e8ce8c85ef/0/8/0882-CON166800C000007-1.jpg','active'),(13,'Vans Slip-on',4,1500000.00,'Không dây.','https://bizweb.dktcdn.net/100/140/774/products/vans-slip-on-checkerboard-black-off-white-vn000eyebww-1.png?v=1625923436960','active'),(14,'New Balance 327',6,2800000.00,'Phá cách.','https://images.unsplash.com/photo-1551107696-a4b0c5a0d9a2?q=80&w=600','active'),(15,'Bitis Street',5,799000.00,'Đường phố.','https://images.unsplash.com/photo-1617606002779-51d866bdd1d1?q=80&w=600','active'),(16,'test',8,1110000.00,'test','','deleted');
/*!40000 ALTER TABLE `products` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sizes`
--

DROP TABLE IF EXISTS `sizes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sizes` (
  `size_id` int NOT NULL AUTO_INCREMENT,
  `size_number` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`size_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sizes`
--

LOCK TABLES `sizes` WRITE;
/*!40000 ALTER TABLE `sizes` DISABLE KEYS */;
INSERT INTO `sizes` VALUES (1,'36'),(2,'37'),(3,'38'),(4,'39'),(5,'40'),(6,'41'),(7,'42'),(8,'43'),(9,'38.5');
/*!40000 ALTER TABLE `sizes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `role` enum('admin','customer') COLLATE utf8mb4_unicode_ci DEFAULT 'customer',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin','admin123','Chủ Cửa Hàng',NULL,'admin'),(2,'staff','123456','Nhân Viên Bán Hàng',NULL,'customer'),(3,'bta','tungds2701','Bui Tuan Anh',NULL,'customer'),(5,'mtp','tungds270105','Sếp Tùng',NULL,'admin'),(6,'god','godku','Goku god','09120064223','customer');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-04-13 20:47:23
