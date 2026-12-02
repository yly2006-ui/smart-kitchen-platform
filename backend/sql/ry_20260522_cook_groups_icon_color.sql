-- cook_groups: replace avatar_media_id with icon + color
-- 2026-05-22
-- NOTE: 需先手动执行 alter table cook_groups drop foreign key cook_fk_groups_avatar;
--       如果外键已删除则忽略

alter table cook_groups
    add column icon  varchar(64) default null comment '群头像图标（emoji）' after name,
    add column color varchar(32) default null comment '群头像背景色（hex）' after icon;

-- 迁移现有数据：默认用菜谱分类的第一个图标
update cook_groups g
    join (select icon, color from cook_categories where deleted_at is null order by sort_no limit 1) c
    set g.icon = c.icon, g.color = c.color
where g.icon is null;

-- 删除旧字段及外键
alter table cook_groups drop foreign key if exists cook_fk_groups_avatar;
alter table cook_groups drop column avatar_media_id;
