-- 重建所有动态的 comment_count：统计未删除的评论（含回复）
UPDATE cook_posts p
SET p.comment_count = (
    SELECT COUNT(*)
    FROM cook_comments c
    WHERE c.target_type = 'post'
      AND c.target_id = p.id
      AND c.deleted_at IS NULL
);

-- 重建所有菜谱的 comment_count
UPDATE cook_recipes r
SET r.comment_count = (
    SELECT COUNT(*)
    FROM cook_comments c
    WHERE c.target_type = 'recipe'
      AND c.target_id = r.id
      AND c.deleted_at IS NULL
);
