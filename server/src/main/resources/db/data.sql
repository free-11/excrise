-- ============================================
-- 内置动作库种子数据（幂等：已存在则跳过）
-- ============================================

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃卧推', 'Barbell Bench Press', '力量', '胸', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃卧推' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃卧推', 'Dumbbell Bench Press', '力量', '胸', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃卧推' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '上斜杠铃卧推', 'Incline Barbell Press', '力量', '胸', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '上斜杠铃卧推' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃飞鸟', 'Dumbbell Fly', '力量', '胸', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃飞鸟' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索夹胸', 'Cable Crossover', '力量', '胸', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索夹胸' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '双杠臂屈伸', 'Dips', '力量', '胸', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '双杠臂屈伸' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '引体向上', 'Pull-Up', '力量', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '引体向上' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '高位下拉', 'Lat Pulldown', '力量', '背', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '高位下拉' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃划船', 'Barbell Row', '力量', '背', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃划船' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '坐姿绳索划船', 'Seated Cable Row', '力量', '背', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '坐姿绳索划船' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '单臂哑铃划船', 'One-Arm Dumbbell Row', '力量', '背', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '单臂哑铃划船' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃深蹲', 'Barbell Squat', '力量', '腿', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃深蹲' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腿举', 'Leg Press', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腿举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '罗马尼亚硬拉', 'Romanian Deadlift', '力量', '腿', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '罗马尼亚硬拉' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腿屈伸', 'Leg Extension', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腿屈伸' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腿弯举', 'Leg Curl', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腿弯举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '箭步蹲', 'Lunge', '力量', '腿', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '箭步蹲' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃推举', 'Overhead Press', '力量', '肩', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃推举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃推举', 'Dumbbell Shoulder Press', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃推举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃侧平举', 'Lateral Raise', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃侧平举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '面拉', 'Face Pull', '力量', '肩', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '面拉' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃弯举', 'Barbell Curl', '力量', '臂', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃弯举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃弯举', 'Dumbbell Curl', '力量', '臂', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃弯举' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索下压', 'Triceps Pushdown', '力量', '臂', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索下压' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '窄距卧推', 'Close-Grip Bench Press', '力量', '臂', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '窄距卧推' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '平板支撑', 'Plank', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '平板支撑' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '卷腹', 'Crunch', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '卷腹' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '悬垂举腿', 'Hanging Leg Raise', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '悬垂举腿' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '俄罗斯转体', 'Russian Twist', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '俄罗斯转体' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '硬拉', 'Deadlift', '力量', '全身', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '硬拉' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '高翻', 'Power Clean', '力量', '全身', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '高翻' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '壶铃摆荡', 'Kettlebell Swing', '力量', '全身', '壶铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '壶铃摆荡' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '波比跳', 'Burpee', '力量', '全身', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '波比跳' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '臀桥', 'Glute Bridge', '力量', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '臀桥' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '杠铃臀推', 'Barbell Hip Thrust', '力量', '臀', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '杠铃臀推' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '跑步机跑步', 'Treadmill Running', '有氧', '全身', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '跑步机跑步' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '户外跑步', 'Outdoor Running', '有氧', '全身', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '户外跑步' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '动感单车', 'Spinning', '有氧', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '动感单车' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '椭圆机', 'Elliptical', '有氧', '全身', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '椭圆机' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '跳绳', 'Jump Rope', '有氧', '全身', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '跳绳' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '划船机', 'Rowing Machine', '有氧', '全身', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '划船机' AND is_custom = 0);

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '胸部拉伸', 'Chest Stretch', '拉伸', '胸', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '胸部拉伸' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腘绳肌拉伸', 'Hamstring Stretch', '拉伸', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腘绳肌拉伸' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '髋屈肌拉伸', 'Hip Flexor Stretch', '拉伸', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '髋屈肌拉伸' AND is_custom = 0);
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '下背部拉伸', 'Lower Back Stretch', '拉伸', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '下背部拉伸' AND is_custom = 0);

-- ============================================
-- 内置动作部位数据：主部位(muscle_group) + 次要部位(muscle_secondary, 逗号分隔)
-- 参考 wger / exerciseDB 的做法：一个动作可绑定多个部位，区分主次
-- 幂等修正（INSERT 不更新已有行，需 UPDATE 补齐/纠正）
-- ============================================
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '杠铃卧推' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '哑铃卧推' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '上斜杠铃卧推' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩' WHERE name = '哑铃飞鸟' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '绳索夹胸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '臂,肩' WHERE name = '双杠臂屈伸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '引体向上' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂' WHERE name = '高位下拉' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '杠铃划船' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '坐姿绳索划船' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '单臂哑铃划船' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '杠铃深蹲' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀' WHERE name = '腿举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,背' WHERE name = '罗马尼亚硬拉' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = NULL WHERE name = '腿屈伸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀' WHERE name = '腿弯举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '箭步蹲' AND is_custom = 0;
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂,核心' WHERE name = '杠铃推举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂,核心' WHERE name = '哑铃推举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '肩', muscle_secondary = NULL WHERE name = '哑铃侧平举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '背,臂' WHERE name = '面拉' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '杠铃弯举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '哑铃弯举' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '绳索下压' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '胸,肩' WHERE name = '窄距卧推' AND is_custom = 0;
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '肩' WHERE name = '平板支撑' AND is_custom = 0;
UPDATE exercises SET muscle_group = '核心', muscle_secondary = NULL WHERE name = '卷腹' AND is_custom = 0;
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '臂,肩' WHERE name = '悬垂举腿' AND is_custom = 0;
UPDATE exercises SET muscle_group = '核心', muscle_secondary = NULL WHERE name = '俄罗斯转体' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '腿,臀,核心' WHERE name = '硬拉' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '背,肩,核心' WHERE name = '高翻' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿,核心' WHERE name = '壶铃摆荡' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '核心,臂' WHERE name = '波比跳' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿,核心' WHERE name = '臀桥' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '杠铃臀推' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '核心' WHERE name = '跑步机跑步' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '核心' WHERE name = '户外跑步' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀' WHERE name = '动感单车' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '椭圆机' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臂,核心' WHERE name = '跳绳' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '腿,臂,核心' WHERE name = '划船机' AND is_custom = 0;
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '臂,肩' WHERE name = '胸部拉伸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀' WHERE name = '腘绳肌拉伸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '髋屈肌拉伸' AND is_custom = 0;
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臀,腿' WHERE name = '下背部拉伸' AND is_custom = 0;

