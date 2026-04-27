SET NAMES utf8mb4;
USE meituan_recommend;

-- 为了保证 ID 与关联关系稳定，导入前先清理旧数据。
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE order_item;
TRUNCATE TABLE orders;
TRUNCATE TABLE user_behavior;
TRUNCATE TABLE product;
TRUNCATE TABLE merchant;
TRUNCATE TABLE sys_user;
SET FOREIGN_KEY_CHECKS = 1;

DROP TEMPORARY TABLE IF EXISTS tmp_digit_a;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_b;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_c;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_d;
DROP TEMPORARY TABLE IF EXISTS tmp_surname;
DROP TEMPORARY TABLE IF EXISTS tmp_user_tag;
DROP TEMPORARY TABLE IF EXISTS tmp_district;
DROP TEMPORARY TABLE IF EXISTS tmp_cuisine;
DROP TEMPORARY TABLE IF EXISTS tmp_product_template;

CREATE TEMPORARY TABLE tmp_digit_a (
    d TINYINT PRIMARY KEY
);

CREATE TEMPORARY TABLE tmp_digit_b (
    d TINYINT PRIMARY KEY
);

CREATE TEMPORARY TABLE tmp_digit_c (
    d TINYINT PRIMARY KEY
);

CREATE TEMPORARY TABLE tmp_digit_d (
    d TINYINT PRIMARY KEY
);

INSERT INTO tmp_digit_a (d) VALUES
(0),(1),(2),(3),(4),(5),(6),(7),(8),(9);

INSERT INTO tmp_digit_b (d) VALUES
(0),(1),(2),(3),(4),(5),(6),(7),(8),(9);

INSERT INTO tmp_digit_c (d) VALUES
(0),(1),(2),(3),(4),(5),(6),(7),(8),(9);

INSERT INTO tmp_digit_d (d) VALUES
(0),(1),(2),(3),(4),(5),(6),(7),(8),(9);

CREATE TEMPORARY TABLE tmp_surname (
    id INT PRIMARY KEY,
    name VARCHAR(10) NOT NULL
);

INSERT INTO tmp_surname (id, name) VALUES
(1, '张'),
(2, '王'),
(3, '李'),
(4, '刘'),
(5, '陈'),
(6, '杨'),
(7, '赵'),
(8, '黄'),
(9, '周'),
(10, '吴'),
(11, '徐'),
(12, '孙'),
(13, '胡'),
(14, '朱'),
(15, '高'),
(16, '林'),
(17, '何'),
(18, '郭'),
(19, '马'),
(20, '罗');

CREATE TEMPORARY TABLE tmp_user_tag (
    id INT PRIMARY KEY,
    tag VARCHAR(20) NOT NULL
);

INSERT INTO tmp_user_tag (id, tag) VALUES
(1, '吃货'),
(2, '外卖达人'),
(3, '夜宵党'),
(4, '奶茶控'),
(5, '打工人'),
(6, '学生党'),
(7, '早八人'),
(8, '健身党'),
(9, '程序员'),
(10, '辣味爱好者');

CREATE TEMPORARY TABLE tmp_district (
    id INT PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    address VARCHAR(100) NOT NULL
);

INSERT INTO tmp_district (id, name, address) VALUES
(1, '望京', '阜通西大街88号'),
(2, '国贸', '建国门外大街19号'),
(3, '中关村', '中关村大街27号'),
(4, '五道口', '成府路35号'),
(5, '西二旗', '西二旗中路29号'),
(6, '三里屯', '工体北路8号'),
(7, '回龙观', '回龙观西大街111号'),
(8, '天通苑', '立水桥北路33号'),
(9, '亦庄', '荣华南路15号'),
(10, '大望路', '西大望路23号');

CREATE TEMPORARY TABLE tmp_cuisine (
    id INT PRIMARY KEY,
    cuisine_name VARCHAR(30) NOT NULL,
    brand_name VARCHAR(40) NOT NULL,
    merchant_desc VARCHAR(255) NOT NULL
);

