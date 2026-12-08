-- 学院招聘管理系统 数据库表结构（MySQL 8.0）
-- 数据库由 JDBC 连接串 createDatabaseIfNotExist=true 自动创建

-- ============ 用户账号表 ============
CREATE TABLE IF NOT EXISTS `user` (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
  username VARCHAR(50) NOT NULL COMMENT '登录名',
  password VARCHAR(255) NOT NULL COMMENT '密码哈希',
  role VARCHAR(20) NOT NULL COMMENT 'jobseeker/enterprise/admin',
  name VARCHAR(50) NULL COMMENT '姓名/联系人',
  email VARCHAR(100) NULL COMMENT '邮箱',
  phone VARCHAR(20) NULL COMMENT '电话',
  status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT 'active/disabled',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted_at DATETIME NULL COMMENT '逻辑删除时间',
  UNIQUE KEY uk_user_username (username),
  KEY idx_user_role (role),
  CONSTRAINT ck_user_role CHECK (role IN ('jobseeker','enterprise','admin')),
  CONSTRAINT ck_user_status CHECK (status IN ('active','disabled'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户账号表';

-- ============ 求职者在线简历表 ============
CREATE TABLE IF NOT EXISTS jobseeker_profile (
  user_id BIGINT PRIMARY KEY COMMENT '用户ID',
  real_name VARCHAR(50) NULL COMMENT '真实姓名（冗余 user.name）',
  gender VARCHAR(10) NULL COMMENT '性别',
  birth_date DATE NULL COMMENT '出生日期',
  phone VARCHAR(20) NULL COMMENT '联系电话（冗余 user.phone）',
  email VARCHAR(100) NULL COMMENT '联系邮箱（冗余 user.email）',
  current_city VARCHAR(50) NULL COMMENT '现居城市',
  education_level VARCHAR(50) NULL COMMENT '最高学历',
  school VARCHAR(100) NULL COMMENT '最高学历毕业院校',
  major VARCHAR(100) NULL COMMENT '专业',
  graduation_year VARCHAR(10) NULL COMMENT '毕业年份',
  work_years INT DEFAULT 0 COMMENT '工作年限',
  current_status VARCHAR(20) DEFAULT 'seeking' COMMENT 'seeking/employed/student/not_looking',
  intention_job VARCHAR(100) NULL COMMENT '意向岗位',
  intention_city VARCHAR(50) NULL COMMENT '意向城市',
  intention_salary VARCHAR(50) NULL COMMENT '意向薪资',
  education_json JSON NULL COMMENT '教育经历（多条）',
  work_experiences_json JSON NULL COMMENT '工作经历（多条）',
  projects_json JSON NULL COMMENT '项目经历（多条）',
  skills VARCHAR(500) NULL COMMENT '技能特长',
  self_evaluation TEXT NULL COMMENT '自我评价',
  completion_rate INT DEFAULT 0 COMMENT '简历完整度（0-100）',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  CONSTRAINT ck_jobseeker_work_years CHECK (work_years >= 0),
  CONSTRAINT ck_jobseeker_current_status CHECK (current_status IN ('seeking','employed','student','not_looking')),
  CONSTRAINT ck_jobseeker_completion CHECK (completion_rate BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求职者在线简历表';

-- ============ 企业档案表 ============
CREATE TABLE IF NOT EXISTS company_profile (
  user_id BIGINT PRIMARY KEY COMMENT '用户ID',
  company_name VARCHAR(200) NULL COMMENT '企业名称',
  credit_code VARCHAR(100) NULL COMMENT '统一社会信用代码',
  industry VARCHAR(100) NULL COMMENT '所属行业',
  `scale` VARCHAR(50) NULL COMMENT '企业规模',
  address VARCHAR(200) NULL COMMENT '企业地址',
  contact VARCHAR(50) NULL COMMENT '联系人',
  contact_phone VARCHAR(20) NULL COMMENT '联系人电话',
  intro TEXT NULL COMMENT '企业简介',
  verified VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  verify_remark VARCHAR(500) NULL COMMENT '审核备注/驳回原因',
  verified_at DATETIME NULL COMMENT '审核时间',
  verified_by BIGINT NULL COMMENT '审核人ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  CONSTRAINT ck_company_verified CHECK (verified IN ('pending','approved','rejected'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业档案表';

-- ============ 招聘职位表 ============
CREATE TABLE IF NOT EXISTS job (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '职位ID',
  company_id BIGINT NOT NULL COMMENT '企业用户ID',
  company_name VARCHAR(200) NULL COMMENT '企业名称快照',
  title VARCHAR(200) NOT NULL COMMENT '职位名称',
  category VARCHAR(100) NULL COMMENT '职位类别',
  salary_min INT NULL COMMENT '薪资下限（元/月）',
  salary_max INT NULL COMMENT '薪资上限（元/月）',
  salary_text VARCHAR(50) NULL COMMENT '薪资展示文本',
  location VARCHAR(100) NULL COMMENT '工作地点',
  education VARCHAR(50) NULL COMMENT '学历要求',
  experience VARCHAR(50) NULL COMMENT '经验要求',
  headcount INT UNSIGNED NOT NULL DEFAULT 1 COMMENT '招聘人数',
  responsibilities TEXT NULL COMMENT '岗位职责',
  requirements TEXT NULL COMMENT '任职要求',
  status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'draft/pending/published/unpublished/rejected',
  reject_reason VARCHAR(500) NULL COMMENT '审核驳回原因',
  published_at DATETIME NULL COMMENT '发布时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted_at DATETIME NULL COMMENT '逻辑删除时间',
  KEY idx_job_company (company_id),
  KEY idx_job_status (status),
  CONSTRAINT ck_job_headcount CHECK (headcount > 0),
  CONSTRAINT ck_job_status CHECK (status IN ('draft','pending','published','unpublished','rejected'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='招聘职位表';

-- ============ 投递记录表 ============
CREATE TABLE IF NOT EXISTS application (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '投递ID',
  job_id BIGINT NOT NULL COMMENT '职位ID',
  job_title VARCHAR(200) NULL COMMENT '职位名称快照',
  company_id BIGINT NOT NULL COMMENT '企业ID',
  company_name VARCHAR(200) NULL COMMENT '企业名称快照',
  jobseeker_id BIGINT NOT NULL COMMENT '求职者ID',
  jobseeker_name VARCHAR(50) NULL COMMENT '求职者姓名快照',
  jobseeker_major VARCHAR(100) NULL COMMENT '求职者专业快照',
  resume_snapshot JSON NULL COMMENT '投递时刻的简历快照',
  status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/viewed/shortlisted/interview/hired/rejected',
  reject_reason VARCHAR(500) NULL COMMENT '淘汰/未录用原因',
  viewed_at DATETIME NULL COMMENT '企业首次查看时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '投递时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted_at DATETIME NULL COMMENT '逻辑删除时间',
  KEY idx_application_job (job_id),
  KEY idx_application_company (company_id),
  KEY idx_application_jobseeker (jobseeker_id),
  CONSTRAINT ck_application_status CHECK (status IN ('pending','viewed','shortlisted','interview','hired','rejected'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递记录表';

-- ============ 投递状态流转日志 ============
CREATE TABLE IF NOT EXISTS application_status_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
  application_id BIGINT NOT NULL COMMENT '投递ID',
  from_status VARCHAR(20) NULL COMMENT '原状态（首次为 NULL）',
  to_status VARCHAR(20) NOT NULL COMMENT '新状态',
  operator_id BIGINT NULL COMMENT '操作人ID',
  operator_role VARCHAR(20) NULL COMMENT 'jobseeker/enterprise/admin',
  remark VARCHAR(500) NULL COMMENT '备注/淘汰原因',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '流转时间',
  KEY idx_asl_application (application_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递状态流转日志';

-- ============ 面试安排表 ============
CREATE TABLE IF NOT EXISTS interview (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '面试ID',
  application_id BIGINT NOT NULL COMMENT '投递ID',
  interview_time DATETIME NULL COMMENT '面试时间',
  `type` VARCHAR(20) NULL COMMENT 'online/offline',
  address VARCHAR(200) NULL COMMENT '面试地址/链接',
  `round` VARCHAR(50) NOT NULL COMMENT '面试轮次',
  interviewer VARCHAR(100) NULL COMMENT '面试官',
  status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/confirmed/declined',
  feedback TEXT NULL COMMENT '面试反馈',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_interview_application (application_id),
  CONSTRAINT ck_interview_type CHECK (`type` IS NULL OR `type` IN ('online','offline')),
  CONSTRAINT ck_interview_status CHECK (status IN ('pending','confirmed','declined'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试安排表';

-- ============ Offer 记录表 ============
CREATE TABLE IF NOT EXISTS offer (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'Offer ID',
  application_id BIGINT NOT NULL COMMENT '投递ID',
  salary VARCHAR(50) NULL COMMENT 'Offer薪资',
  description TEXT NULL COMMENT 'Offer描述',
  entry_date DATE NULL COMMENT '预计入职日期',
  expire_at DATETIME NULL COMMENT 'Offer有效期至',
  status VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending/accepted/declined',
  respond_at DATETIME NULL COMMENT '求职者回应时间',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_offer_application (application_id),
  CONSTRAINT ck_offer_status CHECK (status IN ('pending','accepted','declined'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer 记录表';

-- ============ 公告表 ============
CREATE TABLE IF NOT EXISTS announcement (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
  title VARCHAR(200) NOT NULL COMMENT '公告标题',
  content TEXT NULL COMMENT '公告内容',
  publisher_id BIGINT NULL COMMENT '发布人ID',
  status VARCHAR(20) NOT NULL DEFAULT 'published' COMMENT 'draft/published/offline',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted_at DATETIME NULL COMMENT '逻辑删除时间',
  CONSTRAINT ck_announcement_status CHECK (status IN ('draft','published','offline'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============ 数据字典表 ============
CREATE TABLE IF NOT EXISTS dict (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '字典ID',
  dict_type VARCHAR(50) NOT NULL COMMENT 'industry/city/job_category/education/experience/scale',
  dict_code VARCHAR(50) NOT NULL COMMENT '字典编码',
  dict_label VARCHAR(100) NOT NULL COMMENT '字典显示名',
  sort INT NOT NULL DEFAULT 0 COMMENT '排序',
  status VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT 'active/disabled',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据字典表';

-- ============ 职位收藏表 ============
CREATE TABLE IF NOT EXISTS favorite (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '收藏ID',
  jobseeker_id BIGINT NOT NULL COMMENT '求职者ID',
  job_id BIGINT NOT NULL COMMENT '职位ID',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UNIQUE KEY uk_favorite (jobseeker_id, job_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位收藏表';

-- ============ 站内通知表 ============
CREATE TABLE IF NOT EXISTS notification (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '通知ID',
  user_id BIGINT NOT NULL COMMENT '接收人ID',
  `type` VARCHAR(50) NOT NULL COMMENT 'interview/offer/system/application',
  title VARCHAR(200) NOT NULL COMMENT '标题',
  content TEXT NULL COMMENT '内容',
  biz_type VARCHAR(50) NULL COMMENT '关联业务类型',
  biz_id BIGINT NULL COMMENT '关联业务ID',
  read_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  KEY idx_notification_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内通知表';

-- ============ 简历表（一名求职者可有多份简历） ============
CREATE TABLE IF NOT EXISTS resume (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '简历ID',
  jobseeker_id BIGINT NOT NULL COMMENT '求职者用户ID',
  name VARCHAR(100) NULL COMMENT '简历名称',
  public_flag TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否公开 1公开/0私有',
  default_flag TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否默认简历 1默认/0否',
  real_name VARCHAR(50) NULL COMMENT '真实姓名',
  gender VARCHAR(10) NULL COMMENT '性别',
  phone VARCHAR(20) NULL COMMENT '联系电话',
  email VARCHAR(100) NULL COMMENT '联系邮箱',
  current_city VARCHAR(50) NULL COMMENT '现居城市',
  education_level VARCHAR(50) NULL COMMENT '最高学历',
  school VARCHAR(100) NULL COMMENT '毕业院校',
  major VARCHAR(100) NULL COMMENT '专业',
  graduation_year VARCHAR(10) NULL COMMENT '毕业年份',
  work_years INT DEFAULT 0 COMMENT '工作年限',
  intention_job VARCHAR(100) NULL COMMENT '意向岗位',
  intention_city VARCHAR(50) NULL COMMENT '意向城市',
  intention_salary VARCHAR(50) NULL COMMENT '意向薪资',
  education_json JSON NULL COMMENT '教育经历（多条）',
  work_experiences_json JSON NULL COMMENT '工作经历（多条）',
  projects_json JSON NULL COMMENT '项目经历（多条）',
  skills VARCHAR(500) NULL COMMENT '技能特长',
  self_evaluation TEXT NULL COMMENT '自我评价',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  KEY idx_resume_jobseeker (jobseeker_id),
  CONSTRAINT ck_resume_work_years CHECK (work_years >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- ============ 操作审计日志 ============
CREATE TABLE IF NOT EXISTS operation_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
  operator_id BIGINT NULL COMMENT '操作人ID',
  operator_role VARCHAR(20) NULL COMMENT 'jobseeker/enterprise/admin',
  module VARCHAR(50) NOT NULL COMMENT 'user/job/application/company',
  action VARCHAR(50) NOT NULL COMMENT 'create/update/delete/audit',
  target_id BIGINT NULL COMMENT '目标对象ID',
  detail TEXT NULL COMMENT '详情/变更前后JSON',
  ip VARCHAR(50) NULL COMMENT '操作IP',
  created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志';
