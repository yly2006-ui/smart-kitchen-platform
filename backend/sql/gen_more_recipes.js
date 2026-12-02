// Generate 200 published+online recipes to enrich the recommendation pool
// Run: node sql/gen_more_recipes.js > sql/ry_20260620_seed_200_recipes.sql

const recipes = [];
const versions = [];
let rid = 244;
let vid = 299;

const authors = [70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81];

const categoryDishes = {
    '川菜': ['麻婆豆腐', '宫保鸡丁', '回锅肉', '鱼香肉丝', '水煮鱼', '水煮肉片', '辣子鸡', '口水鸡', '夫妻肺片', '担担面', '酸菜鱼', '干锅花菜', '毛血旺', '香辣蟹', '泡椒凤爪', '辣子肥肠', '干煸四季豆', '重庆小面', '四川冒菜', '蒜泥白肉'],
    '粤菜': ['白切鸡', '烧鹅', '叉烧肉', '清蒸石斑鱼', '煲仔饭', '老火靓汤', '蒜蓉粉丝蒸虾', '虾饺', '肠粉', '干炒牛河', '云吞面', '蛋挞', '双皮奶', '蒸排骨', '姜葱炒蟹', '白灼菜心', '豉汁蒸鱼', '脆皮烧肉', '菠萝包', '艇仔粥'],
    '鲁菜': ['糖醋里脊', '葱烧海参', '拔丝地瓜', '油焖大虾', '木须肉', '四喜丸子', '葱爆羊肉', '酸辣白菜', '红烧茄子', '芙蓉鸡片', '酱爆肉丁', '糖醋鲤鱼', '锅塌豆腐', '葱油饼', '奶汤鲫鱼'],
    '家常菜': ['番茄炒蛋', '青椒肉丝', '酸辣土豆丝', '红烧肉', '可乐鸡翅', '糖醋排骨', '凉拌黄瓜', '蒜蓉西兰花', '蛋炒饭', '韭菜炒鸡蛋', '肉末茄子', '手撕包菜', '麻婆豆腐', '蚝油生菜', '鱼香茄子', '香菇青菜', '宫保虾球', '黄焖鸡', '土豆炖牛肉', '葱爆牛肉'],
    '快手菜': ['蒜蓉油麦菜', '煎牛排', '炒乌冬面', '扬州炒饭', '番茄鸡蛋面', '葱油拌面', '凉拌木耳', '蒸水蛋', '皮蛋豆腐', '清炒时蔬', '蒜蓉粉丝蒸扇贝', '酸汤肥牛', '孜然牛肉', '椒盐虾', '麻辣烫'],
    '烘焙': ['戚风蛋糕', '曲奇饼干', '全麦面包', '手工披萨', '葡式蛋挞', '芒果慕斯', '奶油泡芙', '马卡龙', '提拉米苏', '北海道吐司', '瑞士卷', '杯子蛋糕', '可颂面包', '核桃布朗尼', '抹茶蛋糕卷'],
    '甜品': ['红豆沙', '芒果布丁', '杨枝甘露', '双皮奶', '自制冰淇淋', '绿豆汤', '西米露', '烧仙草', '桂花糕', '红糖糍粑', '酒酿圆子', '芒果糯米饭', '椰汁西米糕', '紫薯山药糕', '冰糖雪梨'],
    '素食': ['素炒青菜', '地三鲜', '干锅土豆', '素什锦', '凉拌豆腐', '清炒芦笋', '荷塘小炒', '素馅饺子', '松仁玉米', '蒜蓉秋葵', '香煎豆腐', '素菜煲', '凉拌三丝', '素炒豆角', '南瓜小米粥'],
    '11': ['照烧鸡腿饭', '咖喱牛肉饭', '猪排饭', '牛肉盖饭', '亲子丼', '蛋包饭', '味噌拉面', '日式炒面', '章鱼小丸子'],
    'more_e4jo': ['部队锅', '韩式拌饭', '泡菜炒饭', '韩式炸鸡', '紫菜包饭', '辣炒年糕', '韩式烤肉', '大酱汤'],
    'more_f8vx': ['三文鱼刺身', '金枪鱼寿司', '天妇罗', '味噌汤', '鳗鱼饭', '日式拉面', '豚骨拉面', '抹茶冰淇淋', '大福', '铜锣烧'],
};

const difficulties = ['easy', 'medium', 'hard'];
const cookTimes = ['10分钟', '15分钟', '20分钟', '25分钟', '30分钟', '45分钟', '60分钟', '90分钟'];
const servings = ['1人份', '2人份', '3人份', '4人份', '多人份'];

let dishIndex = {};
for (const cat of Object.keys(categoryDishes)) {
    dishIndex[cat] = 0;
}

function nextTitle(cat) {
    const dishes = categoryDishes[cat] || [cat + '特色菜'];
    const title = dishes[dishIndex[cat] % dishes.length];
    dishIndex[cat]++;
    // add suffix to differentiate repeated titles
    const repeat = Math.floor(dishIndex[cat] / dishes.length);
    return repeat === 0 ? title : title + '·' + (repeat + 1);
}

function rand(min, max) { return Math.floor(Math.random() * (max - min + 1)) + min; }

const cats = Object.keys(categoryDishes);

for (let i = 0; i < 200; i++) {
    const cat = cats[i % cats.length];
    const author = authors[rand(0, authors.length - 1)];
    const title = nextTitle(cat);
    const difficulty = difficulties[rand(0, 2)];
    const cookTime = cookTimes[rand(0, cookTimes.length - 1)];
    const serving = servings[rand(0, servings.length - 1)];
    const likeCount = rand(0, 200);
    const favoriteCount = rand(0, 100);
    const commentCount = rand(0, 50);
    const intro = '美味的' + title + '，' + (difficulty === 'easy' ? '简单快手' : difficulty === 'medium' ? '家常美味' : '精心烹饪') + '，值得一试！';

    const ingredients = [
        { name: '主料', amount: '适量' },
        { name: '配料', amount: '少许' },
        { name: '调味料', amount: '适量' },
    ];

    const steps = [
        { stepNo: 1, content: '准备食材' },
        { stepNo: 2, content: '处理食材' },
        { stepNo: 3, content: '下锅烹饪' },
        { stepNo: 4, content: '调味出锅' },
    ];

    recipes.push(`INSERT INTO cook_recipes (id, recipe_no, author_id, current_version_id, category_code, review_status, publish_status, comment_count, like_count, favorite_count, created_at, updated_at) VALUES (${rid}, 'R2026${String(400 + i).padStart(3, '0')}', ${author}, ${vid}, '${cat}', 'published', 'online', ${commentCount}, ${likeCount}, ${favoriteCount}, NOW(), NOW());`);

    versions.push(`INSERT INTO cook_recipe_versions (id, recipe_id, author_id, version_no, title, intro, difficulty, cook_time, serving, ingredients_json, steps_json, status, created_at, updated_at) VALUES (${vid}, ${rid}, ${author}, 1, '${title}', '${intro}', '${difficulty}', '${cookTime}', '${serving}', '${JSON.stringify(ingredients)}', '${JSON.stringify(steps)}', 'published', NOW(), NOW());`);

    rid++;
    vid++;
}

console.log('-- Seed 200 recipes for recommendation pool');
console.log('-- Generated ' + new Date().toISOString());
console.log('');
console.log('SET NAMES utf8mb4;');
console.log('');
recipes.forEach(r => console.log(r));
console.log('');
versions.forEach(v => console.log(v));
