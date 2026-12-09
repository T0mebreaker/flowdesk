-- FlowDesk JavaWeb 实战：MySQL 8.0+
-- 密码只存 BCrypt 哈希，不要存明文；具体登录账号请在后端初始化时创建。
CREATE DATABASE IF NOT EXISTS flowdesk DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE flowdesk;

CREATE TABLE IF NOT EXISTS sys_user (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(30) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  real_name VARCHAR(50) NOT NULL,
  role VARCHAR(10) NOT NULL DEFAULT 'MEMBER',
  enabled TINYINT(1) NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_sys_user_username(username),
  KEY idx_sys_user_role(role),
  CONSTRAINT chk_sys_user_role CHECK(role IN ('ADMIN','MEMBER'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket_category (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(40) NOT NULL,
  description VARCHAR(200) NOT NULL DEFAULT '',
  UNIQUE KEY uk_ticket_category_name(name)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(100) NOT NULL,
  description TEXT NOT NULL,
  category_id BIGINT UNSIGNED NOT NULL,
  creator_id BIGINT UNSIGNED NOT NULL,
  assignee_id BIGINT UNSIGNED NULL,
  priority VARCHAR(10) NOT NULL DEFAULT 'MEDIUM',
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  due_at DATETIME NULL,
  image_url TEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_ticket_category(category_id),
  KEY idx_ticket_creator(creator_id),
  KEY idx_ticket_assignee(assignee_id),
  KEY idx_ticket_status_priority(status,priority),
  KEY idx_ticket_created(id),
  CONSTRAINT fk_ticket_category FOREIGN KEY(category_id) REFERENCES ticket_category(id) ON DELETE RESTRICT,
  CONSTRAINT fk_ticket_creator FOREIGN KEY(creator_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT fk_ticket_assignee FOREIGN KEY(assignee_id) REFERENCES sys_user(id) ON DELETE RESTRICT,
  CONSTRAINT chk_ticket_priority CHECK(priority IN ('LOW','MEDIUM','HIGH','URGENT')),
  CONSTRAINT chk_ticket_status CHECK(status IN ('OPEN','IN_PROGRESS','RESOLVED','CLOSED'))
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ticket_comment (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY,
  ticket_id BIGINT UNSIGNED NOT NULL,
  user_id BIGINT UNSIGNED NOT NULL,
  content VARCHAR(1000) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_comment_ticket(ticket_id,id),
  CONSTRAINT fk_comment_ticket FOREIGN KEY(ticket_id) REFERENCES ticket(id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_user FOREIGN KEY(user_id) REFERENCES sys_user(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

INSERT INTO ticket_category(name,description) VALUES
('账号与权限','登录、权限与账号申请'),
('设备与硬件','电脑、打印机与办公设备'),
('软件与系统','办公软件与内部系统'),
('其他支持','不属于以上类别的问题')
ON DUPLICATE KEY UPDATE description=VALUES(description);

-- TODO 学习者自行完成：实现后端启动时的管理员初始化逻辑。
-- 例如通过 PasswordEncoder.encode("管理员密码") 得到 BCrypt 哈希，然后 INSERT sys_user。
-- 绝对不要在业务代码中明文保存或比较密码。
