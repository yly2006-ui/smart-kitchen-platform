-- 添加唯一索引，防止并发下重复点赞/收藏/关注记录
-- user_id + target_id + target_type + action_type 天然唯一确定一次交互
ALTER TABLE `cook_content_interactions`
  ADD UNIQUE KEY `uk_user_target_action` (`user_id`, `target_id`, `target_type`, `action_type`);
