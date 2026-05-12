CREATE DATABASE IF NOT EXISTS furniture_db;
USE furniture_db;

CREATE TABLE IF NOT EXISTS furniture (
  furniture_id INT AUTO_INCREMENT PRIMARY KEY,

  item_name VARCHAR(80) NOT NULL,
  category ENUM('Seating','Table','Storage','Bed','Desk','Outdoor','Decor','Other') NOT NULL,
  material ENUM('Wood','Metal','Plastic','Glass','Fabric','Leather','Mixed') NOT NULL,
  color VARCHAR(30) NOT NULL,
  room_type ENUM('Living Room','Bedroom','Dining Room','Office','Outdoor','Bathroom','Other') NOT NULL,

  price DECIMAL(8,2) NOT NULL DEFAULT 0.00,
  weight_lbs DECIMAL(6,2) NOT NULL DEFAULT 0.00,

  assembled BOOLEAN NOT NULL DEFAULT FALSE,
  in_stock_qty INT NOT NULL DEFAULT 0,
  reorder_level INT NOT NULL DEFAULT 5,

  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT uq_item_name UNIQUE (item_name),
  CONSTRAINT chk_price_nonneg CHECK (price >= 0),
  CONSTRAINT chk_weight_nonneg CHECK (weight_lbs >= 0),
  CONSTRAINT chk_stock_nonneg CHECK (in_stock_qty >= 0),
  CONSTRAINT chk_reorder_nonneg CHECK (reorder_level >= 0)
);