-- ============================================
-- 动作库扩充批次 2（45 → 104）：按区块追加
-- 每动作 2 条语句：INSERT(幂等) + UPDATE(主/次部位)
-- ============================================

-- ---- 力量·胸（+5） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '下斜杠铃卧推', 'Decline Barbell Press', '力量', '胸', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '下斜杠铃卧推' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '下斜杠铃卧推' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '上斜哑铃飞鸟', 'Incline Dumbbell Fly', '力量', '胸', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '上斜哑铃飞鸟' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩' WHERE name = '上斜哑铃飞鸟' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '蝴蝶机夹胸', 'Pec Deck Fly', '力量', '胸', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '蝴蝶机夹胸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩' WHERE name = '蝴蝶机夹胸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '器械推胸', 'Machine Chest Press', '力量', '胸', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '器械推胸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '器械推胸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '俯卧撑', 'Push-Up', '力量', '胸', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '俯卧撑' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂,核心' WHERE name = '俯卧撑' AND is_custom = 0;

-- ---- 力量·背（+6） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '耸肩', 'Shrug', '力量', '背', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '耸肩' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '肩' WHERE name = '耸肩' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '山羊挺身', 'Back Extension', '力量', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '山羊挺身' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臀,腿' WHERE name = '山羊挺身' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '早安式', 'Good Morning', '力量', '背', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '早安式' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臀,腿' WHERE name = '早安式' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '直臂下压', 'Straight-Arm Pulldown', '力量', '背', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '直臂下压' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '胸,核心' WHERE name = '直臂下压' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '反向划船', 'Inverted Row', '力量', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '反向划船' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '反向划船' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '窄握反手引体', 'Chin-Up', '力量', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '窄握反手引体' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = '窄握反手引体' AND is_custom = 0;

-- ---- 力量·肩（+6，补后束） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '俯身飞鸟', 'Bent-Over Rear Delt Raise', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '俯身飞鸟' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '背' WHERE name = '俯身飞鸟' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '反向飞鸟', 'Reverse Pec Deck Fly', '力量', '肩', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '反向飞鸟' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '背' WHERE name = '反向飞鸟' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哑铃前平举', 'Dumbbell Front Raise', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哑铃前平举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '胸' WHERE name = '哑铃前平举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '阿诺德推举', 'Arnold Press', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '阿诺德推举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂,核心' WHERE name = '阿诺德推举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索侧平举', 'Cable Lateral Raise', '力量', '肩', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索侧平举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂' WHERE name = '绳索侧平举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '单臂哑铃推举', 'Single-Arm Dumbbell Press', '力量', '肩', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '单臂哑铃推举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂,核心' WHERE name = '单臂哑铃推举' AND is_custom = 0;

-- ---- 力量·臂（+6） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '锤式弯举', 'Hammer Curl', '力量', '臂', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '锤式弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '前臂' WHERE name = '锤式弯举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '牧师凳弯举', 'Preacher Curl', '力量', '臂', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '牧师凳弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '前臂' WHERE name = '牧师凳弯举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '集中弯举', 'Concentration Curl', '力量', '臂', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '集中弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '集中弯举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '仰卧臂屈伸', 'Skull Crusher', '力量', '臂', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '仰卧臂屈伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '仰卧臂屈伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '反握弯举', 'Reverse Curl', '力量', '臂', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '反握弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '前臂' WHERE name = '反握弯举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '钻石俯卧撑', 'Diamond Push-Up', '力量', '臂', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '钻石俯卧撑' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '胸,肩' WHERE name = '钻石俯卧撑' AND is_custom = 0;

-- ---- 力量·腿（+6，含新增"小腿"部位） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '站姿提踵', 'Standing Calf Raise', '力量', '小腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '站姿提踵' AND is_custom = 0);
UPDATE exercises SET muscle_group = '小腿', muscle_secondary = NULL WHERE name = '站姿提踵' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '坐姿提踵', 'Seated Calf Raise', '力量', '小腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '坐姿提踵' AND is_custom = 0);
UPDATE exercises SET muscle_group = '小腿', muscle_secondary = NULL WHERE name = '坐姿提踵' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '保加利亚分腿蹲', 'Bulgarian Split Squat', '力量', '腿', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '保加利亚分腿蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '保加利亚分腿蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '哈克深蹲', 'Hack Squat', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '哈克深蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀' WHERE name = '哈克深蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '高脚杯深蹲', 'Goblet Squat', '力量', '腿', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '高脚杯深蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '高脚杯深蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '前蹲', 'Front Squat', '力量', '腿', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '前蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '核心,臀' WHERE name = '前蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腿内收肌夹板', 'Machine Adduction', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腿内收肌夹板' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = NULL WHERE name = '腿内收肌夹板' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '深蹲跳', 'Jump Squat', '力量', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '深蹲跳' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '深蹲跳' AND is_custom = 0;

-- ---- 力量·核心（+6） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '侧平板', 'Side Plank', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '侧平板' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '臀' WHERE name = '侧平板' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '死虫', 'Dead Bug', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '死虫' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = NULL WHERE name = '死虫' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '仰卧举腿', 'Lying Leg Raise', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '仰卧举腿' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '臀' WHERE name = '仰卧举腿' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '下斜卷腹', 'Decline Crunch', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '下斜卷腹' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = NULL WHERE name = '下斜卷腹' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索卷腹', 'Cable Crunch', '力量', '核心', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索卷腹' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = NULL WHERE name = '绳索卷腹' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '登山者', 'Mountain Climber', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '登山者' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '腿,肩' WHERE name = '登山者' AND is_custom = 0;

