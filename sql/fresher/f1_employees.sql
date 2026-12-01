-- F1. Lệnh CREATE TABLE employees (xem đề). Chỉ tạo bảng employees, không sửa bảng có sẵn.
CREATE TABLE customers (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    phone        VARCHAR(15),
    member_level VARCHAR(10)  NOT NULL DEFAULT 'STANDARD',
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);