INSERT INTO tmp_cuisine (id, cuisine_name, brand_name, merchant_desc) VALUES
(1, '川湘小炒', '川香小馆', '主打现炒下饭菜，口味偏香辣，适合工作日午餐和多人拼单'),
(2, '黄焖鸡米饭', '焖鲜记', '招牌黄焖鸡与砂锅米饭现点现做，出餐稳定、复购率高'),
(3, '猪脚饭卤味', '有饭气猪脚饭', '以隆江猪脚饭和卤味双拼为特色，适合快节奏外卖场景'),
(4, '轻食沙拉', '轻能量沙拉', '低脂高蛋白组合丰富，适合健身、减脂和轻负担用餐'),
(5, '奶茶甜品', '茶语工坊', '奶茶、果饮与甜品齐全，适合下午茶和夜间加餐'),
(6, '咖啡烘焙', '醒神咖啡', '现磨咖啡搭配烘焙甜点，适合早餐和下午提神'),
(7, '日式简餐', '和风食堂', '日式丼饭、咖喱饭与小食搭配，口味清爽稳定'),
(8, '炸鸡汉堡', '咔滋炸鸡堡', '炸鸡汉堡和小食搭配完整，适合夜宵与聚会场景'),
(9, '粥粉面馆', '暖胃粥面', '粥、粉、面和煲仔饭组合丰富，适合早餐与宵夜'),
(10, '麻辣烫冒菜', '热辣冒菜', '麻辣烫、冒菜和小料自由搭配，辣度层次丰富');

CREATE TEMPORARY TABLE tmp_product_template (
    cuisine_id INT NOT NULL,
    slot INT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    description VARCHAR(255) NOT NULL,
    PRIMARY KEY (cuisine_id, slot)
);

INSERT INTO tmp_product_template (cuisine_id, slot, product_name, category, base_price, description) VALUES
(1, 1, '宫保鸡丁盖饭', '川湘小炒', 24.00, '鸡丁滑嫩，花生香脆，酸甜微辣，十分下饭'),
(1, 2, '鱼香肉丝盖饭', '川湘小炒', 23.00, '经典鱼香口味，肉丝与木耳胡萝卜搭配均衡'),
(1, 3, '小炒黄牛肉盖饭', '川湘小炒', 32.00, '黄牛肉现炒入味，辣椒香气足'),
(1, 4, '农家小炒肉盖饭', '川湘小炒', 26.00, '五花肉与辣椒快炒，香辣开胃'),
(1, 5, '麻婆豆腐盖饭', '川湘小炒', 19.00, '豆腐嫩滑，酱香浓郁，口味偏川式'),
(1, 6, '辣椒炒肉套餐', '川湘小炒', 28.00, '瘦肉鲜嫩，辣椒爽脆，适合重口味人群'),
(1, 7, '回锅肉盖饭', '川湘小炒', 25.00, '回锅肉肥而不腻，蒜苗香气浓'),
(1, 8, '酸辣土豆丝', '川湘小炒', 16.00, '爽脆酸辣，适合作为搭配小菜'),
(1, 9, '番茄蛋花汤', '川湘小炒', 9.00, '口感清爽，适合作为套餐汤品'),
(1, 10, '米饭', '川湘小炒', 2.00, '东北大米蒸制，粒粒分明'),

(2, 1, '招牌黄焖鸡米饭', '黄焖鸡米饭', 22.00, '鸡块鲜嫩，酱汁浓郁，米饭吸汁更香'),
(2, 2, '香菇黄焖鸡米饭', '黄焖鸡米饭', 24.00, '香菇与鸡肉搭配，汤汁更有层次'),
(2, 3, '土豆黄焖鸡米饭', '黄焖鸡米饭', 23.00, '土豆软糯入味，经典高频选择'),
(2, 4, '微辣黄焖鸡双拼', '黄焖鸡米饭', 28.00, '鸡肉双拼分量更足，适合大食量用户'),
(2, 5, '黄焖排骨米饭', '黄焖鸡米饭', 29.00, '排骨肉香浓郁，汤汁拌饭口感好'),
(2, 6, '黄焖肥牛米饭', '黄焖鸡米饭', 30.00, '肥牛卷搭配秘制酱汁，入口鲜香'),
(2, 7, '金针菇黄焖鸡', '黄焖鸡米饭', 25.00, '金针菇爽滑，丰富整体口感'),
(2, 8, '凉拌海带丝', '黄焖鸡米饭', 8.00, '清爽开胃，适合作为配菜'),
(2, 9, '酸梅汤', '黄焖鸡米饭', 6.00, '冰爽解腻，适合搭配热食'),
(2, 10, '米饭', '黄焖鸡米饭', 2.00, '蒸制软硬适中，适合浇汁'),

