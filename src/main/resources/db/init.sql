CREATE DATABASE IF NOT EXISTS pet_hospital DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE pet_hospital;

CREATE TABLE IF NOT EXISTS department (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '科室名称',
    description VARCHAR(500) COMMENT '科室描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='科室表';

CREATE TABLE IF NOT EXISTS user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(255) NOT NULL COMMENT '密码',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) COMMENT '电话',
    email VARCHAR(100) COMMENT '邮箱',
    role VARCHAR(20) DEFAULT 'USER' COMMENT '角色: ADMIN-管理员, DOCTOR-医生, NURSE-护士, PHARMACIST-药师, USER-普通用户',
    department_id BIGINT COMMENT '所属科室ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-启用, 0-禁用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS pet_owner (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL COMMENT '主人姓名',
    gender VARCHAR(10) COMMENT '性别',
    phone VARCHAR(20) NOT NULL COMMENT '联系电话',
    email VARCHAR(100) COMMENT '邮箱',
    address VARCHAR(255) COMMENT '地址',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物主人表';

CREATE TABLE IF NOT EXISTS pet (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL COMMENT '主人ID',
    name VARCHAR(50) NOT NULL COMMENT '宠物名称',
    species VARCHAR(50) COMMENT '物种: DOG-狗, CAT-猫, BIRD-鸟, OTHER-其他',
    breed VARCHAR(100) COMMENT '品种',
    gender VARCHAR(10) COMMENT '性别',
    birth_date DATE COMMENT '出生日期',
    weight DECIMAL(10,2) COMMENT '体重(kg)',
    color VARCHAR(50) COMMENT '毛色',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-已注销',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES pet_owner(id) ON DELETE CASCADE,
    INDEX idx_pet_owner_id (owner_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宠物表';

CREATE TABLE IF NOT EXISTS appointment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL COMMENT '宠物ID',
    owner_id BIGINT NOT NULL COMMENT '主人ID',
    department_id BIGINT NOT NULL COMMENT '科室ID',
    doctor_id BIGINT COMMENT '预约医生ID',
    appointment_date DATE NOT NULL COMMENT '预约日期',
    appointment_time TIME NOT NULL COMMENT '预约时间',
    appointment_type VARCHAR(50) COMMENT '预约类型: ROUTINE-常规检查, EMERGENCY-急诊, FOLLOW_UP-复诊, VACCINATION-疫苗接种',
    symptoms TEXT COMMENT '症状描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待确认, 2-已确认, 3-进行中, 4-已完成, 5-已取消',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pet(id) ON DELETE CASCADE,
    FOREIGN KEY (owner_id) REFERENCES pet_owner(id) ON DELETE CASCADE,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES user(id) ON DELETE SET NULL,
    INDEX idx_appointment_pet_id (pet_id),
    INDEX idx_appointment_owner_id (owner_id),
    INDEX idx_appointment_doctor_id (doctor_id),
    INDEX idx_appointment_date (appointment_date),
    INDEX idx_appointment_status (status),
    INDEX idx_appointment_doctor_date (doctor_id, appointment_date),
    INDEX idx_appointment_date_status (appointment_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

CREATE TABLE IF NOT EXISTS medical_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pet_id BIGINT NOT NULL COMMENT '宠物ID',
    owner_id BIGINT NOT NULL COMMENT '主人ID',
    appointment_id BIGINT COMMENT '预约ID',
    doctor_id BIGINT NOT NULL COMMENT '接诊医生ID',
    visit_date DATE NOT NULL COMMENT '就诊日期',
    chief_complaint TEXT COMMENT '主诉',
    present_illness TEXT COMMENT '现病史',
    past_history TEXT COMMENT '既往病史',
    physical_examination TEXT COMMENT '体格检查',
    auxiliary_examination TEXT COMMENT '辅助检查',
    diagnosis TEXT COMMENT '诊断结果',
    treatment_plan TEXT COMMENT '治疗方案',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-治疗中, 2-已完成, 3-已出院',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (pet_id) REFERENCES pet(id) ON DELETE CASCADE,
    FOREIGN KEY (owner_id) REFERENCES pet_owner(id) ON DELETE CASCADE,
    FOREIGN KEY (appointment_id) REFERENCES appointment(id) ON DELETE SET NULL,
    FOREIGN KEY (doctor_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_medical_record_pet_id (pet_id),
    INDEX idx_medical_record_owner_id (owner_id),
    INDEX idx_medical_record_doctor_id (doctor_id),
    INDEX idx_medical_record_visit_date (visit_date),
    INDEX idx_medical_record_status (status),
    INDEX idx_medical_record_pet_date (pet_id, visit_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='病历表';

CREATE TABLE IF NOT EXISTS drug (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '药品名称',
    code VARCHAR(50) COMMENT '药品编码',
    category VARCHAR(50) COMMENT '药品分类',
    specification VARCHAR(100) COMMENT '规格',
    unit VARCHAR(20) COMMENT '单位',
    manufacturer VARCHAR(100) COMMENT '生产厂家',
    purchase_price DECIMAL(10,2) COMMENT '进货价',
    sale_price DECIMAL(10,2) COMMENT '售价',
    stock_quantity INT DEFAULT 0 COMMENT '库存数量',
    min_stock INT DEFAULT 10 COMMENT '最低库存',
    expiry_date DATE COMMENT '有效期',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 0-停用',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_drug_category (category),
    INDEX idx_drug_status (status),
    INDEX idx_drug_code (code),
    INDEX idx_drug_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='药品表';

CREATE TABLE IF NOT EXISTS prescription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id BIGINT NOT NULL COMMENT '病历ID',
    doctor_id BIGINT NOT NULL COMMENT '开方医生ID',
    prescription_date DATE NOT NULL COMMENT '开方日期',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待审核, 2-已审核, 3-已发药',
    total_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '总金额',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (medical_record_id) REFERENCES medical_record(id) ON DELETE CASCADE,
    FOREIGN KEY (doctor_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_prescription_medical_record_id (medical_record_id),
    INDEX idx_prescription_doctor_id (doctor_id),
    INDEX idx_prescription_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方表';

CREATE TABLE IF NOT EXISTS prescription_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    prescription_id BIGINT NOT NULL COMMENT '处方ID',
    drug_id BIGINT NOT NULL COMMENT '药品ID',
    quantity INT NOT NULL COMMENT '数量',
    dosage VARCHAR(100) COMMENT '用法用量',
    unit_price DECIMAL(10,2) COMMENT '单价',
    subtotal DECIMAL(10,2) COMMENT '小计',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (prescription_id) REFERENCES prescription(id) ON DELETE CASCADE,
    FOREIGN KEY (drug_id) REFERENCES drug(id) ON DELETE CASCADE,
    INDEX idx_prescription_item_prescription_id (prescription_id),
    INDEX idx_prescription_item_drug_id (drug_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方明细表';

CREATE TABLE IF NOT EXISTS treatment_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id BIGINT NOT NULL COMMENT '病历ID',
    treatment_date DATE NOT NULL COMMENT '治疗日期',
    treatment_type VARCHAR(50) COMMENT '治疗类型: INJECTION-注射, INFUSION-输液, SURGERY-手术, NURSING-护理, OTHER-其他',
    treatment_content TEXT COMMENT '治疗内容',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    remark VARCHAR(500) COMMENT '备注',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待执行, 2-进行中, 3-已完成',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (medical_record_id) REFERENCES medical_record(id) ON DELETE CASCADE,
    FOREIGN KEY (operator_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_treatment_record_medical_record_id (medical_record_id),
    INDEX idx_treatment_record_operator_id (operator_id),
    INDEX idx_treatment_record_status (status),
    INDEX idx_treatment_record_date (treatment_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='治疗记录表';

CREATE TABLE IF NOT EXISTS follow_up (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medical_record_id BIGINT NOT NULL COMMENT '病历ID',
    plan_date DATE NOT NULL COMMENT '计划随访日期',
    actual_date DATE COMMENT '实际随访日期',
    follow_up_type VARCHAR(50) COMMENT '随访类型: PHONE-电话, WECHAT-微信, VISIT-上门',
    content TEXT COMMENT '随访内容',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    result VARCHAR(500) COMMENT '随访结果',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待随访, 2-已完成, 3-已取消',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (medical_record_id) REFERENCES medical_record(id) ON DELETE CASCADE,
    FOREIGN KEY (operator_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_follow_up_medical_record_id (medical_record_id),
    INDEX idx_follow_up_operator_id (operator_id),
    INDEX idx_follow_up_status (status),
    INDEX idx_follow_up_plan_date (plan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='随访表';

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT COMMENT '接收用户ID',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content TEXT COMMENT '通知内容',
    type VARCHAR(50) COMMENT '通知类型: APPOINTMENT-预约, FOLLOW_UP-随访, INVENTORY-库存, APPROVAL-审批, MAINTENANCE-设备维护',
    is_read TINYINT(1) DEFAULT 0 COMMENT '是否已读',
    related_id BIGINT COMMENT '关联ID',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_notification_user_id (user_id),
    INDEX idx_notification_user_read (user_id, is_read),
    INDEX idx_notification_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知表';

CREATE TABLE IF NOT EXISTS budget (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    department_id BIGINT NOT NULL COMMENT '科室ID',
    year INT NOT NULL COMMENT '年份',
    month INT COMMENT '月份(为空表示年度预算)',
    budget_type VARCHAR(50) NOT NULL COMMENT '预算类型: TREATMENT-诊疗预算, DRUG-药品采购预算',
    budget_amount DECIMAL(12,2) NOT NULL COMMENT '预算金额',
    used_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '已使用金额',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-有效, 0-已过期',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES department(id) ON DELETE CASCADE,
    INDEX idx_budget_department_id (department_id),
    INDEX idx_budget_year_month (year, month),
    INDEX idx_budget_type (budget_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预算表';

CREATE TABLE IF NOT EXISTS approval (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    approval_type VARCHAR(50) NOT NULL COMMENT '审批类型: BUDGET-预算超支审批, PURCHASE-采购审批, OTHER-其他',
    related_id BIGINT NOT NULL COMMENT '关联业务ID',
    title VARCHAR(200) NOT NULL COMMENT '审批标题',
    reason TEXT COMMENT '申请原因',
    applicant_id BIGINT NOT NULL COMMENT '申请人ID',
    current_approver_id BIGINT COMMENT '当前审批人ID',
    approval_level INT DEFAULT 1 COMMENT '审批层级',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待审批, 2-已通过, 3-已拒绝',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (applicant_id) REFERENCES user(id) ON DELETE CASCADE,
    FOREIGN KEY (current_approver_id) REFERENCES user(id) ON DELETE SET NULL,
    INDEX idx_approval_applicant_id (applicant_id),
    INDEX idx_approval_current_approver_id (current_approver_id),
    INDEX idx_approval_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批表';

CREATE TABLE IF NOT EXISTS approval_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    approval_id BIGINT NOT NULL COMMENT '审批ID',
    approver_id BIGINT NOT NULL COMMENT '审批人ID',
    approval_level INT NOT NULL COMMENT '审批层级',
    opinion TEXT COMMENT '审批意见',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待审批, 2-已通过, 3-已拒绝',
    approval_time DATETIME COMMENT '审批时间',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (approval_id) REFERENCES approval(id) ON DELETE CASCADE,
    FOREIGN KEY (approver_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_approval_record_approval_id (approval_id),
    INDEX idx_approval_record_approver_id (approver_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

CREATE TABLE IF NOT EXISTS medical_device (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT '设备名称',
    code VARCHAR(50) COMMENT '设备编码',
    category VARCHAR(50) COMMENT '设备分类: DIAGNOSTIC-诊疗仪, DETECTOR-检测仪, TREATMENT-治疗设备, OTHER-其他',
    specification VARCHAR(100) COMMENT '规格型号',
    manufacturer VARCHAR(100) COMMENT '生产厂家',
    purchase_date DATE COMMENT '购买日期',
    purchase_price DECIMAL(12,2) COMMENT '购买价格',
    use_years INT COMMENT '使用年限',
    location VARCHAR(100) COMMENT '存放位置',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-正常, 2-维护中, 3-故障, 4-报废',
    last_maintenance_date DATE COMMENT '上次维护日期',
    next_maintenance_date DATE COMMENT '下次维护日期',
    maintenance_cycle INT DEFAULT 30 COMMENT '维护周期(天)',
    maintenance_count INT DEFAULT 0 COMMENT '维护次数',
    repair_count INT DEFAULT 0 COMMENT '维修次数',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_medical_device_category (category),
    INDEX idx_medical_device_status (status),
    INDEX idx_medical_device_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='医疗设备表';

CREATE TABLE IF NOT EXISTS device_maintenance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    device_id BIGINT NOT NULL COMMENT '设备ID',
    maintenance_type VARCHAR(50) COMMENT '维护类型: INSPECTION-巡检, MAINTENANCE-保养, REPAIR-维修',
    plan_date DATE NOT NULL COMMENT '计划日期',
    actual_date DATE COMMENT '实际日期',
    content TEXT COMMENT '维护内容',
    operator_id BIGINT COMMENT '操作人ID',
    result VARCHAR(500) COMMENT '维护结果',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待执行, 2-进行中, 3-已完成',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (device_id) REFERENCES medical_device(id) ON DELETE CASCADE,
    FOREIGN KEY (operator_id) REFERENCES user(id) ON DELETE SET NULL,
    INDEX idx_device_maintenance_device_id (device_id),
    INDEX idx_device_maintenance_operator_id (operator_id),
    INDEX idx_device_maintenance_status (status),
    INDEX idx_device_maintenance_plan_date (plan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备维护记录表';

CREATE TABLE IF NOT EXISTS inventory_check (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_type VARCHAR(50) NOT NULL COMMENT '盘点类型: DRUG-药品盘点, DEVICE-设备盘点',
    check_date DATE NOT NULL COMMENT '盘点日期',
    operator_id BIGINT NOT NULL COMMENT '操作人ID',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-进行中, 2-已完成',
    total_count INT DEFAULT 0 COMMENT '盘点总数',
    match_count INT DEFAULT 0 COMMENT '账实相符数量',
    mismatch_count INT DEFAULT 0 COMMENT '账实不符数量',
    remark VARCHAR(1000) COMMENT '差异说明',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (operator_id) REFERENCES user(id) ON DELETE CASCADE,
    INDEX idx_inventory_check_operator_id (operator_id),
    INDEX idx_inventory_check_date (check_date),
    INDEX idx_inventory_check_type (check_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点记录表';

CREATE TABLE IF NOT EXISTS inventory_check_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    check_id BIGINT NOT NULL COMMENT '盘点ID',
    item_type VARCHAR(50) NOT NULL COMMENT '物品类型: DRUG-药品, DEVICE-设备',
    item_id BIGINT NOT NULL COMMENT '物品ID',
    item_name VARCHAR(100) COMMENT '物品名称',
    book_quantity INT COMMENT '账面数量',
    actual_quantity INT COMMENT '实际数量',
    difference INT COMMENT '差异数量',
    difference_type VARCHAR(50) COMMENT '差异类型: MATCH-相符, SURPLUS-盘盈, SHORTAGE-盘亏',
    remark VARCHAR(500) COMMENT '备注',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (check_id) REFERENCES inventory_check(id) ON DELETE CASCADE,
    INDEX idx_inventory_check_item_check_id (check_id),
    INDEX idx_inventory_check_item_item (item_type, item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点明细表';

INSERT INTO department (name, description, status) VALUES 
('内科', '负责宠物内科疾病的诊断和治疗', 1),
('外科', '负责宠物外科手术和创伤处理', 1),
('皮肤科', '负责宠物皮肤疾病的诊断和治疗', 1),
('眼科', '负责宠物眼科疾病的诊断和治疗', 1),
('牙科', '负责宠物牙科疾病的诊断和治疗', 1),
('药房', '负责药品的管理和发放', 1),
('检验科', '负责宠物的检验和检测', 1);

INSERT INTO user (username, password, name, gender, phone, email, role, department_id, status) VALUES 
('admin', '$2a$10$Eq/v3IQlBZgF02UJg83T0eQJg83T0eQJg83T0eQJg83T0eQJg83', '系统管理员', 'MALE', '13800138000', 'admin@pethospital.com', 'ADMIN', NULL, 1),
('doctor1', '$2a$10$Eq/v3IQlBZgF02UJg83T0eQJg83T0eQJg83T0eQJg83T0eQJg83', '张医生', 'MALE', '13800138001', 'doctor1@pethospital.com', 'DOCTOR', 1, 1),
('doctor2', '$2a$10$Eq/v3IQlBZgF02UJg83T0eQJg83T0eQJg83T0eQJg83T0eQJg83', '李医生', 'FEMALE', '13800138002', 'doctor2@pethospital.com', 'DOCTOR', 2, 1),
('nurse1', '$2a$10$Eq/v3IQlBZgF02UJg83T0eQJg83T0eQJg83T0eQJg83T0eQJg83', '王护士', 'FEMALE', '13800138003', 'nurse1@pethospital.com', 'NURSE', 1, 1),
('pharmacist1', '$2a$10$Eq/v3IQlBZgF02UJg83T0eQJg83T0eQJg83T0eQJg83T0eQJg83', '赵药师', 'MALE', '13800138004', 'pharmacist1@pethospital.com', 'PHARMACIST', 6, 1);

INSERT INTO drug (name, code, category, specification, unit, manufacturer, purchase_price, sale_price, stock_quantity, min_stock, status) VALUES 
('阿莫西林胶囊', 'DRG001', '抗生素', '0.25g*24粒', '盒', '某制药厂', 15.50, 25.00, 100, 20, 1),
('头孢氨苄片', 'DRG002', '抗生素', '0.125g*12片', '盒', '某制药厂', 12.00, 20.00, 80, 20, 1),
('红霉素软膏', 'DRG003', '外用药', '10g/支', '支', '某制药厂', 5.00, 10.00, 150, 30, 1),
('宠物专用感冒药', 'DRG004', '感冒药', '10ml*10袋', '盒', '某宠物药品厂', 25.00, 45.00, 50, 15, 1),
('宠物驱虫药', 'DRG005', '驱虫药', '6片/盒', '盒', '某宠物药品厂', 30.00, 55.00, 30, 10, 1);

INSERT INTO medical_device (name, code, category, specification, manufacturer, purchase_date, purchase_price, use_years, location, status, maintenance_cycle) VALUES 
('宠物专用X光机', 'DEV001', 'DETECTOR', 'DX-100', '某医疗设备公司', '2023-01-15', 50000.00, 10, '检验科', 1, 30),
('宠物血常规检测仪', 'DEV002', 'DETECTOR', 'BC-100', '某医疗设备公司', '2023-02-20', 30000.00, 8, '检验科', 1, 30),
('宠物B超仪', 'DEV003', 'DIAGNOSTIC', 'US-200', '某医疗设备公司', '2023-03-10', 80000.00, 10, '内科', 1, 30),
('手术无影灯', 'DEV004', 'TREATMENT', 'SL-500', '某医疗设备公司', '2023-04-05', 15000.00, 10, '外科', 1, 30),
('麻醉机', 'DEV005', 'TREATMENT', 'AM-300', '某医疗设备公司', '2023-05-12', 60000.00, 10, '外科', 1, 30);

INSERT INTO pet_owner (name, gender, phone, email, address) VALUES 
('张三', 'MALE', '13900139001', 'zhangsan@example.com', '北京市朝阳区'),
('李四', 'FEMALE', '13900139002', 'lisi@example.com', '北京市海淀区'),
('王五', 'MALE', '13900139003', 'wangwu@example.com', '北京市西城区');

INSERT INTO pet (owner_id, name, species, breed, gender, birth_date, weight, color, status) VALUES 
(1, '旺财', 'DOG', '金毛犬', 'MALE', '2021-05-15', 25.50, '金黄色', 1),
(1, '咪咪', 'CAT', '英国短毛猫', 'FEMALE', '2022-03-20', 4.50, '灰色', 1),
(2, '豆豆', 'DOG', '泰迪犬', 'FEMALE', '2020-08-10', 6.20, '棕色', 1),
(3, '小黑', 'DOG', '拉布拉多', 'MALE', '2019-12-01', 30.00, '黑色', 1);
