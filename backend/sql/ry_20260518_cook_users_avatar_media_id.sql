ALTER TABLE cook_users
  ADD COLUMN avatar_media_id bigint(20) DEFAULT NULL COMMENT '头像媒体文件ID' AFTER avatar_url;