(3, 1, '招牌猪脚饭', '猪脚饭卤味', 24.00, '猪脚软糯入味，肥瘦比例均衡'),
(3, 2, '卤肉双拼饭', '猪脚饭卤味', 26.00, '卤肉与配菜双拼，适合高频午餐'),
(3, 3, '烧鸭拼猪脚饭', '猪脚饭卤味', 29.00, '烧鸭与猪脚组合，口味更丰富'),
(3, 4, '卤蛋猪脚饭', '猪脚饭卤味', 25.00, '在猪脚饭基础上增加卤蛋，营养更足'),
(3, 5, '卤豆腐猪脚饭', '猪脚饭卤味', 24.00, '豆腐吸满卤汁，口感软嫩'),
(3, 6, '梅菜扣肉饭', '猪脚饭卤味', 22.00, '扣肉肥而不腻，梅菜咸香开胃'),
(3, 7, '肉燥饭', '猪脚饭卤味', 18.00, '肉燥细腻，适合作为快捷工作餐'),
(3, 8, '卤鸡腿饭', '猪脚饭卤味', 20.00, '鸡腿入味，分量稳定'),
(3, 9, '老火例汤', '猪脚饭卤味', 7.00, '家常炖汤，口味清淡解腻'),
(3, 10, '可乐', '猪脚饭卤味', 5.00, '冰镇饮品，外卖高频搭配'),

(4, 1, '香煎鸡胸能量碗', '轻食沙拉', 28.00, '鸡胸肉高蛋白，搭配时蔬与谷物'),
(4, 2, '牛肉藜麦沙拉', '轻食沙拉', 34.00, '牛肉与藜麦组合，饱腹感强'),
(4, 3, '金枪鱼荞麦面沙拉', '轻食沙拉', 29.00, '低脂荞麦面搭配金枪鱼，口感清爽'),
(4, 4, '烟熏三文鱼沙拉', '轻食沙拉', 39.00, '三文鱼搭配蔬菜和油醋汁，层次丰富'),
(4, 5, '牛油果鸡蛋沙拉', '轻食沙拉', 27.00, '牛油果绵密，鸡蛋增加饱腹感'),
(4, 6, '西兰花鸡腿肉暖沙拉', '轻食沙拉', 31.00, '热食组合，适合冬季和晚餐场景'),
(4, 7, '全麦鸡肉卷', '轻食沙拉', 22.00, '全麦饼皮包裹鸡肉与蔬菜，携带方便'),
(4, 8, '紫薯酸奶杯', '轻食沙拉', 15.00, '紫薯和酸奶搭配，适合加餐'),
(4, 9, '美式咖啡', '轻食沙拉', 12.00, '轻食常见饮品搭配，清爽提神'),
(4, 10, '鲜榨橙汁', '轻食沙拉', 16.00, '果味清新，适合搭配沙拉'),

(5, 1, '黑糖珍珠奶茶', '奶茶甜品', 16.00, '黑糖风味突出，珍珠软糯Q弹'),
(5, 2, '杨枝甘露', '奶茶甜品', 22.00, '芒果与西柚搭配，清爽不腻'),
(5, 3, '多肉葡萄', '奶茶甜品', 20.00, '葡萄果肉丰富，适合下午茶'),
(5, 4, '芋泥波波奶茶', '奶茶甜品', 18.00, '芋泥绵密，波波口感丰富'),
(5, 5, '茉莉奶绿', '奶茶甜品', 15.00, '茶香清新，甜度适中'),
(5, 6, '生椰拿铁', '奶茶甜品', 21.00, '椰香与咖啡结合，口感顺滑'),
(5, 7, '抹茶红豆冰', '奶茶甜品', 19.00, '抹茶微苦配红豆香甜，层次分明'),
(5, 8, '双皮奶', '奶茶甜品', 12.00, '奶香浓郁，口感细腻'),
(5, 9, '炸鲜奶', '奶茶甜品', 14.00, '外酥里嫩，适合作为加购甜点'),
(5, 10, '红豆芋圆烧仙草', '奶茶甜品', 17.00, '配料丰富，受学生用户欢迎'),

