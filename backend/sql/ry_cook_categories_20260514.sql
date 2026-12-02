-- ----------------------------
-- 菜谱分类表
-- ----------------------------
drop table if exists cook_categories;
create table cook_categories (
  id              bigint(20)    not null auto_increment    comment '分类ID',
  category_code   varchar(32)   not null                   comment '分类编码',
  name            varchar(32)   not null                   comment '分类名称',
  icon            varchar(64)   default null               comment '图标(emoji)',
  color           varchar(32)   default null               comment '图标背景色',
  description     varchar(255)  default null               comment '分类描述',
  group_code      varchar(16)   not null default 'more'    comment '分组：chinese-中华菜系，scene-场景分类，more-更多分类',
  sort_no         int(4)        default 0                  comment '排序号',
  status          varchar(16)   default 'enabled'          comment '状态：enabled-启用，disabled-禁用',
  created_at      datetime      default null               comment '创建时间',
  updated_at      datetime      default null               comment '更新时间',
  deleted_at      datetime      default null               comment '删除时间（软删除）',
  primary key (id),
  unique key uk_category_code (category_code)
) engine=innodb auto_increment=1 default charset=utf8mb4 comment = '菜谱分类表';

-- ----------------------------
-- 初始化数据（24个分类）
-- ----------------------------
insert into cook_categories(category_code, name, icon, color, description, group_code, sort_no, status) values
-- 中华菜系
('sichuan',   '川菜',   '🌶️', '#fff1f0', '以麻辣鲜香著称，善用辣椒、花椒等调味料',   'chinese',  1,  'enabled'),
('cantonese', '粤菜',   '🥘', '#fff7e6', '清淡鲜美，注重食材原味，烹调方法多样',     'chinese',  2,  'enabled'),
('hunan',     '湘菜',   '🔥', '#fff2e8', '香辣浓烈，以辣椒和蒜为主要调味料',           'chinese',  3,  'enabled'),
('shandong',  '鲁菜',   '🧅', '#fff7e6', '咸鲜为主，讲究火候，善用高汤',               'chinese',  4,  'enabled'),
('jiangsu',   '苏菜',   '🦀', '#e6fffb', '刀工精细，口味平和，善用江河湖鲜',           'chinese',  5,  'enabled'),
('zhejiang',  '浙菜',   '🎋', '#f6ffed', '清新爽口，鲜美滑嫩，注重保留食材本味',       'chinese',  6,  'enabled'),
('fujian',    '闽菜',   '🫕', '#fff0f6', '鲜香偏甜，善用高汤，以海鲜为特色',           'chinese',  7,  'enabled'),
('anhui',     '徽菜',   '🏔️', '#fcffe6', '讲究火功，口味醇厚，善用当地山珍野味',       'chinese',  8,  'enabled'),
-- 场景分类
('homecook',  '家常菜', '🍳', '#f9f0ff', '日常家庭餐桌上的常见菜肴，温馨熟悉的味道',   'scene',    9,  'enabled'),
('fast',      '快手菜', '⚡', '#fff2e8', '烹饪时间短，操作简单，适合忙碌的日常',       'scene',    10, 'enabled'),
('baking',    '烘焙',   '🍞', '#f6ffed', '面包、蛋糕、甜点等西式烘焙制作教程',         'scene',    11, 'enabled'),
('lowfat',    '减脂餐', '🥗', '#e6fffb', '低卡低脂健康饮食，适合减脂塑形人群',         'scene',    12, 'enabled'),
('soup',      '汤品',   '🍲', '#fcffe6', '养生靓汤、家常汤品，滋补养生首选',           'scene',    13, 'enabled'),
('noodle',    '面食',   '🍜', '#fff7e6', '各类面条、馒头、饺子等面食制作方法',         'scene',    14, 'enabled'),
('bbq',       '烧烤',   '🥩', '#fff1f0', '炭火烧烤、铁板烧等各类烧烤美食',             'scene',    15, 'enabled'),
('seafood',   '海鲜',   '🦐', '#e6f7ff', '各种海产品烹饪，鲜美营养',                   'scene',    16, 'enabled'),
-- 更多分类
('dessert',   '甜品',   '🍰', '#fff0f6', '中式传统甜品与西式甜点制作教程',             'more',     17, 'enabled'),
('vegan',     '素食',   '🥬', '#f6ffed', '无肉料理，健康环保的素食生活方式',           'more',     18, 'enabled'),
('baby',      '宝宝辅食', '👶', '#fff0f6', '适合婴幼儿的营养辅食制作',                 'more',     19, 'enabled'),
('drink',     '饮品',   '🧋', '#f9f0ff', '茶饮、果汁、咖啡等各类饮品制作',             'more',     20, 'enabled'),
('western',   '西餐',   '🍝', '#e6f7ff', '西式正餐、简餐，牛排意面沙拉等',             'more',     21, 'enabled'),
('korean',    '韩式',   '🥘', '#fff2e8', '韩国料理，泡菜烤肉拌饭等经典韩餐',           'more',     22, 'enabled'),
('japanese',  '日料',   '🍣', '#e6fffb', '日式料理，寿司刺身拉面等精致日餐',           'more',     23, 'enabled'),
('southeast', '东南亚',  '🥥', '#fff7e6', '泰国、越南、马来西亚等东南亚风味美食',       'more',     24, 'enabled');
