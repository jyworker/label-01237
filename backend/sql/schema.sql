-- 创建数据库
CREATE DATABASE IF NOT EXISTS material_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE material_db;

-- 教辅资料表
DROP TABLE IF EXISTS tb_teaching_material;
CREATE TABLE tb_teaching_material (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '资料id',
    material_name VARCHAR(50) NOT NULL COMMENT '资料名称',
    material_subject VARCHAR(50) NOT NULL COMMENT '资料科目',
    stock_count INT NOT NULL COMMENT '库存数量',
    material_image VARCHAR(255) NOT NULL COMMENT '资料图片'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教辅资料表';

-- 教辅资料借阅记录表
DROP TABLE IF EXISTS tb_material_borrow;
CREATE TABLE tb_material_borrow (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '借阅记录id',
    material_id INT NOT NULL COMMENT '资料id',
    borrower VARCHAR(50) NOT NULL COMMENT '借阅人姓名',
    borrow_date DATE NOT NULL COMMENT '借阅日期'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='教辅资料借阅记录表';

-- 初始化测试数据
INSERT INTO tb_teaching_material (material_name, material_subject, stock_count, material_image) VALUES
('高等数学（第七版）', '数学', 15, '/covers/math.svg'),
('大学英语精读4', '英语', 20, '/covers/english.svg'),
('Java核心技术卷I', '计算机', 10, '/covers/java.svg'),
('Spring Cloud微服务实战', '计算机', 8, '/covers/spring.svg'),
('数据结构与算法分析', '计算机', 12, '/covers/algo.svg');