-- ---- 力量·臀（+3） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '单腿臀桥', 'Single-Leg Glute Bridge', '力量', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '单腿臀桥' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿,核心' WHERE name = '单腿臀桥' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '站姿髋外展', 'Standing Hip Abduction', '力量', '臀', '弹力带', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '站姿髋外展' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '站姿髋外展' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '驴踢', 'Donkey Kick', '力量', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '驴踢' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '核心' WHERE name = '驴踢' AND is_custom = 0;

-- ---- 力量·前臂（+2，新增部位） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '腕弯举', 'Wrist Curl', '力量', '前臂', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '腕弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '前臂', muscle_secondary = NULL WHERE name = '腕弯举' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '反向腕弯举', 'Reverse Wrist Curl', '力量', '前臂', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '反向腕弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '前臂', muscle_secondary = NULL WHERE name = '反向腕弯举' AND is_custom = 0;

-- ---- 力量·功能性/全身（+4） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '开合跳', 'Jumping Jack', '力量', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '开合跳' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臂,核心' WHERE name = '开合跳' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '靠墙静蹲', 'Wall Sit', '力量', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '靠墙静蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '核心' WHERE name = '靠墙静蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '跳箱', 'Box Jump', '力量', '腿', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '跳箱' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '跳箱' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '爬行', 'Bear Crawl', '力量', '全身', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '爬行' AND is_custom = 0);
UPDATE exercises SET muscle_group = '全身', muscle_secondary = '臂,核心' WHERE name = '爬行' AND is_custom = 0;

-- ---- 有氧（+5） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '游泳', 'Swimming', '有氧', '全身', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '游泳' AND is_custom = 0);
UPDATE exercises SET muscle_group = '全身', muscle_secondary = '臂,背,核心' WHERE name = '游泳' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '爬楼机', 'Stair Climber', '有氧', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '爬楼机' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '爬楼机' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, tracking_type, muscle_group, equipment, is_custom)
SELECT '跑步机爬坡', 'Treadmill Incline Walk', '有氧', 'duration', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '跑步机爬坡' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心', tracking_type = 'duration'
WHERE name = '跑步机爬坡' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '战绳', 'Battle Ropes', '有氧', '全身', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '战绳' AND is_custom = 0);
UPDATE exercises SET muscle_group = '全身', muscle_secondary = '臂,核心' WHERE name = '战绳' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '高抬腿', 'High Knees', '有氧', '全身', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '高抬腿' AND is_custom = 0);
UPDATE exercises SET muscle_group = '全身', muscle_secondary = '核心' WHERE name = '高抬腿' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '弹力带划船', 'Band Row', '有氧', '背', '弹力带', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '弹力带划船' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂' WHERE name = '弹力带划船' AND is_custom = 0;

-- ---- 拉伸（+8） ----
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '肩颈拉伸', 'Neck Stretch', '拉伸', '肩', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '肩颈拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = NULL WHERE name = '肩颈拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '小腿拉伸', 'Calf Stretch', '拉伸', '小腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '小腿拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '小腿', muscle_secondary = NULL WHERE name = '小腿拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '股四头肌拉伸', 'Quadriceps Stretch', '拉伸', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '股四头肌拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = NULL WHERE name = '股四头肌拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '臀大肌拉伸', 'Glute Stretch', '拉伸', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '臀大肌拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '臀大肌拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '肩部拉伸', 'Shoulder Stretch', '拉伸', '肩', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '肩部拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '背' WHERE name = '肩部拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '肱三头肌拉伸', 'Triceps Stretch', '拉伸', '臂', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '肱三头肌拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '肩' WHERE name = '肱三头肌拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '猫式伸展', 'Cat-Cow Stretch', '拉伸', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '猫式伸展' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '核心' WHERE name = '猫式伸展' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '大腿内侧拉伸', 'Adductor Stretch', '拉伸', '腿', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '大腿内侧拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = NULL WHERE name = '大腿内侧拉伸' AND is_custom = 0;

-- ============================================
-- 动作库扩充批次 3（105 → 122）：补充常用自由重量、器械与恢复动作
-- ============================================

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '上斜哑铃卧推', 'Incline Dumbbell Press', '力量', '胸', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '上斜哑铃卧推' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '上斜哑铃卧推' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '下斜哑铃卧推', 'Decline Dumbbell Press', '力量', '胸', '哑铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '下斜哑铃卧推' AND is_custom = 0);
UPDATE exercises SET muscle_group = '胸', muscle_secondary = '肩,臂' WHERE name = '下斜哑铃卧推' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT 'T杠划船', 'T-Bar Row', '力量', '背', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = 'T杠划船' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂,核心' WHERE name = 'T杠划船' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '胸托划船', 'Chest-Supported Row', '力量', '背', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '胸托划船' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臂' WHERE name = '胸托划船' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '相扑硬拉', 'Sumo Deadlift', '力量', '臀', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '相扑硬拉' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿,背,核心' WHERE name = '相扑硬拉' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '史密斯深蹲', 'Smith Machine Squat', '力量', '腿', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '史密斯深蹲' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '史密斯深蹲' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '臀中肌侧抬腿', 'Side-Lying Hip Abduction', '力量', '臀', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '臀中肌侧抬腿' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '臀中肌侧抬腿' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '器械髋外展', 'Hip Abduction Machine', '力量', '臀', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '器械髋外展' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臀', muscle_secondary = '腿' WHERE name = '器械髋外展' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '器械肩推', 'Machine Shoulder Press', '力量', '肩', '器械', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '器械肩推' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '臂,核心' WHERE name = '器械肩推' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '直立划船', 'Upright Row', '力量', '肩', '杠铃', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '直立划船' AND is_custom = 0);
UPDATE exercises SET muscle_group = '肩', muscle_secondary = '背,臂' WHERE name = '直立划船' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索过顶臂屈伸', 'Cable Overhead Triceps Extension', '力量', '臂', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索过顶臂屈伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = '肩' WHERE name = '绳索过顶臂屈伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '绳索弯举', 'Cable Curl', '力量', '臂', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '绳索弯举' AND is_custom = 0);
UPDATE exercises SET muscle_group = '臂', muscle_secondary = NULL WHERE name = '绳索弯举' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '健腹轮', 'Ab Wheel Rollout', '力量', '核心', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '健腹轮' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '肩,臂' WHERE name = '健腹轮' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '帕洛夫抗旋', 'Pallof Press', '力量', '核心', '绳索', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '帕洛夫抗旋' AND is_custom = 0);
UPDATE exercises SET muscle_group = '核心', muscle_secondary = '肩' WHERE name = '帕洛夫抗旋' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '健走', 'Brisk Walking', '有氧', '腿', '其他', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '健走' AND is_custom = 0);
UPDATE exercises SET muscle_group = '腿', muscle_secondary = '臀,核心' WHERE name = '健走' AND is_custom = 0;

INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '儿童式拉伸', 'Child Pose', '拉伸', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '儿童式拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '臀' WHERE name = '儿童式拉伸' AND is_custom = 0;
INSERT INTO exercises (name, name_en, category, muscle_group, equipment, is_custom)
SELECT '眼镜蛇式拉伸', 'Cobra Stretch', '拉伸', '背', '自重', 0
WHERE NOT EXISTS (SELECT 1 FROM exercises WHERE name = '眼镜蛇式拉伸' AND is_custom = 0);
UPDATE exercises SET muscle_group = '背', muscle_secondary = '核心' WHERE name = '眼镜蛇式拉伸' AND is_custom = 0;

UPDATE exercises SET tracking_type = CASE WHEN category = '有氧' THEN 'cardio' WHEN category = '拉伸' THEN 'stretch' ELSE 'strength' END
WHERE is_custom = 0 AND (
      (category = '有氧' AND (tracking_type IS NULL OR tracking_type = '' OR tracking_type = 'strength'))
   OR (category = '拉伸' AND (tracking_type IS NULL OR tracking_type = '' OR tracking_type = 'strength'))
   OR (category NOT IN ('有氧', '拉伸') AND (tracking_type IS NULL OR tracking_type = ''))
);

-- Recording profile is action-specific: hide fields that do not make sense for the movement.
UPDATE exercises SET tracking_type = 'reps' WHERE is_custom = 0 AND name IN (
    '双杠臂屈伸', '引体向上', '卷腹', '悬垂举腿', '俄罗斯转体', '波比跳', '臀桥',
    '俯卧撑', '山羊挺身', '反向划船', '窄握反手引体', '钻石俯卧撑', '深蹲跳',
    '死虫', '仰卧举腿', '下斜卷腹', '单腿臀桥', '驴踢', '跳箱',
    '臀中肌侧抬腿', '健腹轮'
);
UPDATE exercises SET tracking_type = 'duration' WHERE is_custom = 0 AND name IN (
    '平板支撑', '侧平板', '靠墙静蹲', '登山者', '开合跳', '爬行',
    '爬楼机', '跑步机爬坡', '战绳', '高抬腿'
);
UPDATE exercises SET category = '力量', tracking_type = 'strength'
WHERE is_custom = 0 AND name = '弹力带划船';

-- ============================================
-- 动作库扩充批次 4（122 → 300）：健身房常见动作与器械变式
-- ============================================

INSERT INTO exercises
    (name, name_en, category, tracking_type, muscle_group, muscle_secondary, equipment, is_custom)
SELECT seed.name, seed.name_en, seed.category, seed.tracking_type,
       seed.muscle_group, seed.muscle_secondary, seed.equipment, 0