(6, 1, '美式咖啡', '咖啡烘焙', 15.00, '标准浓度，适合日常提神'),
(6, 2, '拿铁', '咖啡烘焙', 18.00, '咖啡与牛奶平衡，口感温和'),
(6, 3, '生椰拿铁', '咖啡烘焙', 21.00, '椰乳香气明显，是高频爆款'),
(6, 4, '焦糖玛奇朵', '咖啡烘焙', 24.00, '焦糖香甜，适合偏甜口用户'),
(6, 5, '榛果拿铁', '咖啡烘焙', 23.00, '坚果风味突出，入口顺滑'),
(6, 6, '巴斯克芝士蛋糕', '咖啡烘焙', 26.00, '奶香浓厚，适合搭配热饮'),
(6, 7, '黄油可颂', '咖啡烘焙', 12.00, '外酥内软，是早餐高频选择'),
(6, 8, '提拉米苏', '咖啡烘焙', 28.00, '口感绵密，带有可可与咖啡香'),
(6, 9, '冰博克拿铁', '咖啡烘焙', 26.00, '奶感更强，适合精品咖啡用户'),
(6, 10, '手冲耶加雪菲', '咖啡烘焙', 32.00, '果酸清晰，适合精品咖啡场景'),

(7, 1, '照烧鸡腿饭', '日式简餐', 26.00, '鸡腿肉鲜嫩多汁，酱香浓郁'),
(7, 2, '肥牛丼', '日式简餐', 29.00, '肥牛卷与洋葱搭配，拌饭感强'),
(7, 3, '鳗鱼饭', '日式简餐', 48.00, '鳗鱼蒲烧风味明显，定位中高客单'),
(7, 4, '咖喱鸡排饭', '日式简餐', 28.00, '日式咖喱搭配鸡排，口味稳定'),
(7, 5, '炸猪排咖喱饭', '日式简餐', 32.00, '炸猪排酥脆，咖喱浓稠'),
(7, 6, '三文鱼寿司卷', '日式简餐', 36.00, '适合轻食和下午餐场景'),
(7, 7, '章鱼小丸子', '日式简餐', 18.00, '日式小食高频加购款'),
(7, 8, '味增汤', '日式简餐', 8.00, '口味清淡，常作为套餐搭配'),
(7, 9, '日式煎饺', '日式简餐', 16.00, '外皮焦香，适合配饭'),
(7, 10, '温泉蛋土豆泥', '日式简餐', 14.00, '绵密顺滑，适合作为加菜'),

(8, 1, '香辣鸡腿堡套餐', '炸鸡汉堡', 25.00, '鸡腿堡搭配小食和饮料，性价比高'),
(8, 2, '双层牛肉堡套餐', '炸鸡汉堡', 32.00, '牛肉分量足，饱腹感强'),
(8, 3, '脆皮炸鸡3块', '炸鸡汉堡', 22.00, '外酥里嫩，适合分享'),
(8, 4, '无骨鸡柳', '炸鸡汉堡', 16.00, '方便食用，是高频加购品'),
(8, 5, '薯条', '炸鸡汉堡', 10.00, '经典搭配，受众广'),
(8, 6, '鸡米花', '炸鸡汉堡', 14.00, '酥香可口，适合下午茶和宵夜'),
(8, 7, '奥尔良烤翅4只', '炸鸡汉堡', 18.00, '甜辣口味平衡，复购率高'),
(8, 8, '可乐', '炸鸡汉堡', 5.00, '套餐常见饮品'),
(8, 9, '冰柠檬茶', '炸鸡汉堡', 8.00, '清爽解腻，搭配炸物效果好'),
(8, 10, '土豆泥', '炸鸡汉堡', 7.00, '绵密细腻，适合作为加购'),

(9, 1, '皮蛋瘦肉粥', '粥粉面馆', 14.00, '早餐高频商品，口味稳妥'),
(9, 2, '鲜虾云吞面', '粥粉面馆', 22.00, '云吞饱满，面条爽滑'),
(9, 3, '牛腩粉', '粥粉面馆', 24.00, '牛腩软烂，汤底浓郁'),
(9, 4, '酸菜肉丝面', '粥粉面馆', 18.00, '酸爽开胃，适合午晚餐'),
(9, 5, '番茄鸡蛋面', '粥粉面馆', 15.00, '家常口味，适合学生和上班族'),
(9, 6, '干炒牛河', '粥粉面馆', 23.00, '锅气足，适合夜宵场景'),
(9, 7, '腊味煲仔饭', '粥粉面馆', 26.00, '饭焦香脆，香味浓郁'),
(9, 8, '虾仁肠粉', '粥粉面馆', 17.00, '肠粉软滑，早餐高频品类'),
(9, 9, '豆浆', '粥粉面馆', 5.00, '早餐常见搭配'),
(9, 10, '茶叶蛋', '粥粉面馆', 3.00, '低价加购商品'),

