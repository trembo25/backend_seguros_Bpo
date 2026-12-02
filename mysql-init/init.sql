CREATE DATABASE IF NOT EXISTS auth_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS liquidador_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

GRANT ALL PRIVILEGES ON auth_db.* TO 'bpo_app'@'%';
GRANT ALL PRIVILEGES ON liquidador_db.* TO 'bpo_app'@'%';
FLUSH PRIVILEGES;
