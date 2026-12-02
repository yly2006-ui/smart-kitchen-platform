ALTER TABLE cook_posts CHANGE COLUMN topic_codes_json topics_json VARCHAR(2000) NOT NULL DEFAULT '' COMMENT '话题标签中文名列表(JSON数组)';