(10, 1, '招牌冒菜', '麻辣烫冒菜', 26.00, '荤素搭配均衡，辣度适中'),
(10, 2, '牛肉麻辣烫', '麻辣烫冒菜', 29.00, '牛肉片分量足，香辣味浓'),
(10, 3, '番茄麻辣烫', '麻辣烫冒菜', 27.00, '番茄汤底微酸，适合不吃重辣用户'),
(10, 4, '藤椒钵钵鸡', '麻辣烫冒菜', 25.00, '藤椒香气明显，麻感突出'),
(10, 5, '骨汤麻辣烫', '麻辣烫冒菜', 28.00, '骨汤底更温和，适合晚餐'),
(10, 6, '肥牛冒菜', '麻辣烫冒菜', 32.00, '肥牛与时蔬搭配，客单价较高'),
(10, 7, '手工宽粉', '麻辣烫冒菜', 8.00, '高频加料项，口感Q弹'),
(10, 8, '午餐肉', '麻辣烫冒菜', 7.00, '常见荤菜加料，高复购'),
(10, 9, '冰粉', '麻辣烫冒菜', 9.00, '解辣甜品，适合搭配重口味餐品'),
(10, 10, '酸梅汤', '麻辣烫冒菜', 6.00, '冰爽饮品，适合搭配麻辣口味');

INSERT INTO sys_user (
    username, password, nickname, phone, status, create_time, update_time
)
SELECT
    CONCAT('user', LPAD(seq.n, 3, '0')) AS username,
    '123456' AS password,
    CONCAT(tag.tag, surname.name, LPAD(seq.n, 3, '0')) AS nickname,
    CONCAT('13', LPAD(100000000 + seq.n * 731, 9, '0')) AS phone,
    1 AS status,
    DATE_SUB(NOW(), INTERVAL (120 - seq.n) DAY) AS create_time,
    DATE_SUB(NOW(), INTERVAL (120 - seq.n) DAY) AS update_time
FROM (
    SELECT t1.d * 10 + t2.d + 1 AS n
    FROM tmp_digit_a t1
    CROSS JOIN tmp_digit_b t2
    WHERE t1.d * 10 + t2.d < 100
) seq
JOIN tmp_surname surname ON surname.id = MOD(seq.n - 1, 20) + 1
JOIN tmp_user_tag tag ON tag.id = MOD(seq.n - 1, 10) + 1
ORDER BY seq.n;

INSERT INTO merchant (
    name, description, address, phone, status, create_time, update_time
)
SELECT
    CONCAT(
        district.name,
        '·',
        cuisine.brand_name,
        CASE MOD(seq.n - 1, 5)
            WHEN 0 THEN '旗舰店'
            WHEN 1 THEN '精选店'
            WHEN 2 THEN '厨房'
            WHEN 3 THEN '小馆'
            ELSE '专门店'
        END
    ) AS name,
    CONCAT(cuisine.merchant_desc, '，平均出餐约25分钟，适合工作日午餐、晚餐和夜宵场景。') AS description,
    CONCAT('北京市', district.name, district.address) AS address,
    CONCAT('15', LPAD(200000000 + seq.n * 521, 9, '0')) AS phone,
    1 AS status,
    DATE_SUB(NOW(), INTERVAL (90 - seq.n) DAY) AS create_time,
    DATE_SUB(NOW(), INTERVAL (90 - seq.n) DAY) AS update_time
FROM (
    SELECT t1.d * 10 + t2.d + 1 AS n
    FROM tmp_digit_a t1
    CROSS JOIN tmp_digit_b t2
    WHERE t1.d * 10 + t2.d < 50
) seq
JOIN tmp_cuisine cuisine ON cuisine.id = FLOOR((seq.n - 1) / 5) + 1
JOIN tmp_district district ON district.id = MOD(seq.n * 3 - 1, 10) + 1
ORDER BY seq.n;

