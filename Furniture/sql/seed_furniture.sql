USE furniture_db;

INSERT INTO furniture
(item_name, category, material, color, room_type, price, weight_lbs, assembled, in_stock_qty, reorder_level)
VALUES
('Modern Sofa','Seating','Fabric','Gray','Living Room',899.99,180.5,0,12,4),
('Leather Recliner','Seating','Leather','Brown','Living Room',749.99,155.0,1,8,3),
('Dining Table','Table','Wood','Dark Brown','Dining Room',599.99,210.0,0,6,2),
('Office Desk','Desk','Wood','Black','Office',349.99,120.0,0,10,4),
('Queen Bed Frame','Bed','Metal','Black','Bedroom',499.99,140.0,0,7,3),
('Bookshelf','Storage','Wood','White','Office',199.99,85.0,0,15,5),
('Nightstand','Storage','Wood','Brown','Bedroom',129.99,40.0,1,20,6),
('Coffee Table','Table','Glass','Clear','Living Room',249.99,60.0,0,9,3),
('TV Stand','Storage','Wood','Black','Living Room',299.99,95.0,0,11,4),
('Wardrobe','Storage','Wood','White','Bedroom',799.99,250.0,0,4,2),
('Bar Stool','Seating','Metal','Silver','Dining Room',89.99,25.0,1,30,10),
('Outdoor Chair','Outdoor','Plastic','White','Outdoor',59.99,18.0,1,40,15),
('Patio Table','Outdoor','Metal','Black','Outdoor',199.99,90.0,0,8,3),
('Office Chair','Seating','Fabric','Black','Office',279.99,45.0,1,14,5),
('Filing Cabinet','Storage','Metal','Gray','Office',189.99,110.0,1,9,4),
('Dresser','Storage','Wood','Brown','Bedroom',549.99,200.0,0,6,2),
('Bedside Lamp','Decor','Mixed','Gold','Bedroom',79.99,10.0,1,25,8),
('Mirror','Decor','Glass','Silver','Bathroom',149.99,35.0,1,13,4),
('Console Table','Table','Wood','Black','Living Room',399.99,95.0,0,7,3),
('Accent Chair','Seating','Fabric','Blue','Living Room',329.99,70.0,0,10,4);
