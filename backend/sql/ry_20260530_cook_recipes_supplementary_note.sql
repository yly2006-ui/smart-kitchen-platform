-- 菜谱版本表加补充说明字段（审核驳回时使用）
ALTER TABLE `cook_recipe_versions`
    ADD COLUMN `supplementary_note` varchar(1000) DEFAULT NULL COMMENT '补充说明（审核驳回时管理员附加说明）' AFTER `reject_reason`;