INSERT INTO product (
    merchant_id, name, category, price, sales, status, description, image_url, create_time, update_time
)
SELECT
    m.id AS merchant_id,
    template.product_name AS name,
    template.category AS category,
    ROUND(template.base_price + MOD(m.id - 1, 5) * 1.20 + MOD(template.slot, 3) * 0.50, 2) AS price,
    80 + MOD(m.id * template.slot * 19, 900) AS sales,
    1 AS status,
    CONCAT(template.description, '，由', m.name, '现点现做。') AS description,
    CONCAT('https://img.example.com/takeout/', LPAD(m.id, 3, '0'), '_', LPAD(template.slot, 2, '0'), '.jpg') AS image_url,
    DATE_SUB(NOW(), INTERVAL (60 - m.id) DAY) AS create_time,
    DATE_SUB(NOW(), INTERVAL (60 - m.id) DAY) AS update_time
FROM merchant m
JOIN tmp_product_template template ON template.cuisine_id = FLOOR((m.id - 1) / 5) + 1
ORDER BY m.id, template.slot;

INSERT INTO user_behavior (
    user_id, item_id, item_type, behavior_type, source, create_time
)
SELECT
    MOD(seq.n - 1, 100) + 1 AS user_id,
    CASE
        WHEN MOD(seq.n, 10) = 0 THEN
            MOD(MOD(seq.n - 1, 100), 10) * 50 + MOD(seq.n * 7 + (MOD(seq.n - 1, 100) + 1) * 3, 15) + 1
        WHEN MOD(seq.n, 5) = 0 THEN
            MOD(MOD(MOD(seq.n - 1, 100), 10) + 1, 10) * 50 + MOD(seq.n * 11 + (MOD(seq.n - 1, 100) + 1) * 5, 25) + 1
        ELSE
            MOD(MOD(seq.n - 1, 100), 10) * 50 + MOD(seq.n * 13 + (MOD(seq.n - 1, 100) + 1) * 7, 50) + 1
    END AS item_id,
    'product' AS item_type,
    CASE
        WHEN MOD(seq.n, 10) = 0 THEN 'buy'
        WHEN MOD(seq.n, 5) = 0 THEN 'like'
        ELSE 'click'
    END AS behavior_type,
    CASE MOD(seq.n, 4)
        WHEN 0 THEN 'app'
        WHEN 1 THEN 'mini_program'
        WHEN 2 THEN 'h5'
        ELSE 'app'
    END AS source,
    DATE_ADD(
        DATE_SUB(CURDATE(), INTERVAL MOD(seq.n, 30) DAY),
        INTERVAL CASE MOD(seq.n, 4)
            WHEN 0 THEN 480 + MOD(seq.n * 7, 90)
            WHEN 1 THEN 690 + MOD(seq.n * 11, 120)
            WHEN 2 THEN 1050 + MOD(seq.n * 13, 120)
            ELSE 1320 + MOD(seq.n * 5, 60)
        END MINUTE
    ) AS create_time
FROM (
    SELECT t1.d * 1000 + t2.d * 100 + t3.d * 10 + t4.d + 1 AS n
    FROM tmp_digit_a t1
    CROSS JOIN tmp_digit_b t2
    CROSS JOIN tmp_digit_c t3
    CROSS JOIN tmp_digit_d t4
    WHERE t1.d * 1000 + t2.d * 100 + t3.d * 10 + t4.d < 5000
) seq
ORDER BY seq.n;

DROP TEMPORARY TABLE IF EXISTS tmp_digit_a;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_b;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_c;
DROP TEMPORARY TABLE IF EXISTS tmp_digit_d;
DROP TEMPORARY TABLE IF EXISTS tmp_surname;
DROP TEMPORARY TABLE IF EXISTS tmp_user_tag;
DROP TEMPORARY TABLE IF EXISTS tmp_district;
DROP TEMPORARY TABLE IF EXISTS tmp_cuisine;
DROP TEMPORARY TABLE IF EXISTS tmp_product_template;

SELECT 'sys_user' AS table_name, COUNT(*) AS total_count FROM sys_user
UNION ALL
SELECT 'merchant', COUNT(*) FROM merchant
UNION ALL
SELECT 'product', COUNT(*) FROM product
UNION ALL
SELECT 'user_behavior', COUNT(*) FROM user_behavior;
