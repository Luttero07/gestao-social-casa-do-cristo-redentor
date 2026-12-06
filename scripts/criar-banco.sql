-- Cria o banco e o usuário da aplicação (execute uma vez, conectado como root).
-- Troque TROQUE_ESTA_SENHA por uma senha forte antes de executar.
CREATE DATABASE IF NOT EXISTS gestao_social
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'gestao_social'@'localhost' IDENTIFIED BY 'TROQUE_ESTA_SENHA';

-- Privilégios apenas sobre o banco do sistema (princípio do menor privilégio).
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES, DROP
    ON gestao_social.* TO 'gestao_social'@'localhost';
FLUSH PRIVILEGES;
