-- Create database if not exists
CREATE DATABASE IF NOT EXISTS rentvideo_db;
USE rentvideo_db;

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    role VARCHAR(50) NOT NULL DEFAULT 'CUSTOMER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_role CHECK (role IN ('CUSTOMER', 'ADMIN'))
);

-- Create videos table
CREATE TABLE IF NOT EXISTS videos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    director VARCHAR(255) NOT NULL,
    genre VARCHAR(100) NOT NULL,
    available_for_rent BOOLEAN DEFAULT true NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create rentals table
CREATE TABLE IF NOT EXISTS rentals (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    video_id BIGINT NOT NULL,
    rental_date TIMESTAMP NOT NULL,
    return_date TIMESTAMP,
    is_active BOOLEAN DEFAULT true NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (video_id) REFERENCES videos(id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_video_title ON videos(title);
CREATE INDEX idx_rental_user ON rentals(user_id);
CREATE INDEX idx_rental_video ON rentals(video_id);
CREATE INDEX idx_rental_active ON rentals(user_id, is_active);

-- Insert sample data
INSERT INTO users (email, password, first_name, last_name, role) VALUES
('admin@example.com', '$2a$10$Ej8N8QaEKqI2r9mPi5Ua5OlKLqEb1.gxPx4mKw4L3cLqHVKwGqbwy', 'Admin', 'User', 'ADMIN'),
('customer1@example.com', '$2a$10$Ej8N8QaEKqI2r9mPi5Ua5OlKLqEb1.gxPx4mKw4L3cLqHVKwGqbwy', 'John', 'Doe', 'CUSTOMER'),
('customer2@example.com', '$2a$10$Ej8N8QaEKqI2r9mPi5Ua5OlKLqEb1.gxPx4mKw4L3cLqHVKwGqbwy', 'Jane', 'Smith', 'CUSTOMER');

INSERT INTO videos (title, director, genre, available_for_rent) VALUES
('The Matrix', 'Lana Wachowski, Lilly Wachowski', 'Sci-Fi', true),
('Inception', 'Christopher Nolan', 'Sci-Fi', true),
('The Dark Knight', 'Christopher Nolan', 'Action', true),
('Interstellar', 'Christopher Nolan', 'Sci-Fi', true),
('Pulp Fiction', 'Quentin Tarantino', 'Crime', true),
('The Shawshank Redemption', 'Frank Darabont', 'Drama', true),
('The Godfather', 'Francis Ford Coppola', 'Crime', true),
('Forrest Gump', 'Robert Zemeckis', 'Drama', true);

-- Note: The password hashes are for 'password123'
