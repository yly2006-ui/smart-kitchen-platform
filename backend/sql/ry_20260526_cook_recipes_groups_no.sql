-- ----------------------------
-- 菜谱/群组添加业务编号（管理端展示用，自增生成）
-- 格式: R20260001 / G20260001（前缀+年份+4位序号）
-- ----------------------------
alter table cook_recipes
    add column recipe_no varchar(16) default null comment '菜谱编号(R20260001...)' after id;

alter table cook_groups
    add column group_no varchar(16) default null comment '群组编号(G20260001...)' after id;

-- 已有数据按 id 补历史编号
update cook_recipes set recipe_no = concat('R', date_format(created_at, '%Y'), lpad(id, 4, '0')) where recipe_no is null;
update cook_groups set group_no = concat('G', date_format(created_at, '%Y'), lpad(id, 4, '0')) where group_no is null;
