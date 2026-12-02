-- 统一解散逻辑：旧数据 deleted_at 有值的群组转用 status='dissolved'，清除 deleted_at
-- 之前解散/删除群组部分走了 deleted_at，部分走了 status，现统一为 status 驱动

update cook_groups
set status = 'dissolved',
    deleted_at = null,
    updated_at = current_timestamp
where deleted_at is not null
  and status != 'dissolved';
