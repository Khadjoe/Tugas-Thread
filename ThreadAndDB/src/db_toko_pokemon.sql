CREATE DATABASE db_toko_pokemon;
USE db_toko_pokemon;

CREATE TABLE kartu_pokemon (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nama_kartu VARCHAR(100) NOT NULL,
    harga INT NOT NULL,
    stok INT NOT NULL
);

INSERT INTO kartu_pokemon (nama_kartu, harga, stok) VALUES
('Scarlet & Violet Booster', 60000, 25),
('151 Special Edition', 85000, 10);