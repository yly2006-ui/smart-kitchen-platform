-- =============================================================
-- 1. 添加互动数据（给新菜谱随机分散点赞/收藏）
-- =============================================================
-- 为每个新菜谱（id >= 240）随机分配 1~5 个点赞给不同用户
-- 使用 cook_users 中现有的活跃用户（70~81）
INSERT INTO cook_content_interactions (user_id, target_type, target_id, action_type, status, created_at)
SELECT
    u.id,
    'recipe',
    r.id,
    'like',
    'active',
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM cook_recipes r
CROSS JOIN (
    SELECT id FROM cook_users WHERE id BETWEEN 70 AND 81 AND deleted_at IS NULL
) u
WHERE r.id >= 240 AND r.deleted_at IS NULL AND r.publish_status='online'
-- 给每道菜 2~5 个随机点赞（通过随机条件限制）
AND (
    CASE
        WHEN r.id % 5 = 0 THEN u.id % 3 = 0      -- 20%的菜：每3个用户1个点赞
        WHEN r.id % 3 = 0 THEN u.id % 2 = 0      -- 33%的菜：每2个用户1个点赞
        ELSE u.id % 4 = 0                         -- 其余：每4个用户1个点赞
    END
);

-- 给部分菜谱加收藏（人少点）
INSERT INTO cook_content_interactions (user_id, target_type, target_id, action_type, status, created_at)
SELECT
    u.id,
    'recipe',
    r.id,
    'favorite',
    'active',
    NOW() - INTERVAL FLOOR(RAND() * 30) DAY
FROM cook_recipes r
CROSS JOIN (
    SELECT id FROM cook_users WHERE id BETWEEN 70 AND 81 AND deleted_at IS NULL
) u
WHERE r.id >= 240 AND r.deleted_at IS NULL AND r.publish_status='online'
AND r.id % 7 = u.id % 7  -- 分散，约1/7的用户收藏
LIMIT 150;

-- =============================================================
-- 2. 创建媒体资源（封面图），用 picsum.photos 外链
-- =============================================================
-- 为每个新菜谱创建封面图 media 记录（分批，一批 50 条）
-- picsum 的 seed 参数保证同一菜谱每次访问显示同一张图

INSERT INTO cook_media_assets (owner_id, biz_type, file_type, original_name, url, status, created_at, updated_at)
SELECT
    r.author_id,
    'recipe_cover',
    'image',
    CONCAT(r.recipe_no, '_cover.jpg'),
    CONCAT('https://picsum.photos/seed/recipe', r.id, '/400/300'),
    'ready',
    NOW(),
    NOW()
FROM cook_recipes r
WHERE r.id >= 240 AND r.deleted_at IS NULL AND r.publish_status='online'
AND NOT EXISTS (SELECT 1 FROM cook_recipe_versions v WHERE v.recipe_id = r.id AND v.cover_media_id IS NOT NULL LIMIT 1);

-- =============================================================
-- 3. 把封面图关联到菜谱版本表
-- =============================================================
-- 需要知道刚刚插入的 media id → recipe id 映射
-- 使用 owner_id + original_name 来匹配
UPDATE cook_recipe_versions v
JOIN cook_media_assets m ON m.owner_id = v.author_id
    AND m.original_name = CONCAT('R2026', LPAD(v.recipe_id - 240 + 400, 3, '0'), '_cover.jpg')
    AND m.biz_type = 'recipe_cover'
SET v.cover_media_id = m.id
WHERE v.cover_media_id IS NULL AND v.deleted_at IS NULL;

-- 补上 recipe_id ≥ 240 的版本记录
UPDATE cook_recipe_versions v
JOIN cook_media_assets m ON m.original_name = CONCAT('R2026', LPAD(v.recipe_id - 240 + 400, 3, '0'), '_cover.jpg')
    AND m.biz_type = 'recipe_cover'
SET v.cover_media_id = m.id
WHERE v.cover_media_id IS NULL AND v.deleted_at IS NULL AND v.recipe_id >= 240;

-- =============================================================
-- 4. 给缺少头像的用户补头像
-- =============================================================
-- 先用 picsum 头像风格
UPDATE cook_users SET avatar_url = 'https://picsum.photos/seed/avatar70/100/100' WHERE id = 70 AND (avatar_url IS NULL OR avatar_url = '');
UPDATE cook_users SET avatar_url = 'https://picsum.photos/seed/avatar72/100/100' WHERE id = 72;
UPDATE cook_users SET avatar_url = 'https://picsum.photos/seed/avatar77/100/100' WHERE id = 77;
UPDATE cook_users SET avatar_url = 'https://picsum.photos/seed/avatar78/100/100' WHERE id = 78;
UPDATE cook_users SET avatar_url = 'https://picsum.photos/seed/avatar79/100/100' WHERE id = 79;

-- =============================================================
-- 5. 修轮播图：更新现有 banner 的 media 记录，使用外链
-- =============================================================
-- 更新 banner 引用的 media 记录 url，确保图片可访问
UPDATE cook_media_assets SET url = 'https://picsum.photos/seed/banner1/800/400' WHERE id = 479;
UPDATE cook_media_assets SET url = 'https://picsum.photos/seed/banner2/800/400' WHERE id = 450;
UPDATE cook_media_assets SET url = 'https://picsum.photos/seed/banner4/800/400' WHERE id = 452;
UPDATE cook_media_assets SET url = 'https://picsum.photos/seed/banner5/800/400' WHERE id = 453;

-- =============================================================
-- 6. 重建菜谱的 like/favorite/comment 计数（基于真实互动数据）
-- =============================================================
UPDATE cook_recipes SET like_count=0, favorite_count=0, comment_count=0 WHERE deleted_at IS NULL;

UPDATE cook_recipes r
JOIN (SELECT target_id, COUNT(*) as cnt FROM cook_content_interactions WHERE target_type='recipe' AND action_type='like' AND status='active' GROUP BY target_id) i
ON r.id = i.target_id SET r.like_count = i.cnt;

UPDATE cook_recipes r
JOIN (SELECT target_id, COUNT(*) as cnt FROM cook_content_interactions WHERE target_type='recipe' AND action_type='favorite' AND status='active' GROUP BY target_id) i
ON r.id = i.target_id SET r.favorite_count = i.cnt;

UPDATE cook_recipes r
JOIN (SELECT target_id, COUNT(*) as cnt FROM cook_comments WHERE target_type='recipe' AND deleted_at IS NULL GROUP BY target_id) c
ON r.id = c.target_id SET r.comment_count = c.cnt;

-- =============================================================
-- 7. 验证结果
-- =============================================================
SELECT '=== 互动统计 ===' as info;
SELECT action_type, COUNT(*) as total FROM cook_content_interactions WHERE target_type='recipe' AND status='active' GROUP BY action_type;

SELECT '=== 有点赞的菜谱数 ===' as info;
SELECT COUNT(*) as recipes_with_likes FROM cook_recipes WHERE like_count > 0;

SELECT '=== 有封面的菜谱数 ===' as info;
SELECT COUNT(*) as recipes_with_cover FROM cook_recipe_versions WHERE cover_media_id IS NOT NULL AND deleted_at IS NULL;

SELECT '=== banner 图片 ===' as info;
SELECT b.title, m.url FROM cook_banners b JOIN cook_media_assets m ON b.image_media_id = m.id WHERE b.deleted_at IS NULL AND b.status='online';

SELECT '=== 头像 ===' as info;
SELECT id, nickname, avatar_url FROM cook_users WHERE id BETWEEN 70 AND 81 ORDER BY id;
