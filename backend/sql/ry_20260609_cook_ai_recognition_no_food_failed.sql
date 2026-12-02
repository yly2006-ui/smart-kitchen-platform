-- 历史无食物识图结果应计入失败日志
UPDATE cook_ai_image_recognition_logs
SET status = 'failed',
    updated_at = CURRENT_TIMESTAMP
WHERE TRIM(recognized_name) = '无食物'
  AND status <> 'failed';
