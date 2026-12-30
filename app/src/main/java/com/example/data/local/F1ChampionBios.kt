package com.example.data.local

import com.example.data.model.ChampionLegendBio

object F1ChampionBios {
    val allBios: Map<String, ChampionLegendBio> = listOf(
        ChampionLegendBio("hamilton", "刘易斯·汉密尔顿", "Lewis Hamilton", "英国", 7, listOf(2008, 2014, 2015, 2017, 2018, 2019, 2020), "混动王朝", "历史胜场/杆位双料第一", 105, 104, 202,
            "七届世界冠军得主，F1历史上最具影响力的超级巨星之一。汉密尔顿几乎改写了现代F1的全部核心纪录：105场分站胜利、104个杆位、202次登台。他将极致的轮胎保护技巧与冷冽的雨战天赋融为一体，在银箭王朝时代铸就六冠传奇。"),
        ChampionLegendBio("schumacher", "迈克尔·舒马赫", "Michael Schumacher", "德国", 7, listOf(1994, 1995, 2000, 2001, 2002, 2003, 2004), "红色王朝", "现代体能与精密治队鼻祖", 91, 68, 155,
            "定义了“车王”一词的德国传奇。从贝纳通两连冠到携手罗斯·布朗与让·托德重塑马拉内罗辉煌，舒马赫史无前例地完成法拉利五连冠伟业。他将职业体能训练、数据工程与极致好胜心带入F1，深刻改变了这项运动。"),
        ChampionLegendBio("fangio", "胡安·曼努埃尔·方吉奥", "Juan Manuel Fangio", "阿根廷", 5, listOf(1951, 1954, 1955, 1956, 1957), "黄金拓荒", "历史最高胜率 47% 神话", 24, 29, 35,
            "在几乎没有安全带与缓冲墙的1950年代，阿根廷大师“El Maestro”凭无与伦比的机械柔和感代表四支不同车队夺得五座世界冠军。其参赛51场赢下24场的惊人胜率至今仍无人能及。"),
        ChampionLegendBio("verstappen", "马克斯·维斯塔潘", "Max Verstappen", "荷兰", 4, listOf(2021, 2022, 2023, 2024), "地面效应", "单季19胜统治机器", 63, 40, 112,
            "最年轻分站冠军纪录保持者，当代赛道绝对统治者。以犀利晚刹车、超凡控车本能和零妥协的战斗精神著称，2023年RB19赛季19胜震撼历史，2024年逆风卫冕达成四连冠伟业。"),
        ChampionLegendBio("vettel", "塞巴斯蒂安·维特尔", "Sebastian Vettel", "德国", 4, listOf(2010, 2011, 2012, 2013), "V8尾期", "最年轻四冠王纪录", 53, 57, 122,
            "红牛青春风暴的代表人物，23岁即加冕最年轻世界冠军，并在V8时代末期创下九连胜与四连冠奇迹。维特尔热爱F1历史、富有幽默感与正义感，是全球车迷最喜爱的传奇之一。"),
        ChampionLegendBio("prost", "阿兰·普罗斯特", "Alain Prost", "法国", 4, listOf(1985, 1986, 1989, 1993), "涡轮纪元", "极度理性的“教授”", 51, 33, 106,
            "绰号“教授（Le Professeur）”，普罗斯特以细腻流畅的驾驶风格、恐怖的机械保护能力和精算师般的冠军策略闻名。他与塞纳的队友争霸成为F1史上最伟大的巅峰对决。"),
        ChampionLegendBio("senna", "埃尔顿·塞纳", "Ayrton Senna", "巴西", 3, listOf(1988, 1990, 1991), "涡轮黄金", "永恒的巴西车神", 41, 65, 80,
            "F1灵魂图腾。塞纳在排位赛的极限狂飙与暴雨中的神迹控车（如1984摩纳哥、1993多宁顿公园首圈连超四车）超越了体育本身，激励了后世无数世界冠军。"),
        ChampionLegendBio("lauda", "尼基·劳达", "Niki Lauda", "奥地利", 3, listOf(1975, 1977, 1984), "烈火重生", "钢铁意志计算机", 25, 24, 54,
            "拥有“电脑”美誉的奥地利理性大师。1976年在纽伯格林遭遇烈火重伤仅六周便神奇复出，并于次年再夺冠军；1984年更以0.5分奇迹击败普罗斯特加冕第三冠。"),
        ChampionLegendBio("stewart", "杰基·斯图尔特", "Jackie Stewart", "英国", 3, listOf(1969, 1971, 1973), "安全革命", "飞翔的苏格兰人", 27, 17, 43,
            "不仅三度称霸赛场，更是F1安全革命的伟大先驱。目睹诸多挚友离世后，斯图尔特顶住阻力推动了护栏、防火服与专业医疗队的普及，拯救了无数车手生命。"),
        ChampionLegendBio("piquet", "尼尔森·皮奎特", "Nelson Piquet", "巴西", 3, listOf(1981, 1983, 1987), "涡轮时代", "机智幽默三冠大师", 23, 24, 60,
            "性格不羁却头脑极其清醒的巴西传奇。在竞争极其惨烈的1980年代力克劳达、普罗斯特、曼塞尔等群雄三夺世界冠军，也是首位驾驶涡轮引擎夺冠的车手。"),
        ChampionLegendBio("brabham", "杰克·布拉汉姆", "Jack Brabham", "澳大利亚", 3, listOf(1959, 1960, 1966), "引擎革命", "自造赛车夺冠唯一人", 14, 13, 31,
            "澳大利亚“黑杰克”既是顶级车手又是天才工程师，1966年驾驶自己设计的Brabham BT19夺得世界冠军，至今是F1历史上前无古人后无来者的壮举。"),
        ChampionLegendBio("alonso", "费尔南多·阿隆索", "Fernando Alonso", "西班牙", 2, listOf(2005, 2006), "V10/V8", "400场不老战神", 32, 22, 106,
            "西班牙骄傲，终结舒马赫法拉利王朝的硬汉。极佳的起步、防守与长青巅峰状态让他在步入四十岁后仍活跃于围场最前线，出场突破400场史无前例。"),
        ChampionLegendBio("hakkinen", "米卡·哈基宁", "Mika Häkkinen", "芬兰", 2, listOf(1998, 1999), "世纪交替", "芬兰飞人", 20, 26, 51,
            "迈克尔·舒马赫唯一亲口承认“最令我敬畏的对手”。1995年重伤昏迷后顽强复出，凭借冷静速度两度登顶世界之巅。"),
        ChampionLegendBio("clark", "吉姆·克拉克", "Jim Clark", "英国", 2, listOf(1963, 1965), "莲花黄金", "纯粹天赋天花板", 25, 33, 32,
            "羞涩低调的苏格兰农场主，赛道上却拥有出神入化的控车天赋。以历史级的温柔油门与精准走线征服全球车迷，也是莲花车队黄金时代的灵魂。"),
        ChampionLegendBio("g_hill", "格雷厄姆·希尔", "Graham Hill", "英国", 2, listOf(1962, 1968), "英伦绅士", "唯一赛车三冠王", 14, 13, 36,
            "五夺摩纳哥大奖赛赢得“摩纳哥先生”美誉，更是迄今唯一包揽F1摩纳哥、勒芒24小时与印第500“赛车三冠王”满贯的伟大车手。"),
        ChampionLegendBio("fittipaldi", "埃默森·菲蒂帕尔迪", "Emerson Fittipaldi", "巴西", 2, listOf(1972, 1974), "七十年代", "桑巴赛车先锋", 14, 6, 35,
            "第一位巴西F1世界冠军，为莲花与迈凯伦先后捧杯，并跨界斩获两届印第500大赛桂冠。"),
        ChampionLegendBio("ascari", "阿尔贝托·阿斯卡里", "Alberto Ascari", "意大利", 2, listOf(1952, 1953), "跃马初辉", "法拉利首位世界冠军", 13, 14, 17,
            "连续两季几乎以碾压姿态驾驶法拉利500夺冠，仍是法拉利历史上最后一位意大利籍车手总冠军。"),
        ChampionLegendBio("norris", "兰多·诺里斯", "Lando Norris", "英国", 1, listOf(2025), "新时代", "木瓜橙领军之王", 11, 16, 40,
            "2019年升入迈凯伦后历经六年蛰伏终成正果，2024年助车队重夺阔别26年的车队冠，2025年乘胜追击成功加冕个人首座F1车手世界冠军。"),
        ChampionLegendBio("antonelli", "基米·安东内利", "Kimi Antonelli", "意大利", 1, listOf(2026), "2026新规", "银箭超新星冠军", 7, 8, 19,
            "梅赛德斯倾力培养的意大利天才，2025年以18岁之龄接棒汉密尔顿，仅用两个赛季便在2026新规元年力克群雄登顶世界冠军，成为意大利半个多世纪后首位冠军。"),
        ChampionLegendBio("rosberg", "尼科·罗斯伯格", "Nico Rosberg", "德国", 1, listOf(2016), "混动双雄", "精密自律破局者", 23, 30, 57,
            "为了击败天赋逆天的队友汉密尔顿，2016年他倾注全部身心细节打磨，如愿夺冠追随父亲脚步成为第二对父子冠军，随后潇洒退役。"),
        ChampionLegendBio("button", "简森·巴顿", "Jenson Button", "英国", 1, listOf(2009), "布朗奇迹", "雨战与丝滑之王", 15, 8, 50,
            "2009年随临危重组的布朗GP上演赛车史上最美童话。驾驶如丝绸般顺滑，擅长多变湿地策略判断。"),
        ChampionLegendBio("raikkonen", "基米·莱科宁", "Kimi Räikkönen", "芬兰", 1, listOf(2007), "冰人传奇", "跃马迄今最后车手冠", 21, 18, 103,
            "“别管我，我知道自己在做什么！”少言寡语却拥有惊人纯粹速度，2007年为法拉利惊险捧起至今最后一座车手总冠军奖杯。"),
        ChampionLegendBio("j_villeneuve", "雅克·维伦纽夫", "Jacques Villeneuve", "加拿大", 1, listOf(1997), "九十年代", "印第/F1双冠悍将", 11, 13, 23,
            "传奇吉尔斯·维伦纽夫之子，敢于在极限弯角贴身强硬超车，1997年力挫舒马赫加冕。"),
        ChampionLegendBio("d_hill", "戴蒙·希尔", "Damon Hill", "英国", 1, listOf(1996), "九十年代", "父子冠军传承", 22, 20, 42,
            "31岁才完成F1首秀的大器晚成典范，成功承接父亲格雷厄姆·希尔的衣钵成就唯一父子冠军传奇。"),
        ChampionLegendBio("mansell", "奈杰尔·曼塞尔", "Nigel Mansell", "英国", 1, listOf(1992), "主动悬架", "热血“英国雄狮”", 31, 32, 59,
            "极具观赏性的进攻狂魔，历经无数悲情磨难终于在1992年驾驭FW14B登顶世界之巅。"),
        ChampionLegendBio("rosberg_sr", "凯凯·罗斯伯格", "Keke Rosberg", "芬兰", 1, listOf(1982), "涡轮初兴", "无畏芬兰初代飞人", 5, 5, 17,
            "以狂野侧滑驾驶风格与超凡心理素质称霸混沌的1982赛季，为芬兰赛车点亮第一颗星。"),
        ChampionLegendBio("jones", "阿兰·琼斯", "Alan Jones", "澳大利亚", 1, listOf(1980), "八十年代", "威廉姆斯奠基冠军", 12, 6, 24,
            "作风刚猛的澳洲硬汉，为威廉姆斯车队赢得历史上第一座世界冠军奖杯。"),
        ChampionLegendBio("scheckter", "乔迪·谢克特", "Jody Scheckter", "南非", 1, listOf(1979), "七十年代", "非洲唯一世界冠军", 10, 3, 33,
            "从狂野新人蜕变为冷静老将，1979年为法拉利赢得随后二十年内的最后一座车手总冠军。"),
        ChampionLegendBio("andretti", "马里奥·安德雷蒂", "Mario Andretti", "美国", 1, listOf(1978), "地面效应", "全能赛车皇帝", 12, 18, 19,
            "囊括F1、印第500与戴通纳500冠军的全能神话，驾驭革命性莲花79称霸1978年。"),
        ChampionLegendBio("hunt", "詹姆斯·亨特", "James Hunt", "英国", 1, listOf(1976), "经典宿敌", "不羁浪子传奇", 10, 14, 23,
            "1976年与劳达在极致危险与大雨中演绎了F1史上最动人心魄的争冠史诗（电影《极速风流》原型）。"),
        ChampionLegendBio("rindt", "约亨·林特", "Jochen Rindt", "奥地利", 1, listOf(1970), "莲花时代", "唯一追授世界冠军", 6, 10, 13,
            "速度令人屏息的奥地利天才，在蒙扎遭遇不幸后，因此前领先积分无人能及而被追授1970年冠军。"),
        ChampionLegendBio("hulme", "丹尼·休姆", "Denny Hulme", "新西兰", 1, listOf(1967), "六十年代", "沉默稳健“大熊”", 8, 1, 33,
            "新西兰历史上唯一的F1世界冠军，以极其可靠的赛道节奏赢得1967年桂冠。"),
        ChampionLegendBio("surtees", "约翰·瑟蒂斯", "John Surtees", "英国", 1, listOf(1964), "跨界神话", "两轮四轮双料王", 6, 8, 24,
            "横跨摩托车与汽车赛车史的终极神话：同时拥有四次500cc MotoGP总冠军与一次F1世界冠军。"),
        ChampionLegendBio("p_hill", "菲尔·希尔", "Phil Hill", "美国", 1, listOf(1961), "鲨鱼鼻时代", "美国本土首位冠军", 3, 6, 16,
            "驾驶法拉利经典156“鲨鱼鼻”赛车夺冠，也是迄今唯一在美国本土出生的F1世界冠军。"),
        ChampionLegendBio("hawthorn", "迈克·霍桑", "Mike Hawthorn", "英国", 1, listOf(1958), "五十年代", "英国首位世界冠军", 3, 4, 18,
            "常系蝴蝶结上阵的英伦绅士，开启了英国车手在F1历史上璀璨的夺冠传统。"),
        ChampionLegendBio("farina", "朱塞佩·法里纳", "Giuseppe Farina", "意大利", 1, listOf(1950), "F1元年", "历史第一位世界冠军", 5, 5, 20,
            "1950年赢下银石揭幕战并最终登顶，他的名字永远镌刻在F1世界锦标赛历史第一行。"),
    ).associateBy { it.championId }

    val multiTimeChampions: List<ChampionLegendBio>
        get() = allBios.values
            .filter { it.totalTitles >= 2 }
            .sortedWith(compareByDescending<ChampionLegendBio> { it.totalTitles }.thenByDescending { it.careerWins })

    val allLegendsSorted: List<ChampionLegendBio>
        get() = allBios.values
            .sortedWith(compareByDescending<ChampionLegendBio> { it.totalTitles }.thenByDescending { it.careerWins })

    fun findBio(championId: String): ChampionLegendBio =
        allBios[championId] ?: allBios.getValue("hamilton")
}
