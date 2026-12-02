"""Generate 100 recipe SQL inserts for cook_recipes + cook_recipe_versions."""
import json, random, datetime

random.seed(42)

# Start IDs
RECIPE_START = 239
VERSION_START = 297
AUTHOR_ID = 71  # 50岁小猫爱做饭

categories = {
    "川菜": [
        ("麻婆豆腐", "easy", "15分钟", "2人份", [
            {"name": "嫩豆腐", "amount": "1盒"}, {"name": "猪肉末", "amount": "100g"},
            {"name": "豆瓣酱", "amount": "1勺"}, {"name": "花椒粉", "amount": "适量"},
            {"name": "葱花", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "豆腐切小块，入沸水焯2分钟去豆腥，捞出沥干"},
            {"stepNo": 2, "content": "锅中热油，爆香蒜末姜末，加肉末炒散变色"},
            {"stepNo": 3, "content": "加豆瓣酱炒出红油，加半碗水煮开"},
            {"stepNo": 4, "content": "放入豆腐轻轻推动，中小火焖煮3分钟入味"},
            {"stepNo": 5, "content": "水淀粉勾芡，撒花椒粉和葱花出锅"}
        ], "豆腐要轻推，不要翻炒，以免碎裂"),

        ("水煮鱼", "hard", "45分钟", "3人份", [
            {"name": "草鱼片", "amount": "500g"}, {"name": "豆芽", "amount": "200g"},
            {"name": "干辣椒", "amount": "20个"}, {"name": "花椒", "amount": "2勺"},
            {"name": "豆瓣酱", "amount": "2勺"}, {"name": "料酒", "amount": "1勺"},
            {"name": "蛋清", "amount": "1个"}, {"name": "淀粉", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鱼片加料酒、蛋清、淀粉抓匀腌15分钟"},
            {"stepNo": 2, "content": "豆芽焯水铺碗底"},
            {"stepNo": 3, "content": "锅中热油，爆香豆瓣酱、姜蒜，加水烧开"},
            {"stepNo": 4, "content": "鱼片逐片下锅，变色即捞出铺在豆芽上"},
            {"stepNo": 5, "content": "另起锅热油，放干辣椒花椒炸香，浇在鱼片上"}
        ], "鱼片要腌制入味，下锅时间不能太长"),

        ("宫保鸡丁", "medium", "25分钟", "2人份", [
            {"name": "鸡胸肉", "amount": "300g"}, {"name": "花生米", "amount": "50g"},
            {"name": "干辣椒", "amount": "8个"}, {"name": "花椒", "amount": "1勺"},
            {"name": "葱段", "amount": "适量"}, {"name": "酱油", "amount": "2勺"},
            {"name": "醋", "amount": "1勺"}, {"name": "白糖", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鸡胸肉切丁，加料酒、酱油、淀粉腌制15分钟"},
            {"stepNo": 2, "content": "花生米小火炒熟备用"},
            {"stepNo": 3, "content": "调碗汁：酱油、醋、糖、淀粉、水拌匀"},
            {"stepNo": 4, "content": "热锅滑油，鸡丁滑炒变色盛出"},
            {"stepNo": 5, "content": "爆香干辣椒花椒，倒回鸡丁，加碗汁翻炒，最后加花生米"}
        ], "花生米最后放，保持酥脆口感"),

        ("回锅肉", "medium", "30分钟", "2人份", [
            {"name": "五花肉", "amount": "400g"}, {"name": "青蒜", "amount": "200g"},
            {"name": "豆瓣酱", "amount": "1.5勺"}, {"name": "甜面酱", "amount": "1勺"},
            {"name": "料酒", "amount": "1勺"}, {"name": "白糖", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "五花肉整块冷水下锅，加料酒姜片煮至八成熟，捞出放凉"},
            {"stepNo": 2, "content": "放凉后切薄片"},
            {"stepNo": 3, "content": "青蒜斜切段，蒜白蒜叶分开放"},
            {"stepNo": 4, "content": "锅不放油，下五花肉片煸至出油微卷"},
            {"stepNo": 5, "content": "拨到一边，加豆瓣酱甜面酱炒香，加蒜白翻炒，最后加蒜叶"}
        ], "五花肉放凉后更好切薄片"),

        ("鱼香肉丝", "medium", "20分钟", "2人份", [
            {"name": "里脊肉", "amount": "300g"}, {"name": "木耳", "amount": "50g"},
            {"name": "胡萝卜", "amount": "1根"}, {"name": "青椒", "amount": "1个"},
            {"name": "泡椒", "amount": "3个"}, {"name": "酱油", "amount": "2勺"},
            {"name": "醋", "amount": "1.5勺"}, {"name": "白糖", "amount": "1.5勺"}
        ], [
            {"stepNo": 1, "content": "肉切丝，加料酒、酱油、淀粉抓匀"},
            {"stepNo": 2, "content": "木耳泡发切丝，胡萝卜青椒切丝"},
            {"stepNo": 3, "content": "调鱼香汁：酱油、醋、糖、淀粉、水拌匀"},
            {"stepNo": 4, "content": "热锅滑油，肉丝滑炒变色盛出"},
            {"stepNo": 5, "content": "爆香泡椒姜蒜末，加配菜翻炒，倒回肉丝，淋鱼香汁翻匀"}
        ], "鱼香汁糖醋比例1:1口感最佳"),

        ("辣子鸡", "medium", "25分钟", "2人份", [
            {"name": "鸡腿肉", "amount": "500g"}, {"name": "干辣椒", "amount": "30个"},
            {"name": "花椒", "amount": "2勺"}, {"name": "白芝麻", "amount": "1勺"},
            {"name": "料酒", "amount": "1勺"}, {"name": "酱油", "amount": "1勺"},
            {"name": "白糖", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "鸡腿肉切小块，加料酒、酱油、淀粉腌15分钟"},
            {"stepNo": 2, "content": "干辣椒剪段去籽"},
            {"stepNo": 3, "content": "宽油烧至六成热，鸡块炸至金黄捞出"},
            {"stepNo": 4, "content": "锅留底油，小火炒香干辣椒和花椒"},
            {"stepNo": 5, "content": "倒回鸡块翻炒，加白芝麻、少许糖调味出锅"}
        ], "干辣椒小火慢炒才香，大火易糊"),

        ("毛血旺", "hard", "40分钟", "3人份", [
            {"name": "鸭血", "amount": "300g"}, {"name": "毛肚", "amount": "200g"},
            {"name": "午餐肉", "amount": "100g"}, {"name": "黄豆芽", "amount": "200g"},
            {"name": "豆瓣酱", "amount": "2勺"}, {"name": "干辣椒", "amount": "15个"},
            {"name": "花椒", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "鸭血切块，毛肚切条，午餐肉切片"},
            {"stepNo": 2, "content": "豆芽焯水铺碗底"},
            {"stepNo": 3, "content": "锅中爆香豆瓣酱，加水烧开，先下鸭血煮3分钟"},
            {"stepNo": 4, "content": "再下毛肚和午餐肉煮1分钟，连汤倒入碗中"},
            {"stepNo": 5, "content": "表面撒干辣椒花椒，浇热油激香"}
        ], "毛肚不要煮太久，老了嚼不动"),

        ("夫妻肺片", "medium", "50分钟", "2人份", [
            {"name": "牛肉", "amount": "300g"}, {"name": "牛肚", "amount": "200g"},
            {"name": "牛舌", "amount": "100g"}, {"name": "辣椒油", "amount": "2勺"},
            {"name": "花椒粉", "amount": "1勺"}, {"name": "花生碎", "amount": "适量"},
            {"name": "香菜", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "牛肉、牛肚、牛舌加料酒姜片焯水"},
            {"stepNo": 2, "content": "换水加香料包卤煮1.5小时至熟透"},
            {"stepNo": 3, "content": "捞出放凉，切大片"},
            {"stepNo": 4, "content": "调浇汁：辣椒油、花椒粉、酱油、醋、白糖、蒜水拌匀"},
            {"stepNo": 5, "content": "肉片摆盘，浇汁，撒花生碎和香菜"}
        ], "卤好放凉再切，切片更整齐"),

        ("口水鸡", "medium", "40分钟", "2人份", [
            {"name": "三黄鸡", "amount": "1只约800g"}, {"name": "辣椒油", "amount": "3勺"},
            {"name": "花椒粉", "amount": "1勺"}, {"name": "花生碎", "amount": "适量"},
            {"name": "白芝麻", "amount": "1勺"}, {"name": "香菜", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "整鸡冷水下锅，加葱姜料酒，大火烧开转小火煮20分钟"},
            {"stepNo": 2, "content": "关火焖10分钟，捞出立刻浸冰水"},
            {"stepNo": 3, "content": "调蘸料：辣椒油、酱油、醋、糖、花椒粉、蒜水拌匀"},
            {"stepNo": 4, "content": "鸡斩块摆盘"},
            {"stepNo": 5, "content": "浇上调料，撒花生碎、白芝麻、香菜"}
        ], "浸冰水能让鸡皮Q弹紧实"),

        ("酸菜鱼", "medium", "40分钟", "3人份", [
            {"name": "草鱼", "amount": "1条约750g"}, {"name": "酸菜", "amount": "200g"},
            {"name": "泡椒", "amount": "5个"}, {"name": "花椒", "amount": "1勺"},
            {"name": "蛋清", "amount": "1个"}, {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鱼肉片薄片，加蛋清、料酒、淀粉腌制"},
            {"stepNo": 2, "content": "鱼骨鱼头另用"},
            {"stepNo": 3, "content": "热油炒香酸菜和泡椒，加鱼骨和水煮15分钟"},
            {"stepNo": 4, "content": "捞出鱼骨，汤中滑入鱼片，变色即捞"},
            {"stepNo": 5, "content": "另起锅热油浇花椒，淋在鱼片上"}
        ], "酸菜本身有咸味，少放盐"),

        ("口水蛙", "medium", "30分钟", "2人份", [
            {"name": "牛蛙", "amount": "500g"}, {"name": "干辣椒", "amount": "20个"},
            {"name": "花椒", "amount": "2勺"}, {"name": "蒜末", "amount": "适量"},
            {"name": "姜片", "amount": "适量"}, {"name": "料酒", "amount": "1勺"},
            {"name": "酱油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "牛蛙剁块，加料酒、盐腌制10分钟"},
            {"stepNo": 2, "content": "宽油烧热，牛蛙过油炸至表面微黄捞出"},
            {"stepNo": 3, "content": "锅留底油，小火爆香干辣椒、花椒、姜蒜"},
            {"stepNo": 4, "content": "倒入牛蛙翻炒，加酱油调味"},
            {"stepNo": 5, "content": "大火收汁，撒葱花出锅"}
        ], "牛蛙过油时间不宜过长，肉质会变老"),
    ],

    "粤菜": [
        ("白切鸡", "medium", "45分钟", "3人份", [
            {"name": "三黄鸡", "amount": "1只约1.2kg"}, {"name": "姜", "amount": "1大块"},
            {"name": "葱", "amount": "3根"}, {"name": "沙姜", "amount": "2块"},
            {"name": "花生油", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "鸡洗净，锅中烧水加姜葱，水开后提鸡三浸三提"},
            {"stepNo": 2, "content": "整鸡放入小火浸煮25分钟，保持水不沸腾"},
            {"stepNo": 3, "content": "捞出立刻浸冰水至完全冷却"},
            {"stepNo": 4, "content": "斩件摆盘"},
            {"stepNo": 5, "content": "蘸料：沙姜末+花生油+盐调匀"}
        ], "浸煮不沸腾是皮滑肉嫩的关键"),

        ("蒜蓉蒸虾", "easy", "15分钟", "2人份", [
            {"name": "大虾", "amount": "10只"}, {"name": "蒜蓉", "amount": "2头蒜"},
            {"name": "粉丝", "amount": "1把"}, {"name": "生抽", "amount": "1勺"},
            {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "粉丝泡软铺盘底"},
            {"stepNo": 2, "content": "虾开背去虾线，铺在粉丝上"},
            {"stepNo": 3, "content": "蒜蓉加生抽、料酒拌匀，浇在虾上"},
            {"stepNo": 4, "content": "水开后大火蒸6-8分钟"},
            {"stepNo": 5, "content": "出锅撒葱花，浇热油"}
        ], "虾不要蒸太久，肉质会老"),

        ("煲仔饭", "medium", "40分钟", "2人份", [
            {"name": "丝苗米", "amount": "2杯"}, {"name": "广式腊肠", "amount": "2根"},
            {"name": "腊肉", "amount": "100g"}, {"name": "青菜", "amount": "适量"},
            {"name": "生抽", "amount": "2勺"}, {"name": "蚝油", "amount": "1勺"},
            {"name": "白糖", "amount": "半勺"}, {"name": "香油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "砂锅内壁刷一层油，米洗净加水浸泡30分钟"},
            {"stepNo": 2, "content": "大火烧开转小火，腊肠腊肉切片铺饭面上"},
            {"stepNo": 3, "content": "沿锅边淋一圈油，小火焖15分钟"},
            {"stepNo": 4, "content": "调酱汁：生抽、蚝油、糖、香油拌匀"},
            {"stepNo": 5, "content": "关火焖5分钟，开盖浇酱汁，加烫青菜"}
        ], "锅边淋油是出锅巴的关键"),

        ("清蒸鲈鱼", "medium", "20分钟", "2人份", [
            {"name": "鲈鱼", "amount": "1条约500g"}, {"name": "葱丝", "amount": "适量"},
            {"name": "姜丝", "amount": "适量"}, {"name": "蒸鱼豉油", "amount": "2勺"},
            {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鲈鱼处理干净，鱼身划几刀，抹料酒腌5分钟"},
            {"stepNo": 2, "content": "盘底放葱姜，鱼放上面，肚里塞葱姜"},
            {"stepNo": 3, "content": "水开后大火蒸8-10分钟"},
            {"stepNo": 4, "content": "倒掉蒸出的汤汁，去掉旧葱姜"},
            {"stepNo": 5, "content": "铺新葱姜丝，浇蒸鱼豉油，淋热油"}
        ], "蒸好后倒掉汤汁能去腥"),

        ("虾饺", "hard", "60分钟", "3人份", [
            {"name": "澄面", "amount": "150g"}, {"name": "虾仁", "amount": "300g"},
            {"name": "笋丁", "amount": "50g"}, {"name": "猪油", "amount": "1勺"},
            {"name": "盐", "amount": "适量"}, {"name": "白胡椒粉", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "澄面加开水烫熟，揉成光滑面团，加猪油揉匀"},
            {"stepNo": 2, "content": "虾仁去虾线，一半剁泥一半切粒，加笋丁调味"},
            {"stepNo": 3, "content": "面团擀成薄圆皮，包入馅料"},
            {"stepNo": 4, "content": "捏成弯月形，褶子均匀"},
            {"stepNo": 5, "content": "蒸锅刷油，大火蒸8分钟即可"}
        ], "澄面皮要趁热擀，凉了会裂"),

        ("广式烧鹅", "hard", "120分钟", "4人份", [
            {"name": "鹅", "amount": "1只约2kg"}, {"name": "五香粉", "amount": "1勺"},
            {"name": "盐", "amount": "2勺"}, {"name": "麦芽糖", "amount": "1勺"},
            {"name": "白醋", "amount": "2勺"}, {"name": "料酒", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "鹅洗净，腹腔内抹五香粉和盐，缝口腌2小时"},
            {"stepNo": 2, "content": "烧一锅开水浇鹅皮，使皮收紧"},
            {"stepNo": 3, "content": "麦芽糖、白醋、料酒调匀刷鹅皮，挂起晾干2小时"},
            {"stepNo": 4, "content": "烤箱200°C烤30分钟，转180°C再烤40分钟"},
            {"stepNo": 5, "content": "斩件摆盘，配梅子酱"}
        ], "鹅皮要充分晾干才能烤出脆皮"),

        ("肠粉", "medium", "30分钟", "2人份", [
            {"name": "粘米粉", "amount": "150g"}, {"name": "澄面", "amount": "50g"},
            {"name": "虾仁", "amount": "100g"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "生抽", "amount": "2勺"}, {"name": "花生油", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "粘米粉和澄面加水调成稀浆，静置20分钟"},
            {"stepNo": 2, "content": "蒸盘刷油，倒薄薄一层粉浆"},
            {"stepNo": 3, "content": "撒虾仁碎，打个鸡蛋，大火蒸2-3分钟"},
            {"stepNo": 4, "content": "用刮板卷起装盘"},
            {"stepNo": 5, "content": "淋生抽和花生油"}
        ], "粉浆要够稀，皮才薄"),

        ("老火靓汤", "medium", "180分钟", "4人份", [
            {"name": "猪骨", "amount": "500g"}, {"name": "玉米", "amount": "2根"},
            {"name": "胡萝卜", "amount": "1根"}, {"name": "红枣", "amount": "5颗"},
            {"name": "枸杞", "amount": "适量"}, {"name": "姜片", "amount": "3片"}
        ], [
            {"stepNo": 1, "content": "猪骨冷水下锅焯水，捞出洗净"},
            {"stepNo": 2, "content": "玉米切段，胡萝卜滚刀切块"},
            {"stepNo": 3, "content": "所有食材放入砂锅，加足量冷水"},
            {"stepNo": 4, "content": "大火烧开转最小火煲2.5小时"},
            {"stepNo": 5, "content": "最后30分钟加枸杞，出锅加盐调味"}
        ], "全程加足水，中途加水会影响汤的浓度"),
    ],

    "鲁菜": [
        ("糖醋鲤鱼", "hard", "35分钟", "3人份", [
            {"name": "鲤鱼", "amount": "1条约750g"}, {"name": "番茄酱", "amount": "3勺"},
            {"name": "白醋", "amount": "2勺"}, {"name": "白糖", "amount": "3勺"},
            {"name": "淀粉", "amount": "适量"}, {"name": "面粉", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "鲤鱼处理干净，鱼身划花刀，抹盐腌10分钟"},
            {"stepNo": 2, "content": "鱼身拍干淀粉，入油锅炸至金黄定型"},
            {"stepNo": 3, "content": "复炸一次至酥脆，摆盘"},
            {"stepNo": 4, "content": "锅中加番茄酱、白醋、糖、水熬成糖醋汁"},
            {"stepNo": 5, "content": "趁热浇在炸好的鱼上，滋啦冒泡"}
        ], "复炸让鱼更酥脆，浇汁要趁热"),

        ("葱烧海参", "hard", "30分钟", "2人份", [
            {"name": "水发海参", "amount": "2只"}, {"name": "大葱", "amount": "3根"},
            {"name": "蚝油", "amount": "2勺"}, {"name": "酱油", "amount": "1勺"},
            {"name": "白糖", "amount": "少许"}, {"name": "高汤", "amount": "1碗"}
        ], [
            {"stepNo": 1, "content": "海参洗净，焯水去腥"},
            {"stepNo": 2, "content": "大葱切段，小火慢煎至金黄出香"},
            {"stepNo": 3, "content": "加蚝油、酱油、糖和高汤烧开"},
            {"stepNo": 4, "content": "放入海参，小火慢烧15分钟入味"},
            {"stepNo": 5, "content": "大火收汁，装盘浇汁"}
        ], "海参提前泡发好，烧的时候要小火慢入味"),

        ("九转大肠", "hard", "60分钟", "2人份", [
            {"name": "猪大肠", "amount": "500g"}, {"name": "香菜", "amount": "适量"},
            {"name": "白醋", "amount": "2勺"}, {"name": "盐", "amount": "适量"},
            {"name": "面粉", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "大肠加面粉和白醋反复搓洗3遍，去粘液异味"},
            {"stepNo": 2, "content": "焯水后加料酒姜片卤煮40分钟至软烂"},
            {"stepNo": 3, "content": "捞出切段"},
            {"stepNo": 4, "content": "锅中热油，加糖炒糖色，放大肠翻炒上色"},
            {"stepNo": 5, "content": "加酱油、醋、糖、盐调味，收汁装盘撒香菜"}
        ], "清洗要彻底，否则会有异味"),

        ("德州扒鸡", "hard", "120分钟", "4人份", [
            {"name": "三黄鸡", "amount": "1只约1kg"}, {"name": "八角", "amount": "3个"},
            {"name": "桂皮", "amount": "1小块"}, {"name": "花椒", "amount": "1勺"},
            {"name": "酱油", "amount": "3勺"}, {"name": "白糖", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "整鸡洗净，翅膀从嘴里穿出造型"},
            {"stepNo": 2, "content": "宽油炸至金黄捞出"},
            {"stepNo": 3, "content": "锅底放竹篦，鸡放上面，加所有香料和调味料"},
            {"stepNo": 4, "content": "加水没过鸡，大火烧开转小火卤1.5小时"},
            {"stepNo": 5, "content": "关火焖至汤凉，捞出装盘"}
        ], "小火慢卤，肉才入味且不散"),

        ("油爆双脆", "medium", "20分钟", "2人份", [
            {"name": "猪肚", "amount": "200g"}, {"name": "鸡胗", "amount": "200g"},
            {"name": "蒜片", "amount": "适量"}, {"name": "葱段", "amount": "适量"},
            {"name": "料酒", "amount": "1勺"}, {"name": "醋", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "猪肚和鸡胗切花刀，焯水至卷曲"},
            {"stepNo": 2, "content": "调碗汁：酱油、醋、料酒、淀粉拌匀"},
            {"stepNo": 3, "content": "大火热锅，爆香蒜片葱段"},
            {"stepNo": 4, "content": "下双脆大火快炒"},
            {"stepNo": 5, "content": "淋碗汁翻匀即出锅"}
        ], "全程大火快炒，不超过30秒保持脆嫩"),
    ],

    "湘菜": [
        ("剁椒鱼头", "medium", "25分钟", "3人份", [
            {"name": "鲢鱼头", "amount": "1个约600g"}, {"name": "剁椒", "amount": "4勺"},
            {"name": "蒜末", "amount": "适量"}, {"name": "姜末", "amount": "适量"},
            {"name": "料酒", "amount": "1勺"}, {"name": "蒸鱼豉油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鱼头对半劈开，抹料酒腌10分钟"},
            {"stepNo": 2, "content": "盘底铺葱姜，鱼头扣上"},
            {"stepNo": 3, "content": "剁椒加蒜末姜末拌匀铺在鱼头上"},
            {"stepNo": 4, "content": "水开大火蒸12分钟"},
            {"stepNo": 5, "content": "出锅淋蒸鱼豉油，浇热油激香"}
        ], "剁椒本身很咸，不需要额外加盐"),

        ("农家小炒肉", "easy", "15分钟", "2人份", [
            {"name": "五花肉", "amount": "300g"}, {"name": "青椒", "amount": "200g"},
            {"name": "豆豉", "amount": "1勺"}, {"name": "蒜片", "amount": "适量"},
            {"name": "酱油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "五花肉切薄片，青椒切滚刀块"},
            {"stepNo": 2, "content": "锅不放油，下五花肉煸出油"},
            {"stepNo": 3, "content": "加豆豉蒜片爆香"},
            {"stepNo": 4, "content": "下青椒大火翻炒至断生"},
            {"stepNo": 5, "content": "加酱油调味，翻匀出锅"}
        ], "五花肉煸出油后再加青椒，不会太油腻"),

        ("辣椒炒肉", "easy", "15分钟", "2人份", [
            {"name": "螺丝椒", "amount": "300g"}, {"name": "五花肉", "amount": "200g"},
            {"name": "蒜末", "amount": "适量"}, {"name": "豆豉", "amount": "1勺"},
            {"name": "生抽", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "螺丝椒拍碎切段，五花肉切薄片"},
            {"stepNo": 2, "content": "干煸螺丝椒至虎皮状盛出"},
            {"stepNo": 3, "content": "锅中煸炒五花肉出油"},
            {"stepNo": 4, "content": "加蒜末豆豉炒香，倒回螺丝椒"},
            {"stepNo": 5, "content": "加生抽翻炒均匀出锅"}
        ], "螺丝椒干煸后更香"),

        ("毛氏红烧肉", "medium", "90分钟", "3人份", [
            {"name": "五花肉", "amount": "800g"}, {"name": "冰糖", "amount": "3勺"},
            {"name": "八角", "amount": "2个"}, {"name": "桂皮", "amount": "1小块"},
            {"name": "酱油", "amount": "2勺"}, {"name": "料酒", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "五花肉切大块，冷水下锅焯水捞出"},
            {"stepNo": 2, "content": "锅中炒冰糖至枣红色"},
            {"stepNo": 3, "content": "下五花肉翻炒上色"},
            {"stepNo": 4, "content": "加料酒、酱油、八角、桂皮，加热水没过肉"},
            {"stepNo": 5, "content": "大火烧开转小火炖60分钟，大火收汁"}
        ], "炒糖色要小火，焦了会苦"),

        ("口味虾", "hard", "40分钟", "2人份", [
            {"name": "小龙虾", "amount": "1kg"}, {"name": "干辣椒", "amount": "30个"},
            {"name": "花椒", "amount": "2勺"}, {"name": "紫苏", "amount": "1把"},
            {"name": "蒜瓣", "amount": "1整头"}, {"name": "啤酒", "amount": "1罐"}
        ], [
            {"stepNo": 1, "content": "小龙虾去虾线刷洗干净"},
            {"stepNo": 2, "content": "宽油烧热，爆香干辣椒花椒蒜瓣"},
            {"stepNo": 3, "content": "下小龙虾大火翻炒至变红"},
            {"stepNo": 4, "content": "加啤酒和少许水，焖煮15分钟"},
            {"stepNo": 5, "content": "大火收汁，加紫苏翻匀出锅"}
        ], "啤酒代替水煮更入味"),
    ],

    "家常菜": [
        ("番茄炒蛋", "easy", "10分钟", "2人份", [
            {"name": "番茄", "amount": "2个"}, {"name": "鸡蛋", "amount": "3个"},
            {"name": "白糖", "amount": "半勺"}, {"name": "盐", "amount": "适量"},
            {"name": "葱花", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "番茄去皮切块，鸡蛋打散加少许盐"},
            {"stepNo": 2, "content": "热锅多油，蛋液下锅快速炒散盛出"},
            {"stepNo": 3, "content": "锅中少油，番茄炒出汁水"},
            {"stepNo": 4, "content": "加白糖、盐调味，倒回鸡蛋翻炒"},
            {"stepNo": 5, "content": "撒葱花出锅"}
        ], "鸡蛋要大火快炒才嫩"),

        ("红烧肉", "medium", "90分钟", "3人份", [
            {"name": "五花肉", "amount": "800g"}, {"name": "冰糖", "amount": "3勺"},
            {"name": "八角", "amount": "2个"}, {"name": "桂皮", "amount": "1小块"},
            {"name": "酱油", "amount": "3勺"}, {"name": "料酒", "amount": "2勺"},
            {"name": "姜片", "amount": "3片"}
        ], [
            {"stepNo": 1, "content": "五花肉切块，冷水焯水去血沫"},
            {"stepNo": 2, "content": "锅中炒冰糖至起泡变色"},
            {"stepNo": 3, "content": "下五花肉翻炒均匀上色"},
            {"stepNo": 4, "content": "加料酒、酱油、八角、桂皮、姜片，加热水没过肉"},
            {"stepNo": 5, "content": "大火烧开转小火慢炖60分钟，大火收汁"}
        ], "小火慢炖才能肥而不腻"),

        ("可乐鸡翅", "easy", "25分钟", "2人份", [
            {"name": "鸡翅中", "amount": "12个"}, {"name": "可乐", "amount": "1罐330ml"},
            {"name": "酱油", "amount": "3勺"}, {"name": "料酒", "amount": "1勺"},
            {"name": "姜片", "amount": "3片"}
        ], [
            {"stepNo": 1, "content": "鸡翅两面划刀，冷水焯水捞出"},
            {"stepNo": 2, "content": "锅中少油，鸡翅煎至两面金黄"},
            {"stepNo": 3, "content": "加姜片、料酒、酱油翻炒"},
            {"stepNo": 4, "content": "倒入可乐没过鸡翅，大火烧开转小火焖15分钟"},
            {"stepNo": 5, "content": "大火收汁至浓稠即可"}
        ], "用常温可乐，冰可乐会导致油花飞溅"),

        ("土豆炖牛肉", "medium", "60分钟", "3人份", [
            {"name": "牛腩", "amount": "500g"}, {"name": "土豆", "amount": "2个"},
            {"name": "胡萝卜", "amount": "1根"}, {"name": "八角", "amount": "2个"},
            {"name": "酱油", "amount": "2勺"}, {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "牛腩切块焯水，土豆胡萝卜滚刀切块"},
            {"stepNo": 2, "content": "锅中热油，爆香八角姜片，下牛肉翻炒"},
            {"stepNo": 3, "content": "加料酒、酱油上色"},
            {"stepNo": 4, "content": "加热水没过牛肉，大火烧开转小火炖40分钟"},
            {"stepNo": 5, "content": "加土豆胡萝卜继续炖20分钟至软烂"}
        ], "土豆后放，否则会炖化"),

        ("地三鲜", "medium", "20分钟", "2人份", [
            {"name": "茄子", "amount": "1根"}, {"name": "土豆", "amount": "1个"},
            {"name": "青椒", "amount": "2个"}, {"name": "蒜末", "amount": "适量"},
            {"name": "酱油", "amount": "2勺"}, {"name": "白糖", "amount": "半勺"}
        ], [
            {"stepNo": 1, "content": "茄子、土豆切滚刀块，青椒切块"},
            {"stepNo": 2, "content": "宽油分别炸茄子和土豆至金黄捞出"},
            {"stepNo": 3, "content": "锅留底油，爆香蒜末"},
            {"stepNo": 4, "content": "倒回茄子土豆，加酱油、糖调味"},
            {"stepNo": 5, "content": "加青椒翻炒1分钟出锅"}
        ], "茄子吸油，可以用盐腌一下挤水减少吸油"),

        ("麻婆豆腐", "easy", "15分钟", "2人份", [
            {"name": "嫩豆腐", "amount": "1盒"}, {"name": "猪肉末", "amount": "100g"},
            {"name": "豆瓣酱", "amount": "1勺"}, {"name": "花椒粉", "amount": "适量"},
            {"name": "蒜末", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "豆腐切块焯水"},
            {"stepNo": 2, "content": "热油炒肉末变色"},
            {"stepNo": 3, "content": "加豆瓣酱蒜末炒香"},
            {"stepNo": 4, "content": "加水烧开，放豆腐焖3分钟"},
            {"stepNo": 5, "content": "勾芡撒花椒粉出锅"}
        ], "豆腐先焯水更嫩且不易碎"),

        ("酸辣土豆丝", "easy", "10分钟", "2人份", [
            {"name": "土豆", "amount": "2个"}, {"name": "干辣椒", "amount": "5个"},
            {"name": "花椒", "amount": "少许"}, {"name": "白醋", "amount": "2勺"},
            {"name": "葱花", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "土豆切细丝，泡水洗去淀粉"},
            {"stepNo": 2, "content": "锅中热油，爆香干辣椒花椒"},
            {"stepNo": 3, "content": "下土豆丝大火快炒"},
            {"stepNo": 4, "content": "加醋和盐调味"},
            {"stepNo": 5, "content": "炒至断生撒葱花出锅"}
        ], "大火快炒保持爽脆"),

        ("干煸豆角", "medium", "15分钟", "2人份", [
            {"name": "豆角", "amount": "400g"}, {"name": "猪肉末", "amount": "100g"},
            {"name": "干辣椒", "amount": "5个"}, {"name": "花椒", "amount": "1勺"},
            {"name": "芽菜", "amount": "2勺"}, {"name": "蒜末", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "豆角摘去两头，掰成段"},
            {"stepNo": 2, "content": "宽油炸豆角至表面起皱捞出"},
            {"stepNo": 3, "content": "锅留底油，炒肉末至变色"},
            {"stepNo": 4, "content": "加干辣椒花椒芽菜蒜末炒香"},
            {"stepNo": 5, "content": "倒回豆角翻炒均匀调味出锅"}
        ], "豆角一定要炸透，不熟会有毒"),

        ("蒜苗回锅肉", "medium", "30分钟", "2人份", [
            {"name": "五花肉", "amount": "400g"}, {"name": "蒜苗", "amount": "200g"},
            {"name": "豆瓣酱", "amount": "1.5勺"}, {"name": "甜面酱", "amount": "1勺"},
            {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "五花肉整块煮八成熟，放凉切薄片"},
            {"stepNo": 2, "content": "蒜苗切斜段"},
            {"stepNo": 3, "content": "不放油下肉片煸出油至微卷"},
            {"stepNo": 4, "content": "加豆瓣酱甜面酱炒香"},
            {"stepNo": 5, "content": "下蒜苗大火翻炒至断生出锅"}
        ], "蒜苗最后放，保持翠绿"),

        ("皮蛋豆腐", "easy", "5分钟", "2人份", [
            {"name": "内酯豆腐", "amount": "1盒"}, {"name": "皮蛋", "amount": "2个"},
            {"name": "生抽", "amount": "1勺"}, {"name": "香油", "amount": "1勺"},
            {"name": "小葱", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "豆腐扣入盘中"},
            {"stepNo": 2, "content": "皮蛋去壳切小块铺在豆腐上"},
            {"stepNo": 3, "content": "淋生抽和香油"},
            {"stepNo": 4, "content": "撒小葱花即可"}
        ], "夏天冷藏后食用更佳"),
    ],

    "快手菜": [
        ("蒜蓉西兰花", "easy", "8分钟", "2人份", [
            {"name": "西兰花", "amount": "1颗"}, {"name": "蒜末", "amount": "1整头"},
            {"name": "蚝油", "amount": "1勺"}, {"name": "盐", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "西兰花掰小朵，焯水1分钟捞出"},
            {"stepNo": 2, "content": "热油爆香蒜末"},
            {"stepNo": 3, "content": "下西兰花翻炒"},
            {"stepNo": 4, "content": "加蚝油和盐调味，翻匀出锅"}
        ], "焯水时间不要长，保持翠绿脆嫩"),

        ("葱油拌面", "easy", "10分钟", "1人份", [
            {"name": "面条", "amount": "150g"}, {"name": "小葱", "amount": "1大把"},
            {"name": "生抽", "amount": "2勺"}, {"name": "老抽", "amount": "半勺"},
            {"name": "白糖", "amount": "半勺"}, {"name": "食用油", "amount": "3勺"}
        ], [
            {"stepNo": 1, "content": "小葱切段"},
            {"stepNo": 2, "content": "锅中多油，小火慢煎葱段至焦黄出香"},
            {"stepNo": 3, "content": "关火，加生抽、老抽、糖拌匀成葱油汁"},
            {"stepNo": 4, "content": "面条煮熟捞出"},
            {"stepNo": 5, "content": "浇葱油汁拌匀"}
        ], "葱段小火慢煎，焦而不糊"),

        ("蚝油生菜", "easy", "5分钟", "2人份", [
            {"name": "生菜", "amount": "1颗"}, {"name": "蚝油", "amount": "2勺"},
            {"name": "蒜末", "amount": "适量"}, {"name": "生抽", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "生菜洗净，沸水焯10秒捞出摆盘"},
            {"stepNo": 2, "content": "热油爆香蒜末"},
            {"stepNo": 3, "content": "加蚝油、生抽、少许水烧开"},
            {"stepNo": 4, "content": "浇在生菜上"}
        ], "生菜焯水时间要短，保持脆嫩"),

        ("醋溜白菜", "easy", "8分钟", "2人份", [
            {"name": "大白菜", "amount": "半颗"}, {"name": "干辣椒", "amount": "5个"},
            {"name": "白醋", "amount": "2勺"}, {"name": "酱油", "amount": "1勺"},
            {"name": "蒜片", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "白菜帮和叶分开切，帮切片叶撕块"},
            {"stepNo": 2, "content": "热油爆香干辣椒蒜片"},
            {"stepNo": 3, "content": "先下白菜帮大火翻炒1分钟"},
            {"stepNo": 4, "content": "再下白菜叶，加醋和酱油"},
            {"stepNo": 5, "content": "翻炒至断生出锅"}
        ], "帮和叶分开炒，口感更均匀"),

        ("拍黄瓜", "easy", "5分钟", "2人份", [
            {"name": "黄瓜", "amount": "2根"}, {"name": "蒜末", "amount": "适量"},
            {"name": "生抽", "amount": "2勺"}, {"name": "醋", "amount": "1勺"},
            {"name": "辣椒油", "amount": "1勺"}, {"name": "白糖", "amount": "半勺"}
        ], [
            {"stepNo": 1, "content": "黄瓜拍碎切段"},
            {"stepNo": 2, "content": "加蒜末、生抽、醋、辣椒油、糖拌匀"},
            {"stepNo": 3, "content": "冷藏10分钟更入味"}
        ], "拍比切更入味"),
    ],

    "早餐": [
        ("皮蛋瘦肉粥", "medium", "50分钟", "3人份", [
            {"name": "大米", "amount": "1杯"}, {"name": "皮蛋", "amount": "2个"},
            {"name": "瘦肉", "amount": "150g"}, {"name": "姜丝", "amount": "适量"},
            {"name": "葱花", "amount": "适量"}, {"name": "白胡椒粉", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "大米洗净加少许油拌匀，腌15分钟"},
            {"stepNo": 2, "content": "瘦肉切丝加盐和淀粉抓匀"},
            {"stepNo": 3, "content": "皮蛋切小块"},
            {"stepNo": 4, "content": "锅中水开下大米和姜丝，大火煮开转小火熬30分钟"},
            {"stepNo": 5, "content": "加肉丝和皮蛋再煮10分钟，调味撒葱花"}
        ], "米提前用油拌过更容易煮烂"),

        ("鸡蛋灌饼", "easy", "15分钟", "2人份", [
            {"name": "面粉", "amount": "200g"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "葱花", "amount": "适量"}, {"name": "盐", "amount": "适量"},
            {"name": "食用油", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "面粉加温水揉成光滑面团，醒20分钟"},
            {"stepNo": 2, "content": "擀成薄片，刷油对折再擀成饼"},
            {"stepNo": 3, "content": "平底锅小火烙至两面起泡"},
            {"stepNo": 4, "content": "从泡起处戳洞，灌入打散的蛋液"},
            {"stepNo": 5, "content": "翻面煎至两面金黄，刷酱卷生菜"}
        ], "小火慢烙才能起泡灌蛋"),

        ("小米南瓜粥", "easy", "30分钟", "3人份", [
            {"name": "小米", "amount": "1杯"}, {"name": "南瓜", "amount": "300g"},
            {"name": "枸杞", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "南瓜去皮切小块"},
            {"stepNo": 2, "content": "小米洗净，锅中加水大火烧开"},
            {"stepNo": 3, "content": "下小米和南瓜，大火烧开转小火熬20分钟"},
            {"stepNo": 4, "content": "加枸杞再煮5分钟"}
        ], "水要一次加足，中途加水影响口感"),

        ("煎饼果子", "medium", "20分钟", "2人份", [
            {"name": "面粉", "amount": "200g"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "油条", "amount": "2根"}, {"name": "甜面酱", "amount": "2勺"},
            {"name": "葱花", "amount": "适量"}, {"name": "香菜", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "面粉加水调成稀糊，加少许盐"},
            {"stepNo": 2, "content": "平底锅刷薄油，倒面糊摊薄"},
            {"stepNo": 3, "content": "打一个鸡蛋摊匀，撒葱花"},
            {"stepNo": 4, "content": "翻面刷甜面酱"},
            {"stepNo": 5, "content": "放油条和香菜卷起切段"}
        ], "面糊要摊得薄，厚了不脆"),

        ("生煎包", "medium", "30分钟", "2人份", [
            {"name": "饺子皮", "amount": "20张"}, {"name": "猪肉馅", "amount": "300g"},
            {"name": "皮冻", "amount": "100g"}, {"name": "葱花", "amount": "适量"},
            {"name": "白芝麻", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "肉馅加调味料拌匀，加入切碎的皮冻"},
            {"stepNo": 2, "content": "饺子皮包入馅料捏成包子"},
            {"stepNo": 3, "content": "平底锅刷油，包子底部朝下排列"},
            {"stepNo": 4, "content": "中火煎至底部金黄"},
            {"stepNo": 5, "content": "加水至包子1/3高度，盖盖焖至水干，撒芝麻葱花"}
        ], "皮冻让包子里有汤汁"),
    ],

    "日料": [
        ("日式咖喱饭", "medium", "30分钟", "2人份", [
            {"name": "咖喱块", "amount": "1/2盒"}, {"name": "鸡肉", "amount": "200g"},
            {"name": "土豆", "amount": "1个"}, {"name": "胡萝卜", "amount": "1根"},
            {"name": "洋葱", "amount": "半个"}, {"name": "米饭", "amount": "2碗"}
        ], [
            {"stepNo": 1, "content": "鸡肉切块，土豆胡萝卜洋葱切块"},
            {"stepNo": 2, "content": "热油炒洋葱出香味"},
            {"stepNo": 3, "content": "下鸡肉炒变色，加土豆胡萝卜翻炒"},
            {"stepNo": 4, "content": "加水没过食材，大火烧开转小火煮15分钟"},
            {"stepNo": 5, "content": "关火加咖喱块搅拌至融化，再小火煮5分钟浓稠"}
        ], "关火后再加咖喱块，不会结块"),

        ("寿司卷", "medium", "40分钟", "2人份", [
            {"name": "寿司米", "amount": "2杯"}, {"name": "寿司醋", "amount": "3勺"},
            {"name": "海苔", "amount": "4张"}, {"name": "黄瓜", "amount": "1根"},
            {"name": "火腿", "amount": "1根"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "肉松", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "寿司米煮熟，趁热加寿司醋拌匀放凉"},
            {"stepNo": 2, "content": "鸡蛋摊成薄蛋皮切条"},
            {"stepNo": 3, "content": "黄瓜火腿切长条"},
            {"stepNo": 4, "content": "竹帘上铺海苔，铺米饭，放馅料卷紧"},
            {"stepNo": 5, "content": "沾水切段，配肉松"}
        ], "米饭不要压太紧，口感会硬"),

        ("味噌汤", "easy", "15分钟", "2人份", [
            {"name": "味噌", "amount": "2勺"}, {"name": "豆腐", "amount": "1小块"},
            {"name": "海带", "amount": "适量"}, {"name": "葱花", "amount": "少许"},
            {"name": "柴鱼片", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "海带泡发切小块"},
            {"stepNo": 2, "content": "锅中水烧开，下海带和豆腐煮3分钟"},
            {"stepNo": 3, "content": "关火，味噌用汤勺化开加入"},
            {"stepNo": 4, "content": "撒葱花和柴鱼片"}
        ], "味噌不能煮沸，关火后再加"),
    ],

    "甜品": [
        ("芒果班戟", "medium", "30分钟", "2人份", [
            {"name": "芒果", "amount": "2个"}, {"name": "淡奶油", "amount": "200ml"},
            {"name": "低筋面粉", "amount": "80g"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "牛奶", "amount": "120ml"}, {"name": "白糖", "amount": "3勺"}
        ], [
            {"stepNo": 1, "content": "鸡蛋加糖、牛奶、面粉搅成无颗粒面糊"},
            {"stepNo": 2, "content": "平底锅小火摊薄饼皮，放凉"},
            {"stepNo": 3, "content": "淡奶油加糖打发"},
            {"stepNo": 4, "content": "饼皮上铺奶油和芒果块"},
            {"stepNo": 5, "content": "四边折起包成方形"}
        ], "饼皮要摊得薄，火要小"),

        ("双皮奶", "medium", "30分钟", "2人份", [
            {"name": "全脂牛奶", "amount": "500ml"}, {"name": "蛋清", "amount": "2个"},
            {"name": "白糖", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "牛奶煮至微沸，倒入碗中放凉结奶皮"},
            {"stepNo": 2, "content": "蛋清加糖打散，沿碗边缓缓倒回牛奶中"},
            {"stepNo": 3, "content": "轻轻搅动让奶皮浮起"},
            {"stepNo": 4, "content": "过滤后倒回碗中"},
            {"stepNo": 5, "content": "盖保鲜膜，大火蒸10分钟关火焖5分钟"}
        ], "必须用全脂牛奶才能结出奶皮"),

        ("杨枝甘露", "easy", "20分钟", "2人份", [
            {"name": "芒果", "amount": "2个"}, {"name": "西柚", "amount": "1个"},
            {"name": "椰浆", "amount": "200ml"}, {"name": "淡奶油", "amount": "50ml"},
            {"name": "西米", "amount": "30g"}, {"name": "白糖", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "西米煮至透明，过凉水备用"},
            {"stepNo": 2, "content": "一个芒果切粒，另一个打成芒果泥"},
            {"stepNo": 3, "content": "西柚剥出果肉撕成小块"},
            {"stepNo": 4, "content": "椰浆加芒果泥和糖拌匀"},
            {"stepNo": 5, "content": "碗中放西米、芒果粒、西柚，浇椰浆，淋淡奶油"}
        ], "西米要煮到完全透明"),
    ],

    "饮品": [
        ("港式奶茶", "medium", "15分钟", "2人份", [
            {"name": "锡兰红茶", "amount": "30g"}, {"name": "淡奶", "amount": "100ml"},
            {"name": "白糖", "amount": "适量"}, {"name": "水", "amount": "500ml"}
        ], [
            {"stepNo": 1, "content": "水烧开，放入红茶煮3分钟"},
            {"stepNo": 2, "content": "转小火再煮5分钟出茶味"},
            {"stepNo": 3, "content": "过滤掉茶叶"},
            {"stepNo": 4, "content": "加淡奶和糖搅匀"}
        ], "拉茶手法让奶茶更丝滑"),

        ("酸梅汤", "medium", "40分钟", "4人份", [
            {"name": "乌梅", "amount": "30g"}, {"name": "山楂", "amount": "20g"},
            {"name": "陈皮", "amount": "5g"}, {"name": "甘草", "amount": "3片"},
            {"name": "冰糖", "amount": "50g"}, {"name": "桂花", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "所有材料洗净，泡水30分钟"},
            {"stepNo": 2, "content": "大火烧开转小火煮30分钟"},
            {"stepNo": 3, "content": "加冰糖煮至融化"},
            {"stepNo": 4, "content": "过滤，冷藏后饮用，撒桂花"}
        ], "冷藏后风味更佳"),

        ("红枣姜茶", "easy", "15分钟", "2人份", [
            {"name": "红枣", "amount": "8颗"}, {"name": "生姜", "amount": "1大块"},
            {"name": "红糖", "amount": "3勺"}, {"name": "枸杞", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "红枣去核，姜切片"},
            {"stepNo": 2, "content": "锅中加水，下红枣和姜片大火煮开"},
            {"stepNo": 3, "content": "转小火煮10分钟"},
            {"stepNo": 4, "content": "加红糖和枸杞搅匀"}
        ], "姜多放些驱寒效果好"),
    ],

    "素食": [
        ("香菇青菜", "easy", "10分钟", "2人份", [
            {"name": "香菇", "amount": "6朵"}, {"name": "青菜", "amount": "300g"},
            {"name": "蚝油", "amount": "1勺"}, {"name": "蒜末", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "香菇切片，青菜洗净"},
            {"stepNo": 2, "content": "热油爆香蒜末"},
            {"stepNo": 3, "content": "下香菇炒出香味"},
            {"stepNo": 4, "content": "下青菜大火翻炒至断生"},
            {"stepNo": 5, "content": "加蚝油调味出锅"}
        ], "青菜大火快炒保翠绿"),

        ("红烧茄子", "medium", "20分钟", "2人份", [
            {"name": "茄子", "amount": "2根"}, {"name": "蒜末", "amount": "适量"},
            {"name": "酱油", "amount": "2勺"}, {"name": "白糖", "amount": "1勺"},
            {"name": "醋", "amount": "半勺"}
        ], [
            {"stepNo": 1, "content": "茄子切滚刀块，撒盐腌10分钟挤水"},
            {"stepNo": 2, "content": "热油炸茄子至金黄捞出"},
            {"stepNo": 3, "content": "锅留底油，爆香蒜末"},
            {"stepNo": 4, "content": "加酱油、糖、醋和少许水烧开"},
            {"stepNo": 5, "content": "倒回茄子翻炒收汁出锅"}
        ], "盐腌挤水能减少吸油"),

        ("凉拌木耳", "easy", "15分钟", "2人份", [
            {"name": "干木耳", "amount": "1把"}, {"name": "蒜末", "amount": "适量"},
            {"name": "生抽", "amount": "2勺"}, {"name": "醋", "amount": "1勺"},
            {"name": "辣椒油", "amount": "1勺"}, {"name": "香菜", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "木耳泡发洗净，焯水2分钟捞出"},
            {"stepNo": 2, "content": "加蒜末、生抽、醋、辣椒油拌匀"},
            {"stepNo": 3, "content": "撒香菜，冷藏后食用"}
        ], "木耳焯水后过凉水更爽脆"),

        ("家常豆腐", "medium", "15分钟", "2人份", [
            {"name": "老豆腐", "amount": "1块"}, {"name": "青椒", "amount": "1个"},
            {"name": "木耳", "amount": "适量"}, {"name": "酱油", "amount": "2勺"},
            {"name": "蚝油", "amount": "1勺"}, {"name": "蒜片", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "豆腐切三角块，煎至两面金黄"},
            {"stepNo": 2, "content": "青椒切块，木耳泡发"},
            {"stepNo": 3, "content": "热油爆香蒜片，加酱油蚝油和水"},
            {"stepNo": 4, "content": "放入豆腐、木耳、青椒"},
            {"stepNo": 5, "content": "中火烧至入味，大火收汁"}
        ], "豆腐先煎再烧更入味"),
    ],

    "小吃": [
        ("炸鸡柳", "medium", "20分钟", "2人份", [
            {"name": "鸡胸肉", "amount": "300g"}, {"name": "面包糠", "amount": "适量"},
            {"name": "鸡蛋", "amount": "1个"}, {"name": "淀粉", "amount": "适量"},
            {"name": "盐", "amount": "适量"}, {"name": "黑胡椒", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "鸡胸肉切条，加盐和黑胡椒腌15分钟"},
            {"stepNo": 2, "content": "依次裹淀粉、蛋液、面包糠"},
            {"stepNo": 3, "content": "油温170°C炸至金黄捞出"},
            {"stepNo": 4, "content": "复炸一次更酥脆，配番茄酱"}
        ], "复炸让外皮更酥脆"),

        ("章鱼小丸子", "medium", "25分钟", "2人份", [
            {"name": "面粉", "amount": "150g"}, {"name": "鸡蛋", "amount": "1个"},
            {"name": "章鱼粒", "amount": "100g"}, {"name": "卷心菜碎", "amount": "适量"},
            {"name": "章鱼烧酱", "amount": "适量"}, {"name": "木鱼花", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "面粉加水和鸡蛋调成面糊"},
            {"stepNo": 2, "content": "丸子模具刷油，倒面糊"},
            {"stepNo": 3, "content": "放章鱼粒和卷心菜碎"},
            {"stepNo": 4, "content": "再倒面糊，半凝固时翻面成球"},
            {"stepNo": 5, "content": "刷酱，撒木鱼花和海苔碎"}
        ], "模具要充分预热刷油才不粘"),

        ("糖炒栗子", "easy", "20分钟", "2人份", [
            {"name": "板栗", "amount": "500g"}, {"name": "白糖", "amount": "2勺"},
            {"name": "食用油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "板栗洗净，每颗切十字口"},
            {"stepNo": 2, "content": "锅中放板栗，加水没过，加糖和油"},
            {"stepNo": 3, "content": "大火烧开转中火煮至水干"},
            {"stepNo": 4, "content": "继续翻炒至开口裂开，出锅"}
        ], "切口要深一些，否则不容易裂开"),
    ],

    "闽菜": [
        ("佛跳墙", "hard", "180分钟", "4人份", [
            {"name": "鲍鱼", "amount": "4只"}, {"name": "海参", "amount": "2只"},
            {"name": "花胶", "amount": "50g"}, {"name": "瑶柱", "amount": "10颗"},
            {"name": "鸽蛋", "amount": "4个"}, {"name": "香菇", "amount": "6朵"},
            {"name": "高汤", "amount": "1大碗"}
        ], [
            {"stepNo": 1, "content": "所有干货提前泡发处理好"},
            {"stepNo": 2, "content": "砂锅底部铺竹篦"},
            {"stepNo": 3, "content": "依次放入所有食材"},
            {"stepNo": 4, "content": "加高汤没过食材，大火烧开转小火炖2小时"},
            {"stepNo": 5, "content": "加盐调味即可"}
        ], "食材要分层摆放，小火慢炖才出味"),

        ("荔枝肉", "medium", "25分钟", "2人份", [
            {"name": "猪里脊", "amount": "300g"}, {"name": "马蹄", "amount": "5个"},
            {"name": "番茄酱", "amount": "3勺"}, {"name": "白醋", "amount": "1勺"},
            {"name": "白糖", "amount": "2勺"}, {"name": "淀粉", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "里脊肉切十字花刀（不切断），切小块"},
            {"stepNo": 2, "content": "加料酒盐腌10分钟，裹淀粉"},
            {"stepNo": 3, "content": "油温七成热炸至金黄卷起捞出"},
            {"stepNo": 4, "content": "锅中加番茄酱、白醋、糖、水烧成酸甜汁"},
            {"stepNo": 5, "content": "倒回肉块翻匀，加马蹄丁"}
        ], "花刀要切得均匀才好看"),
    ],

    "浙菜": [
        ("西湖醋鱼", "medium", "25分钟", "2人份", [
            {"name": "草鱼", "amount": "1条约600g"}, {"name": "姜末", "amount": "适量"},
            {"name": "酱油", "amount": "3勺"}, {"name": "醋", "amount": "3勺"},
            {"name": "白糖", "amount": "2勺"}, {"name": "料酒", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "草鱼处理干净，鱼身划花刀"},
            {"stepNo": 2, "content": "锅中水烧开加姜片料酒，放入鱼煮8分钟"},
            {"stepNo": 3, "content": "鱼捞出摆盘"},
            {"stepNo": 4, "content": "锅中加酱油、醋、糖、姜末和煮鱼汤烧成糖醋汁"},
            {"stepNo": 5, "content": "浇在鱼身上"}
        ], "鱼要整条煮，煮好再浇汁"),

        ("东坡肉", "hard", "150分钟", "3人份", [
            {"name": "五花肉", "amount": "800g"}, {"name": "冰糖", "amount": "3勺"},
            {"name": "酱油", "amount": "4勺"}, {"name": "料酒", "amount": "200ml"},
            {"name": "姜片", "amount": "5片"}, {"name": "葱段", "amount": "1把"}
        ], [
            {"stepNo": 1, "content": "五花肉切大块焯水"},
            {"stepNo": 2, "content": "砂锅底铺葱段和姜片"},
            {"stepNo": 3, "content": "肉皮朝下摆放，加料酒、酱油、冰糖"},
            {"stepNo": 4, "content": "大火烧开转最小火焖2小时"},
            {"stepNo": 5, "content": "翻面皮朝上，再焖30分钟"}
        ], "全程不加水，料酒代替"),

        ("龙井虾仁", "medium", "15分钟", "2人份", [
            {"name": "虾仁", "amount": "300g"}, {"name": "龙井茶", "amount": "2g"},
            {"name": "蛋清", "amount": "1个"}, {"name": "淀粉", "amount": "1勺"},
            {"name": "盐", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "虾仁去虾线，加蛋清和淀粉上浆"},
            {"stepNo": 2, "content": "龙井茶用少量温水泡开"},
            {"stepNo": 3, "content": "热锅滑油，虾仁滑炒至变色"},
            {"stepNo": 4, "content": "加茶叶和茶水，快速翻炒"},
            {"stepNo": 5, "content": "加盐调味即出锅"}
        ], "全程大火快炒，保持虾仁鲜嫩"),
    ],

    "苏菜": [
        ("松鼠鳜鱼", "hard", "40分钟", "3人份", [
            {"name": "鳜鱼", "amount": "1条约600g"}, {"name": "番茄酱", "amount": "3勺"},
            {"name": "白醋", "amount": "2勺"}, {"name": "白糖", "amount": "3勺"},
            {"name": "淀粉", "amount": "适量"}, {"name": "青豆", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "鳜鱼去骨，在鱼肉上切十字花刀"},
            {"stepNo": 2, "content": "加料酒盐腌制，裹淀粉"},
            {"stepNo": 3, "content": "油温七成热，提鱼尾炸至金黄，鱼肉翻开如松鼠"},
            {"stepNo": 4, "content": "另起锅加番茄酱、醋、糖、水烧成酸甜汁"},
            {"stepNo": 5, "content": "趁热浇在鱼上，撒青豆"}
        ], "花刀切得好才能炸出松鼠造型"),

        ("扬州炒饭", "medium", "20分钟", "2人份", [
            {"name": "隔夜饭", "amount": "2碗"}, {"name": "鸡蛋", "amount": "2个"},
            {"name": "虾仁", "amount": "50g"}, {"name": "火腿丁", "amount": "50g"},
            {"name": "玉米粒", "amount": "30g"}, {"name": "青豆", "amount": "30g"},
            {"name": "葱花", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "鸡蛋打散，和米饭拌匀"},
            {"stepNo": 2, "content": "热锅多油，下蛋液米饭大火翻炒至粒粒分明"},
            {"stepNo": 3, "content": "盛出备用"},
            {"stepNo": 4, "content": "锅中少油，炒虾仁火腿丁玉米青豆"},
            {"stepNo": 5, "content": "倒回米饭翻炒，加盐调味撒葱花"}
        ], "隔夜饭水分少，炒出来粒粒分明"),

        ("狮子头", "medium", "40分钟", "3人份", [
            {"name": "猪肉馅", "amount": "500g"}, {"name": "马蹄", "amount": "3个"},
            {"name": "鸡蛋", "amount": "1个"}, {"name": "生抽", "amount": "2勺"},
            {"name": "料酒", "amount": "1勺"}, {"name": "小白菜", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "肉馅加马蹄碎、鸡蛋、调料搅拌上劲"},
            {"stepNo": 2, "content": "手上沾水，团成大丸子"},
            {"stepNo": 3, "content": "油温六成热，轻轻放入炸至表面金黄"},
            {"stepNo": 4, "content": "砂锅加水和调料，放入丸子"},
            {"stepNo": 5, "content": "小火炖40分钟，加小白菜再煮5分钟"}
        ], "搅拌上劲肉馅才紧实"),
    ],

    "火锅": [
        ("麻辣火锅底料", "medium", "30分钟", "4人份", [
            {"name": "牛油", "amount": "200g"}, {"name": "豆瓣酱", "amount": "3勺"},
            {"name": "干辣椒", "amount": "30个"}, {"name": "花椒", "amount": "3勺"},
            {"name": "八角", "amount": "3个"}, {"name": "桂皮", "amount": "1小块"},
            {"name": "姜蒜", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "牛油融化，小火爆香姜蒜"},
            {"stepNo": 2, "content": "加豆瓣酱小火炒出红油"},
            {"stepNo": 3, "content": "加干辣椒、花椒、八角、桂皮炒香"},
            {"stepNo": 4, "content": "加水烧开就是火锅底汤"},
            {"stepNo": 5, "content": "涮各种食材即可"}
        ], "全程小火，防止糊底"),

        ("番茄火锅", "easy", "25分钟", "4人份", [
            {"name": "番茄", "amount": "4个"}, {"name": "番茄酱", "amount": "3勺"},
            {"name": "姜片", "amount": "3片"}, {"name": "枸杞", "amount": "适量"},
            {"name": "白糖", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "番茄去皮切块"},
            {"stepNo": 2, "content": "锅中热油，炒番茄至出汁"},
            {"stepNo": 3, "content": "加番茄酱、糖和大量水烧开"},
            {"stepNo": 4, "content": "转小火煮10分钟出味"},
            {"stepNo": 5, "content": "涮菜即可"}
        ], "番茄多炒一会汤底更浓"),
    ],

    "健身餐": [
        ("鸡胸肉沙拉", "easy", "15分钟", "1人份", [
            {"name": "鸡胸肉", "amount": "150g"}, {"name": "生菜", "amount": "适量"},
            {"name": "小番茄", "amount": "5个"}, {"name": "玉米粒", "amount": "30g"},
            {"name": "橄榄油", "amount": "1勺"}, {"name": "黑胡椒", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "鸡胸肉加盐和黑胡椒，煎至两面金黄"},
            {"stepNo": 2, "content": "切片备用"},
            {"stepNo": 3, "content": "生菜铺底，摆上番茄、玉米、鸡肉"},
            {"stepNo": 4, "content": "淋橄榄油和黑胡椒"}
        ], "鸡胸肉不要煎太久，老了不好吃"),

        ("牛肉西兰花", "easy", "15分钟", "1人份", [
            {"name": "牛肉", "amount": "200g"}, {"name": "西兰花", "amount": "200g"},
            {"name": "蒜片", "amount": "适量"}, {"name": "生抽", "amount": "1勺"},
            {"name": "蚝油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "牛肉切片加料酒淀粉腌制"},
            {"stepNo": 2, "content": "西兰花焯水"},
            {"stepNo": 3, "content": "热油滑炒牛肉变色盛出"},
            {"stepNo": 4, "content": "爆香蒜片，下西兰花翻炒"},
            {"stepNo": 5, "content": "倒回牛肉，加生抽蚝油调味"}
        ], "牛肉腌制后口感更嫩"),

        ("三文鱼牛油果碗", "easy", "10分钟", "1人份", [
            {"name": "三文鱼", "amount": "100g"}, {"name": "牛油果", "amount": "半个"},
            {"name": "米饭", "amount": "1碗"}, {"name": "酱油", "amount": "1勺"},
            {"name": "芥末", "amount": "少许"}, {"name": "芝麻", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "三文鱼切小块"},
            {"stepNo": 2, "content": "牛油果切片"},
            {"stepNo": 3, "content": "碗中盛饭，铺上三文鱼和牛油果"},
            {"stepNo": 4, "content": "淋酱油和芥末，撒芝麻"}
        ], "选新鲜可生食级三文鱼"),
    ],

    "夜宵": [
        ("烧烤摊烤茄子", "medium", "20分钟", "2人份", [
            {"name": "茄子", "amount": "2根"}, {"name": "蒜蓉", "amount": "2头蒜"},
            {"name": "小米辣", "amount": "3个"}, {"name": "生抽", "amount": "2勺"},
            {"name": "蚝油", "amount": "1勺"}, {"name": "食用油", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "茄子对半切开，表面划花刀"},
            {"stepNo": 2, "content": "刷油，入烤箱200°C烤10分钟"},
            {"stepNo": 3, "content": "蒜蓉加小米辣、生抽、蚝油拌匀"},
            {"stepNo": 4, "content": "铺在茄子上再烤5分钟"},
            {"stepNo": 5, "content": "撒葱花出锅"}
        ], "蒜蓉要多，烤出来才香"),

        ("麻辣烫", "medium", "30分钟", "2人份", [
            {"name": "火锅底料", "amount": "2勺"}, {"name": "牛奶", "amount": "100ml"},
            {"name": "各种蔬菜", "amount": "适量"}, {"name": "丸子", "amount": "适量"},
            {"name": "粉丝", "amount": "1把"}, {"name": "芝麻酱", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "锅中加水和火锅底料烧开"},
            {"stepNo": 2, "content": "加牛奶让汤底更浓稠"},
            {"stepNo": 3, "content": "先下耐煮的丸子和根茎类"},
            {"stepNo": 4, "content": "再下叶菜和粉丝"},
            {"stepNo": 5, "content": "捞出浇芝麻酱"}
        ], "加牛奶是麻辣烫汤底浓稠的秘诀"),

        ("炒田螺", "medium", "25分钟", "2人份", [
            {"name": "田螺", "amount": "500g"}, {"name": "紫苏", "amount": "1把"},
            {"name": "干辣椒", "amount": "10个"}, {"name": "豆瓣酱", "amount": "2勺"},
            {"name": "啤酒", "amount": "半罐"}, {"name": "蒜瓣", "amount": "1整头"}
        ], [
            {"stepNo": 1, "content": "田螺清水养2天吐沙，剪去尾部"},
            {"stepNo": 2, "content": "锅中爆香干辣椒、豆瓣酱、蒜瓣"},
            {"stepNo": 3, "content": "下田螺大火翻炒"},
            {"stepNo": 4, "content": "加啤酒和水，焖煮10分钟"},
            {"stepNo": 5, "content": "加紫苏翻匀出锅"}
        ], "田螺一定要养干净再烹饪"),
    ],

    "便当": [
        ("日式照烧鸡腿饭", "medium", "25分钟", "1人份", [
            {"name": "鸡腿", "amount": "1个"}, {"name": "米饭", "amount": "1碗"},
            {"name": "西兰花", "amount": "适量"}, {"name": "胡萝卜", "amount": "半根"},
            {"name": "酱油", "amount": "2勺"}, {"name": "味醂", "amount": "1勺"},
            {"name": "白糖", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "鸡腿去骨，皮朝下煎至金黄"},
            {"stepNo": 2, "content": "翻面继续煎"},
            {"stepNo": 3, "content": "加酱油、味醂、糖和少许水焖煮5分钟"},
            {"stepNo": 4, "content": "西兰花和胡萝卜焯水"},
            {"stepNo": 5, "content": "米饭打底，摆鸡腿和蔬菜，浇汁"}
        ], "鸡腿去骨后更容易煎熟"),

        ("咖喱鸡肉饭", "medium", "30分钟", "2人份", [
            {"name": "鸡腿肉", "amount": "300g"}, {"name": "土豆", "amount": "1个"},
            {"name": "胡萝卜", "amount": "1根"}, {"name": "咖喱块", "amount": "半盒"},
            {"name": "洋葱", "amount": "半个"}, {"name": "米饭", "amount": "2碗"}
        ], [
            {"stepNo": 1, "content": "鸡肉切块，土豆胡萝卜洋葱切块"},
            {"stepNo": 2, "content": "热油炒洋葱和鸡肉"},
            {"stepNo": 3, "content": "加土豆胡萝卜翻炒"},
            {"stepNo": 4, "content": "加水煮15分钟至软烂"},
            {"stepNo": 5, "content": "关火加咖喱块搅匀，再煮5分钟浇饭"}
        ], "咖喱块关火再加不会结块"),
    ],

    "聚餐": [
        ("烤全鸡", "hard", "90分钟", "4人份", [
            {"name": "三黄鸡", "amount": "1只约1.5kg"}, {"name": "土豆", "amount": "2个"},
            {"name": "胡萝卜", "amount": "1根"}, {"name": "洋葱", "amount": "1个"},
            {"name": "烧烤酱", "amount": "3勺"}, {"name": "橄榄油", "amount": "2勺"},
            {"name": "迷迭香", "amount": "适量"}
        ], [
            {"stepNo": 1, "content": "整鸡洗净，内外抹烧烤酱和橄榄油，腌2小时"},
            {"stepNo": 2, "content": "蔬菜切块铺烤盘底"},
            {"stepNo": 3, "content": "鸡放蔬菜上，撒迷迭香"},
            {"stepNo": 4, "content": "烤箱200°C烤60分钟，中途翻面刷酱"},
            {"stepNo": 5, "content": "静置10分钟后斩件，配烤蔬菜"}
        ], "腌制时间越长越入味"),

        ("水煮牛肉", "medium", "30分钟", "3人份", [
            {"name": "牛肉", "amount": "400g"}, {"name": "豆芽", "amount": "200g"},
            {"name": "莴笋", "amount": "1根"}, {"name": "豆瓣酱", "amount": "2勺"},
            {"name": "干辣椒", "amount": "20个"}, {"name": "花椒", "amount": "2勺"}
        ], [
            {"stepNo": 1, "content": "牛肉切片加蛋清、淀粉腌制"},
            {"stepNo": 2, "content": "豆芽莴笋焯水铺碗底"},
            {"stepNo": 3, "content": "锅中爆香豆瓣酱，加水烧开"},
            {"stepNo": 4, "content": "下牛肉片变色即捞出铺碗上"},
            {"stepNo": 5, "content": "撒干辣椒花椒，浇热油"}
        ], "牛肉要逆纹切，口感更嫩"),
    ],

    "宝宝餐": [
        ("南瓜小米粥", "easy", "30分钟", "1人份", [
            {"name": "南瓜", "amount": "100g"}, {"name": "小米", "amount": "半杯"}
        ], [
            {"stepNo": 1, "content": "南瓜去皮切小丁"},
            {"stepNo": 2, "content": "小米洗净加水煮开"},
            {"stepNo": 3, "content": "加南瓜丁小火熬20分钟至软烂"}
        ], "南瓜本身有甜味，不需加糖"),

        ("蒸蛋羹", "easy", "15分钟", "1人份", [
            {"name": "鸡蛋", "amount": "1个"}, {"name": "温水", "amount": "150ml"},
            {"name": "香油", "amount": "少许"}, {"name": "生抽", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "鸡蛋打散，加温水搅匀"},
            {"stepNo": 2, "content": "过滤气泡"},
            {"stepNo": 3, "content": "盖保鲜膜扎几个孔"},
            {"stepNo": 4, "content": "水开后中火蒸8-10分钟"},
            {"stepNo": 5, "content": "淋生抽和香油"}
        ], "蛋液和水比例1:1.5最嫩"),

        ("蔬菜肉末粥", "medium", "30分钟", "1人份", [
            {"name": "大米", "amount": "半杯"}, {"name": "猪肉末", "amount": "50g"},
            {"name": "胡萝卜", "amount": "半根"}, {"name": "青菜", "amount": "2片"}
        ], [
            {"stepNo": 1, "content": "大米洗净加水煮粥"},
            {"stepNo": 2, "content": "胡萝卜切碎末"},
            {"stepNo": 3, "content": "粥煮至浓稠加肉末和胡萝卜"},
            {"stepNo": 4, "content": "再煮10分钟，加切碎的青菜"},
            {"stepNo": 5, "content": "煮2分钟加少许盐"}
        ], "蔬菜最后放，保持营养"),
    ],

    "烘焙": [
        ("戚风蛋糕", "hard", "60分钟", "1个", [
            {"name": "低筋面粉", "amount": "85g"}, {"name": "鸡蛋", "amount": "5个"},
            {"name": "牛奶", "amount": "40ml"}, {"name": "玉米油", "amount": "40ml"},
            {"name": "白糖", "amount": "60g"}, {"name": "柠檬汁", "amount": "几滴"}
        ], [
            {"stepNo": 1, "content": "蛋黄加牛奶、油搅匀，筛入面粉拌成蛋黄糊"},
            {"stepNo": 2, "content": "蛋白加柠檬汁，分三次加糖打发至硬性发泡"},
            {"stepNo": 3, "content": "蛋白分三次翻拌入蛋黄糊"},
            {"stepNo": 4, "content": "倒入模具震出气泡"},
            {"stepNo": 5, "content": "烤箱150°C烤50分钟，倒扣放凉脱模"}
        ], "蛋白打发和翻拌手法决定成败"),

        ("曲奇饼干", "easy", "40分钟", "30块", [
            {"name": "黄油", "amount": "120g"}, {"name": "糖粉", "amount": "50g"},
            {"name": "低筋面粉", "amount": "180g"}, {"name": "鸡蛋", "amount": "1个"},
            {"name": "盐", "amount": "1g"}
        ], [
            {"stepNo": 1, "content": "黄油软化加糖粉打发至蓬松"},
            {"stepNo": 2, "content": "分次加蛋液打匀"},
            {"stepNo": 3, "content": "筛入低筋面粉和盐，拌成面团"},
            {"stepNo": 4, "content": "装裱花袋挤花"},
            {"stepNo": 5, "content": "烤箱170°C烤15分钟至金黄"}
        ], "黄油要充分软化才能打发"),

        ("提拉米苏", "medium", "30分钟", "4人份", [
            {"name": "马斯卡彭", "amount": "250g"}, {"name": "淡奶油", "amount": "150ml"},
            {"name": "鸡蛋", "amount": "2个"}, {"name": "手指饼干", "amount": "适量"},
            {"name": "浓缩咖啡", "amount": "100ml"}, {"name": "可可粉", "amount": "适量"},
            {"name": "白糖", "amount": "50g"}
        ], [
            {"stepNo": 1, "content": "蛋黄加糖打发至浓稠，加马斯卡彭拌匀"},
            {"stepNo": 2, "content": "淡奶油打发，拌入奶酪糊"},
            {"stepNo": 3, "content": "手指饼干快速蘸咖啡，铺一层"},
            {"stepNo": 4, "content": "铺一层奶酪糊，重复一次"},
            {"stepNo": 5, "content": "冷藏4小时以上，撒可可粉"}
        ], "手指饼干蘸咖啡要快，泡久了会塌"),
    ],

    "苏菜_补充": [
        ("蟹粉狮子头", "hard", "60分钟", "3人份", [
            {"name": "猪肉馅", "amount": "500g"}, {"name": "蟹粉", "amount": "100g"},
            {"name": "马蹄", "amount": "3个"}, {"name": "鸡蛋", "amount": "1个"},
            {"name": "料酒", "amount": "1勺"}, {"name": "白菜叶", "amount": "4片"}
        ], [
            {"stepNo": 1, "content": "肉馅加马蹄碎、蟹粉、鸡蛋搅拌上劲"},
            {"stepNo": 2, "content": "团成大丸子"},
            {"stepNo": 3, "content": "砂锅加高汤烧开，轻轻放入丸子"},
            {"stepNo": 4, "content": "白菜叶盖在丸子上，小火炖45分钟"},
            {"stepNo": 5, "content": "加盐调味"}
        ], "加白菜叶防止丸子煮散"),
    ],

    "闽菜_补充": [
        ("沙茶面", "medium", "20分钟", "2人份", [
            {"name": "面条", "amount": "200g"}, {"name": "沙茶酱", "amount": "2勺"},
            {"name": "虾", "amount": "100g"}, {"name": "豆腐", "amount": "1块"},
            {"name": "青菜", "amount": "适量"}, {"name": "花生酱", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "锅中加水和沙茶酱烧开"},
            {"stepNo": 2, "content": "下豆腐和虾煮3分钟"},
            {"stepNo": 3, "content": "另起锅煮面条捞出"},
            {"stepNo": 4, "content": "面条碗中浇沙茶汤"},
            {"stepNo": 5, "content": "加烫青菜，淋花生酱"}
        ], "沙茶酱是灵魂，不要省"),
    ],

    "粤菜_补充": [
        ("叉烧", "hard", "150分钟", "3人份", [
            {"name": "梅花肉", "amount": "500g"}, {"name": "叉烧酱", "amount": "4勺"},
            {"name": "蜂蜜", "amount": "2勺"}, {"name": "蚝油", "amount": "1勺"},
            {"name": "料酒", "amount": "1勺"}, {"name": "红曲粉", "amount": "少许"}
        ], [
            {"stepNo": 1, "content": "梅花肉切大条，加所有调料腌制4小时以上"},
            {"stepNo": 2, "content": "烤箱预热200°C"},
            {"stepNo": 3, "content": "肉放烤架上，下面接烤盘"},
            {"stepNo": 4, "content": "烤20分钟翻面刷酱，重复3次"},
            {"stepNo": 5, "content": "最后刷蜂蜜烤5分钟至焦糖色，切片"}
        ], "腌制过夜更入味"),

        ("白灼虾", "easy", "10分钟", "2人份", [
            {"name": "基围虾", "amount": "500g"}, {"name": "姜片", "amount": "3片"},
            {"name": "葱段", "amount": "2根"}, {"name": "料酒", "amount": "1勺"},
            {"name": "生抽", "amount": "2勺"}, {"name": "香油", "amount": "1勺"}
        ], [
            {"stepNo": 1, "content": "锅中水烧开，加姜葱料酒"},
            {"stepNo": 2, "content": "虾入锅煮至变红卷曲"},
            {"stepNo": 3, "content": "捞出过冰水"},
            {"stepNo": 4, "content": "蘸料：生抽+姜末+香油"}
        ], "虾变红即捞，过冰水更Q弹"),
    ],
}

# Generate SQL
recipes = []
versions = []
rid = RECIPE_START
vid = VERSION_START

recipe_no_counter = 20260300

for category, dishes in categories.items():
    for title, difficulty, cook_time, serving, ingredients, steps, tips in dishes:
        # Random like/favorite/comment counts
        likes = random.randint(0, 150)
        favs = random.randint(0, 80)
        comments = random.randint(0, 30)

        recipes.append(
            f"INSERT INTO cook_recipes (id, recipe_no, author_id, current_version_id, category_code, "
            f"review_status, publish_status, comment_count, like_count, favorite_count, created_at, updated_at) VALUES "
            f"({rid}, 'R{recipe_no_counter}', {AUTHOR_ID}, {vid}, '{category}', "
            f"'approved', 'published', {comments}, {likes}, {favs}, NOW(), NOW());"
        )

        intro = f"好吃的{title}，家常做法简单上手"

        versions.append(
            f"INSERT INTO cook_recipe_versions (id, recipe_id, author_id, version_no, title, "
            f"cover_media_id, intro, difficulty, cook_time, serving, ingredients_json, steps_json, "
            f"tips_json, status, created_at, updated_at) VALUES "
            f"({vid}, {rid}, {AUTHOR_ID}, 1, '{title}', "
            f"NULL, '{intro}', '{difficulty}', '{cook_time}', '{serving}', "
            f"'{json.dumps(ingredients, ensure_ascii=False)}', "
            f"'{json.dumps(steps, ensure_ascii=False)}', "
            f"'{json.dumps(tips, ensure_ascii=False)}', "
            f"'published', NOW(), NOW());"
        )

        rid += 1
        vid += 1
        recipe_no_counter += 1

# Write SQL file
with open("sql/ry_20260619_seed_100_recipes.sql", "w", encoding="utf-8") as f:
    f.write("-- Seed 100 recipes\n-- Run after checking table structure\n\n")
    f.write("SET NAMES utf8mb4;\n\n")
    f.write("\n".join(recipes))
    f.write("\n\n")
    f.write("\n".join(versions))
    f.write(f"\n\n-- Total: {len(recipes)} recipes\n")

print(f"Generated {len(recipes)} recipes, IDs {RECIPE_START}-{rid-1}, versions {VERSION_START}-{vid-1}")
