USE home_school_platform;

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
    recipient_user_id BIGINT UNSIGNED NOT NULL COMMENT '接收用户',
    type VARCHAR(50) NOT NULL COMMENT '通知类型',
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content VARCHAR(1000) NOT NULL COMMENT '内容',
    related_type VARCHAR(30) NULL COMMENT '关联业务类型',
    related_id BIGINT UNSIGNED NULL COMMENT '关联业务ID',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读',
    read_at DATETIME(3) NULL COMMENT '阅读时间',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    PRIMARY KEY (id),
    KEY idx_notification_recipient_read_time
        (recipient_user_id, is_read, created_at),
    KEY idx_notification_related (related_type, related_id),
    CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_user_id)
        REFERENCES sys_user (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci
  COMMENT='站内通知';

