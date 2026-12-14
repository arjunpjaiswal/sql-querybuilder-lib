CREATE DATABASE querybuilder_test;
USE querybuilder_test;

CREATE TABLE users (
                       id    INT PRIMARY KEY AUTO_INCREMENT,
                       name  VARCHAR(100) NOT NULL,
                       email VARCHAR(150) UNIQUE NOT NULL
);

CREATE TABLE products (
                          id    INT PRIMARY KEY AUTO_INCREMENT,
                          name  VARCHAR(200) NOT NULL,
                          price DECIMAL(10,2) NOT NULL,
                          stock INT DEFAULT 0
);

CREATE TABLE orders (
                        id          INT PRIMARY KEY AUTO_INCREMENT,
                        user_id     INT NOT NULL,
                        product_id  INT NOT NULL,
                        quantity    INT DEFAULT 1,
                        total_price DECIMAL(10,2),
                        FOREIGN KEY (user_id)    REFERENCES users(id),
                        FOREIGN KEY (product_id) REFERENCES products(id)
);