FROM (
    SELECT '史密斯平板卧推' AS name, 'Smith Machine Bench Press' AS name_en, '力量' AS category, 'strength' AS tracking_type, '胸' AS muscle_group, '肩,臂' AS muscle_secondary, '器械' AS equipment
    UNION ALL SELECT '史密斯上斜卧推', 'Smith Machine Incline Press', '力量', 'strength', '胸', '肩,臂', '器械'
    UNION ALL SELECT '史密斯下斜卧推', 'Smith Machine Decline Press', '力量', 'strength', '胸', '肩,臂', '器械'
    UNION ALL SELECT '上斜器械推胸', 'Incline Chest Press Machine', '力量', 'strength', '胸', '肩,臂', '器械'
    UNION ALL SELECT '泡沫轴胸椎放松', 'Thoracic Spine Foam Roll', '拉伸', 'stretch', '背', '胸,肩', '其他'
    UNION ALL SELECT '单臂器械推胸', 'Single-Arm Machine Chest Press', '力量', 'strength', '胸', '肩,臂', '器械'
    UNION ALL SELECT '单臂绳索夹胸', 'Single-Arm Cable Fly', '力量', 'strength', '胸', '肩,核心', '绳索'
    UNION ALL SELECT '低位绳索夹胸', 'Low Cable Fly', '力量', 'strength', '胸', '肩', '绳索'
    UNION ALL SELECT '高位绳索夹胸', 'High Cable Fly', '力量', 'strength', '胸', '肩', '绳索'
    UNION ALL SELECT '跑步机慢走热身', 'Treadmill Warm-Up Walk', '热身', 'duration', '全身', '腿,核心', '器械'
    UNION ALL SELECT '地板杠铃卧推', 'Barbell Floor Press', '力量', 'strength', '胸', '臂,肩', '杠铃'
    UNION ALL SELECT '哑铃地板卧推', 'Dumbbell Floor Press', '力量', 'strength', '胸', '臂,肩', '哑铃'
    UNION ALL SELECT '哑铃窄距卧推', 'Dumbbell Close-Grip Press', '力量', 'strength', '胸', '臂,肩', '哑铃'
    UNION ALL SELECT '单车轻松骑行热身', 'Easy Bike Warm-Up', '热身', 'duration', '腿', '臀', '器械'
    UNION ALL SELECT '划船机轻划热身', 'Easy Rowing Warm-Up', '热身', 'duration', '全身', '背,腿,臂', '器械'
    UNION ALL SELECT '宽距俯卧撑', 'Wide Push-Up', '力量', 'reps', '胸', '肩,臂', '自重'
    UNION ALL SELECT '上斜俯卧撑', 'Incline Push-Up', '力量', 'reps', '胸', '肩,臂', '自重'
    UNION ALL SELECT '下斜俯卧撑', 'Decline Push-Up', '力量', 'reps', '胸', '肩,臂', '自重'
    UNION ALL SELECT '器械双杠臂屈伸', 'Assisted Dip Machine', '力量', 'strength', '胸', '臂,肩', '器械'
    UNION ALL SELECT '原地慢跑热身', 'Jog in Place Warm-Up', '热身', 'duration', '全身', '腿,核心', '自重'

    UNION ALL SELECT '宽握高位下拉', 'Wide-Grip Lat Pulldown', '力量', 'strength', '背', '臂', '绳索'
    UNION ALL SELECT '窄握高位下拉', 'Close-Grip Lat Pulldown', '力量', 'strength', '背', '臂', '绳索'
    UNION ALL SELECT '反握高位下拉', 'Underhand Lat Pulldown', '力量', 'strength', '背', '臂', '绳索'
    UNION ALL SELECT '单臂高位下拉', 'Single-Arm Lat Pulldown', '力量', 'strength', '背', '臂,核心', '绳索'
    UNION ALL SELECT 'V把高位下拉', 'V-Bar Lat Pulldown', '力量', 'strength', '背', '臂', '绳索'
    UNION ALL SELECT '辅助引体向上', 'Assisted Pull-Up', '力量', 'strength', '背', '臂', '器械'
    UNION ALL SELECT '对握引体向上', 'Neutral-Grip Pull-Up', '力量', 'reps', '背', '臂,核心', '自重'
    UNION ALL SELECT '宽握引体向上', 'Wide-Grip Pull-Up', '力量', 'reps', '背', '臂,核心', '自重'
    UNION ALL SELECT '器械坐姿划船', 'Seated Row Machine', '力量', 'strength', '背', '臂', '器械'
    UNION ALL SELECT '单臂器械划船', 'Single-Arm Machine Row', '力量', 'strength', '背', '臂,核心', '器械'
    UNION ALL SELECT '单臂绳索划船', 'Single-Arm Cable Row', '力量', 'strength', '背', '臂,核心', '绳索'
    UNION ALL SELECT '跪姿单臂下拉', 'Kneeling Single-Arm Pulldown', '力量', 'strength', '背', '臂,核心', '绳索'
    UNION ALL SELECT '哑铃上拉', 'Dumbbell Pullover', '力量', 'strength', '背', '胸,臂', '哑铃'
    UNION ALL SELECT '泡沫轴背阔肌放松', 'Lat Foam Roll', '拉伸', 'stretch', '背', '肩,臂', '其他'
    UNION ALL SELECT '潘德雷划船', 'Pendlay Row', '力量', 'strength', '背', '臂,核心', '杠铃'
    UNION ALL SELECT '反握杠铃划船', 'Underhand Barbell Row', '力量', 'strength', '背', '臂,核心', '杠铃'
    UNION ALL SELECT '开合步热身', 'Step Jack Warm-Up', '热身', 'reps', '全身', '腿,臂', '自重'
    UNION ALL SELECT '双臂哑铃划船', 'Two-Arm Dumbbell Row', '力量', 'strength', '背', '臂,核心', '哑铃'
    UNION ALL SELECT '上斜凳哑铃划船', 'Incline Bench Dumbbell Row', '力量', 'strength', '背', '臂', '哑铃'
    UNION ALL SELECT '地雷管划船', 'Landmine Row', '力量', 'strength', '背', '臂,核心', '杠铃'
    UNION ALL SELECT '史密斯划船', 'Smith Machine Row', '力量', 'strength', '背', '臂,核心', '器械'
    UNION ALL SELECT '杠铃架上硬拉', 'Rack Pull', '力量', 'strength', '背', '臀,腿,核心', '杠铃'
    UNION ALL SELECT '高抬腿行进', 'Marching High Knees', '热身', 'reps', '全身', '腿,核心', '自重'
    UNION ALL SELECT '后踢腿跑', 'Butt Kicks', '热身', 'duration', '腿', '臀,小腿', '自重'
    UNION ALL SELECT '自重深蹲热身', 'Bodyweight Squat Warm-Up', '热身', 'reps', '腿', '臀,核心', '自重'

    UNION ALL SELECT '坐姿杠铃推举', 'Seated Barbell Shoulder Press', '力量', 'strength', '肩', '臂,核心', '杠铃'
    UNION ALL SELECT '站姿哑铃推举', 'Standing Dumbbell Shoulder Press', '力量', 'strength', '肩', '臂,核心', '哑铃'
    UNION ALL SELECT '坐姿阿诺德推举', 'Seated Arnold Press', '力量', 'strength', '肩', '臂', '哑铃'
    UNION ALL SELECT '史密斯肩推', 'Smith Machine Shoulder Press', '力量', 'strength', '肩', '臂', '器械'
    UNION ALL SELECT '地雷管肩推', 'Landmine Shoulder Press', '力量', 'strength', '肩', '胸,臂,核心', '杠铃'
    UNION ALL SELECT '单臂地雷管推举', 'Single-Arm Landmine Press', '力量', 'strength', '肩', '胸,臂,核心', '杠铃'
    UNION ALL SELECT '器械侧平举', 'Lateral Raise Machine', '力量', 'strength', '肩', NULL, '器械'
    UNION ALL SELECT '单臂绳索侧平举', 'Single-Arm Cable Lateral Raise', '力量', 'strength', '肩', NULL, '绳索'
    UNION ALL SELECT '交替反向箭步热身', 'Alternating Reverse Lunge Warm-Up', '热身', 'reps', '腿', '臀,核心', '自重'
    UNION ALL SELECT '毛毛虫爬行', 'Inchworm', '热身', 'reps', '全身', '肩,核心,腿', '自重'
    UNION ALL SELECT '手臂前后绕环', 'Arm Circles', '热身', 'reps', '肩', '胸,背', '自重'
    UNION ALL SELECT '弹力带肩部绕环', 'Band Shoulder Pass-Through', '热身', 'reps', '肩', '胸,背', '弹力带'
    UNION ALL SELECT '弹力带拉开', 'Band Pull-Apart', '热身', 'reps', '肩', '背', '弹力带'
    UNION ALL SELECT '反向蝴蝶机', 'Reverse Pec Deck', '力量', 'strength', '肩', '背', '器械'
    UNION ALL SELECT '绳索反向飞鸟', 'Cable Reverse Fly', '力量', 'strength', '肩', '背', '绳索'
    UNION ALL SELECT '胸托哑铃反向飞鸟', 'Chest-Supported Rear Delt Fly', '力量', 'strength', '肩', '背', '哑铃'
    UNION ALL SELECT '弹力带面拉', 'Band Face Pull', '力量', 'strength', '肩', '背,臂', '弹力带'
    UNION ALL SELECT '绳索肩外旋', 'Cable External Rotation', '力量', 'strength', '肩', NULL, '绳索'
    UNION ALL SELECT '弹力带肩外旋', 'Band External Rotation', '热身', 'reps', '肩', '背', '弹力带'
    UNION ALL SELECT '泡沫轴臀肌放松', 'Glute Foam Roll', '拉伸', 'stretch', '臀', '腿', '其他'

    UNION ALL SELECT 'EZ杠弯举', 'EZ-Bar Curl', '力量', 'strength', '臂', '前臂', '杠铃'
    UNION ALL SELECT '墙面滑臂', 'Wall Slide', '热身', 'reps', '肩', '背', '自重'
    UNION ALL SELECT '肩胛俯卧撑', 'Scapular Push-Up', '热身', 'reps', '肩', '胸,背', '自重'
    UNION ALL SELECT '上斜哑铃弯举', 'Incline Dumbbell Curl', '力量', 'strength', '臂', '前臂', '哑铃'
    UNION ALL SELECT '蜘蛛弯举', 'Spider Curl', '力量', 'strength', '臂', '前臂', '哑铃'
    UNION ALL SELECT '交替哑铃弯举', 'Alternating Dumbbell Curl', '力量', 'strength', '臂', '前臂', '哑铃'
    UNION ALL SELECT '交叉锤式弯举', 'Cross-Body Hammer Curl', '力量', 'strength', '臂', '前臂', '哑铃'
    UNION ALL SELECT '绳索锤式弯举', 'Rope Hammer Curl', '力量', 'strength', '臂', '前臂', '绳索'
    UNION ALL SELECT '器械牧师凳弯举', 'Machine Preacher Curl', '力量', 'strength', '臂', '前臂', '器械'
    UNION ALL SELECT '器械肱二头肌弯举', 'Biceps Curl Machine', '力量', 'strength', '臂', '前臂', '器械'
    UNION ALL SELECT '肩胛引体', 'Scapular Pull-Up', '热身', 'reps', '肩', '背,臂', '自重'
    UNION ALL SELECT '单臂绳索弯举', 'Single-Arm Cable Curl', '力量', 'strength', '臂', '前臂', '绳索'
    UNION ALL SELECT '轻重量面拉', 'Light Face Pull Warm-Up', '热身', 'reps', '肩', '背,臂', '绳索'
    UNION ALL SELECT '胸椎旋转', 'Thoracic Rotation', '热身', 'reps', '背', '核心,肩', '自重'
    UNION ALL SELECT '贝叶斯绳索弯举', 'Bayesian Cable Curl', '力量', 'strength', '臂', '前臂', '绳索'
    UNION ALL SELECT '四足跪姿胸椎旋转', 'Quadruped Thoracic Rotation', '热身', 'reps', '背', '核心,肩', '自重'
    UNION ALL SELECT 'V把绳索下压', 'V-Bar Triceps Pushdown', '力量', 'strength', '臂', NULL, '绳索'
    UNION ALL SELECT '直杆绳索下压', 'Straight-Bar Triceps Pushdown', '力量', 'strength', '臂', NULL, '绳索'
    UNION ALL SELECT '反握绳索下压', 'Reverse-Grip Triceps Pushdown', '力量', 'strength', '臂', '前臂', '绳索'
    UNION ALL SELECT '单臂绳索下压', 'Single-Arm Cable Pushdown', '力量', 'strength', '臂', NULL, '绳索'
    UNION ALL SELECT '前后摆腿', 'Front-to-Back Leg Swing', '热身', 'reps', '腿', '臀,核心', '自重'
    UNION ALL SELECT '单臂哑铃过顶臂屈伸', 'Single-Arm Dumbbell Triceps Extension', '力量', 'strength', '臂', '肩', '哑铃'
    UNION ALL SELECT '双手哑铃过顶臂屈伸', 'Two-Hand Dumbbell Triceps Extension', '力量', 'strength', '臂', '肩', '哑铃'
    UNION ALL SELECT '侧向摆腿', 'Lateral Leg Swing', '热身', 'reps', '腿', '臀,核心', '自重'
    UNION ALL SELECT '窄距俯卧撑', 'Close-Grip Push-Up', '力量', 'reps', '臂', '胸,肩', '自重'
    UNION ALL SELECT '凳上臂屈伸', 'Bench Dip', '力量', 'reps', '臂', '胸,肩', '自重'
    UNION ALL SELECT '器械臂屈伸', 'Triceps Dip Machine', '力量', 'strength', '臂', '胸,肩', '器械'
    UNION ALL SELECT '哑铃臂屈伸后摆', 'Dumbbell Triceps Kickback', '力量', 'strength', '臂', '肩', '哑铃'
    UNION ALL SELECT '绳索臂屈伸后摆', 'Cable Triceps Kickback', '力量', 'strength', '臂', '肩', '绳索'
    UNION ALL SELECT '泡沫轴腘绳肌放松', 'Hamstring Foam Roll', '拉伸', 'stretch', '腿', '臀', '其他'

    UNION ALL SELECT '髋关节绕环', 'Hip Circles', '热身', 'reps', '臀', '腿,核心', '自重'
    UNION ALL SELECT '踝关节绕环', 'Ankle Circles', '热身', 'reps', '小腿', '腿', '自重'
    UNION ALL SELECT '世界最佳拉伸', 'Worlds Greatest Stretch', '热身', 'reps', '全身', '腿,臀,背,肩', '自重'
    UNION ALL SELECT '臀桥激活', 'Glute Bridge Activation', '热身', 'reps', '臀', '腿,核心', '自重'
    UNION ALL SELECT '哑铃深蹲', 'Dumbbell Squat', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '相扑高脚杯深蹲', 'Sumo Goblet Squat', '力量', 'strength', '腿', '臀', '哑铃'
    UNION ALL SELECT '史密斯前蹲', 'Smith Machine Front Squat', '力量', 'strength', '腿', '臀,核心', '器械'
    UNION ALL SELECT '窄站距腿举', 'Narrow-Stance Leg Press', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '宽站距腿举', 'Wide-Stance Leg Press', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '单腿腿举', 'Single-Leg Press', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '弹力带蚌式开合', 'Banded Clamshell', '热身', 'reps', '臀', '腿', '弹力带'
    UNION ALL SELECT '钟摆深蹲', 'Pendulum Squat', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '腰带深蹲', 'Belt Squat', '力量', 'strength', '腿', '臀,核心', '器械'
    UNION ALL SELECT '弹力带怪兽走', 'Band Monster Walk', '热身', 'reps', '臀', '腿,核心', '弹力带'
    UNION ALL SELECT '行走箭步蹲', 'Walking Lunge', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '反向箭步蹲', 'Reverse Lunge', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '前向箭步蹲', 'Forward Lunge', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '侧向箭步蹲', 'Lateral Lunge', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '泡沫轴小腿放松', 'Calf Foam Roll', '拉伸', 'stretch', '小腿', NULL, '其他'
    UNION ALL SELECT '箱式登阶', 'Box Step-Up', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '史密斯保加利亚分腿蹲', 'Smith Bulgarian Split Squat', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '俯卧腿弯举', 'Lying Leg Curl', '力量', 'strength', '腿', NULL, '器械'
    UNION ALL SELECT '坐姿腿弯举', 'Seated Leg Curl', '力量', 'strength', '腿', NULL, '器械'
    UNION ALL SELECT '站姿单腿弯举', 'Standing Single-Leg Curl', '力量', 'strength', '腿', NULL, '器械'
    UNION ALL SELECT '北欧腿弯举', 'Nordic Hamstring Curl', '力量', 'reps', '腿', '臀,核心', '自重'
    UNION ALL SELECT '瑞士球腿弯举', 'Swiss Ball Leg Curl', '力量', 'reps', '腿', '臀,核心', '其他'
    UNION ALL SELECT '单腿腿屈伸', 'Single-Leg Extension', '力量', 'strength', '腿', NULL, '器械'
    UNION ALL SELECT '哑铃罗马尼亚硬拉', 'Dumbbell Romanian Deadlift', '力量', 'strength', '腿', '臀,背,核心', '哑铃'
    UNION ALL SELECT '单腿罗马尼亚硬拉', 'Single-Leg Romanian Deadlift', '力量', 'strength', '腿', '臀,核心', '哑铃'
    UNION ALL SELECT '史密斯罗马尼亚硬拉', 'Smith Romanian Deadlift', '力量', 'strength', '腿', '臀,背', '器械'
    UNION ALL SELECT '器械臀推', 'Hip Thrust Machine', '力量', 'strength', '臀', '腿,核心', '器械'
    UNION ALL SELECT '史密斯臀推', 'Smith Machine Hip Thrust', '力量', 'strength', '臀', '腿,核心', '器械'
    UNION ALL SELECT '哑铃臀推', 'Dumbbell Hip Thrust', '力量', 'strength', '臀', '腿,核心', '哑铃'
    UNION ALL SELECT '绳索髋铰链', 'Cable Pull-Through', '力量', 'strength', '臀', '腿,背', '绳索'
    UNION ALL SELECT '绳索臀部后踢', 'Cable Glute Kickback', '力量', 'strength', '臀', '腿', '绳索'
    UNION ALL SELECT '器械臀部后踢', 'Glute Kickback Machine', '力量', 'strength', '臀', '腿', '器械'
    UNION ALL SELECT '器械髋内收', 'Hip Adduction Machine', '力量', 'strength', '腿', '臀', '器械'
    UNION ALL SELECT '绳索髋外展', 'Cable Hip Abduction', '力量', 'strength', '臀', '腿', '绳索'
    UNION ALL SELECT '青蛙泵', 'Frog Pump', '力量', 'reps', '臀', '腿,核心', '自重'
    UNION ALL SELECT '站姿器械提踵', 'Standing Calf Raise Machine', '力量', 'strength', '小腿', NULL, '器械'
    UNION ALL SELECT '骑驴提踵', 'Donkey Calf Raise', '力量', 'strength', '小腿', NULL, '器械'
    UNION ALL SELECT '腿举机提踵', 'Leg Press Calf Raise', '力量', 'strength', '小腿', NULL, '器械'
    UNION ALL SELECT '史密斯提踵', 'Smith Machine Calf Raise', '力量', 'strength', '小腿', NULL, '器械'

    UNION ALL SELECT '悬垂屈膝举腿', 'Hanging Knee Raise', '力量', 'reps', '核心', '臂', '自重'
    UNION ALL SELECT '罗马椅举腿', 'Captains Chair Leg Raise', '力量', 'reps', '核心', NULL, '器械'
    UNION ALL SELECT '反向卷腹', 'Reverse Crunch', '力量', 'reps', '核心', NULL, '自重'
    UNION ALL SELECT '自行车卷腹', 'Bicycle Crunch', '力量', 'reps', '核心', NULL, '自重'
    UNION ALL SELECT 'V字两头起', 'V-Up', '力量', 'reps', '核心', NULL, '自重'
    UNION ALL SELECT '仰卧起坐', 'Sit-Up', '力量', 'reps', '核心', NULL, '自重'
    UNION ALL SELECT '负重仰卧起坐', 'Weighted Sit-Up', '力量', 'strength', '核心', NULL, '其他'
    UNION ALL SELECT '中空支撑', 'Hollow Body Hold', '力量', 'duration', '核心', NULL, '自重'
    UNION ALL SELECT '鸟狗式', 'Bird Dog', '力量', 'reps', '核心', '背,臀', '自重'
    UNION ALL SELECT '绳索伐木', 'Cable Wood Chop', '力量', 'strength', '核心', '肩,背', '绳索'
    UNION ALL SELECT '弹力带侧向走', 'Lateral Band Walk', '热身', 'reps', '臀', '腿,核心', '弹力带'
    UNION ALL SELECT '弓步转体', 'Lunge with Rotation', '热身', 'reps', '全身', '腿,臀,核心', '自重'
    UNION ALL SELECT '器械卷腹', 'Abdominal Crunch Machine', '力量', 'strength', '核心', NULL, '器械'
    UNION ALL SELECT '负重侧屈', 'Weighted Side Bend', '力量', 'strength', '核心', NULL, '哑铃'
    UNION ALL SELECT '健身球卷腹', 'Stability Ball Crunch', '力量', 'reps', '核心', NULL, '其他'

    UNION ALL SELECT '农夫行走', 'Farmers Walk', '力量', 'strength', '全身', '前臂,核心', '哑铃'
    UNION ALL SELECT '雪橇推行', 'Sled Push', '力量', 'strength', '全身', '腿,臀,核心', '器械'
    UNION ALL SELECT '雪橇拖行', 'Sled Pull', '力量', 'strength', '全身', '腿,背,核心', '器械'
    UNION ALL SELECT '药球砸地', 'Medicine Ball Slam', '力量', 'reps', '全身', '肩,核心', '其他'
    UNION ALL SELECT '墙球深蹲抛投', 'Wall Ball Shot', '力量', 'reps', '全身', '腿,肩,核心', '其他'
    UNION ALL SELECT '跪姿踝关节拉伸', 'Kneeling Ankle Stretch', '拉伸', 'stretch', '小腿', '腿', '自重'
    UNION ALL SELECT '哑铃高翻推举', 'Dumbbell Clean and Press', '力量', 'strength', '全身', '肩,腿,核心', '哑铃'
    UNION ALL SELECT '土耳其起立', 'Turkish Get-Up', '力量', 'strength', '全身', '肩,核心,臀', '壶铃'

    UNION ALL SELECT '空气阻力自行车', 'Air Bike', '有氧', 'cardio', '全身', '腿,臂,核心', '器械'
    UNION ALL SELECT '卧式健身车', 'Recumbent Bike', '有氧', 'cardio', '腿', '臀', '器械'
    UNION ALL SELECT '滑雪机', 'Ski Erg', '有氧', 'cardio', '全身', '背,臂,核心', '器械'
    UNION ALL SELECT '台阶机', 'Step Machine', '有氧', 'cardio', '腿', '臀,核心', '器械'
    UNION ALL SELECT '跑步机快走', 'Treadmill Power Walk', '有氧', 'cardio', '腿', '臀,核心', '器械'
    UNION ALL SELECT '跑步机冲刺', 'Treadmill Sprint', '有氧', 'cardio', '腿', '臀,核心', '器械'
    UNION ALL SELECT '椭圆机间歇训练', 'Elliptical Intervals', '有氧', 'cardio', '全身', '腿,臂', '器械'

    UNION ALL SELECT '背阔肌拉伸', 'Lat Stretch', '拉伸', 'stretch', '背', '肩,臂', '自重'
    UNION ALL SELECT '门框胸部拉伸', 'Doorway Chest Stretch', '拉伸', 'stretch', '胸', '肩', '自重'
    UNION ALL SELECT '上斜方肌拉伸', 'Upper Trapezius Stretch', '拉伸', 'stretch', '肩', '背', '自重'
    UNION ALL SELECT '肩胛提肌拉伸', 'Levator Scapulae Stretch', '拉伸', 'stretch', '肩', '背', '自重'
    UNION ALL SELECT '手腕屈肌拉伸', 'Wrist Flexor Stretch', '拉伸', 'stretch', '前臂', NULL, '自重'
    UNION ALL SELECT '手腕伸肌拉伸', 'Wrist Extensor Stretch', '拉伸', 'stretch', '前臂', NULL, '自重'
    UNION ALL SELECT '鸽子式拉伸', 'Pigeon Pose', '拉伸', 'stretch', '臀', '腿', '自重'
    UNION ALL SELECT '90/90髋部拉伸', '90/90 Hip Stretch', '拉伸', 'stretch', '臀', '腿', '自重'
    UNION ALL SELECT '踝关节背屈拉伸', 'Ankle Dorsiflexion Stretch', '拉伸', 'stretch', '小腿', '腿', '自重'
    UNION ALL SELECT '泡沫轴股四头肌放松', 'Quadriceps Foam Roll', '拉伸', 'stretch', '腿', NULL, '其他'
) seed
WHERE NOT EXISTS (
    SELECT 1 FROM exercises existing
    WHERE existing.name = seed.name AND existing.is_custom = 0
);

-- The library is organized by workout phase; recording behavior remains in tracking_type.
UPDATE exercises SET category = '训练'
WHERE is_custom = 0 AND category IN ('力量', '有氧');
