--liquibase formatted sql

--changeset customer-service:004-reference-data
INSERT INTO menu(role,path,position) VALUES
 ('ADMIN','dashboard',1),('ADMIN','users',2),('ADMIN','registers',3),('ADMIN','services',4),('ADMIN','payment-methods',5),('ADMIN','contracts',6),('ADMIN','payments',7),
 ('MANAGER','users',1),('MANAGER','cashiers',2),('MANAGER','registers',3),('MANAGER','tickets',4),
 ('CASHIER','registers',1),('CASHIER','tickets',2),('CASHIER','customers',3),('CASHIER','contracts',4),('CASHIER','payments',5),('CASHIER','services',6),('CASHIER','payment-methods',7),
 ('CUSTOMER','tickets',1);
INSERT INTO registers(name) VALUES ('A01'),('A02'),('B01');
INSERT INTO services(name,description,equipment,speed_mbps,price) VALUES
 ('Fibra 100','Fibra residencial','Router óptico',100,19.99),
 ('Fibra 300','Fibra residencial','Router Wi-Fi 6',300,29.99),
 ('Fibra 600','Fibra residencial','Router Wi-Fi 6 con extensor',600,39.99);
INSERT INTO methods(name) VALUES ('Efectivo'),('Tarjeta'),('Transferencia');
