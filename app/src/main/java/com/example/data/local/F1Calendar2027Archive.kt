package com.example.data.local

import com.example.data.model.CalendarRound
import com.example.data.model.SessionScheduleItem

object F1Calendar2027Archive {
    const val SEASON_YEAR = 2027
    const val PRE_SEASON_TESTING = "季前测试：2027年2月24日–2月27日 · 巴林萨基尔"

    private fun standardWeekend(
        friDate: String,
        satDate: String,
        sunDate: String,
        fp1: String,
        fp2: String,
        fp3: String,
        quali: String,
        race: String,
    ): List<SessionScheduleItem> = listOf(
        SessionScheduleItem("一练 FP1", friDate, fp1),
        SessionScheduleItem("二练 FP2", friDate, fp2),
        SessionScheduleItem("三练 FP3", satDate, fp3),
        SessionScheduleItem("排位赛 Q", satDate, quali),
        SessionScheduleItem("正赛 RACE", sunDate, race, isRace = true),
    )

    private fun sprintWeekend(
        friDate: String,
        satDate: String,
        sunDate: String,
        fp1: String,
        sq: String,
        sprint: String,
        quali: String,
        race: String,
    ): List<SessionScheduleItem> = listOf(
        SessionScheduleItem("一练 FP1", friDate, fp1),
        SessionScheduleItem("冲刺排位 SQ", friDate, sq, isSprint = true),
        SessionScheduleItem("冲刺赛 SPRINT", satDate, sprint, isSprint = true),
        SessionScheduleItem("排位赛 Q", satDate, quali),
        SessionScheduleItem("正赛 RACE", sunDate, race, isRace = true),
    )

    val rounds: List<CalendarRound> = listOf(
        CalendarRound(1, "巴林大奖赛", "Bahrain Grand Prix", "3月12日–14日", true, "揭幕战", "bahrain", "23:00",
            sprintWeekend("3月12日", "3月13日", "3月14日", "19:30", "23:00", "20:00", "00:00*", "23:00")),
        CalendarRound(2, "沙特阿拉伯大奖赛", "Saudi Arabian Grand Prix", "3月19日–21日", false, null, "jeddah", "01:00*",
            standardWeekend("3月19日", "3月20日", "3月21日", "21:30", "01:00*", "21:30", "01:00*", "01:00*")),
        CalendarRound(3, "澳大利亚大奖赛", "Australian Grand Prix", "4月2日–4日", true, null, "melbourne", "13:00",
            sprintWeekend("4月2日", "4月3日", "4月4日", "09:30", "13:30", "10:00", "14:00", "13:00")),
        CalendarRound(4, "日本大奖赛", "Japanese Grand Prix", "4月9日–11日", true, null, "suzuka", "13:00",
            sprintWeekend("4月9日", "4月10日", "4月11日", "10:30", "14:30", "10:00", "14:00", "13:00")),
        CalendarRound(5, "中国大奖赛", "Chinese Grand Prix", "4月16日–18日", false, "主场站", "shanghai", "15:00",
            standardWeekend("4月16日", "4月17日", "4月18日", "11:30", "15:00", "11:30", "15:00", "15:00")),
        CalendarRound(6, "迈阿密大奖赛", "Miami Grand Prix", "4月30日–5月2日", false, null, "miami", "04:00*",
            standardWeekend("4月30日", "5月1日", "5月2日", "00:30*", "04:00*", "00:30*", "04:00*", "04:00*")),
        CalendarRound(7, "加拿大大奖赛", "Canadian Grand Prix", "5月21日–23日", true, null, "montreal", "02:00*",
            sprintWeekend("5月21日", "5月22日", "5月23日", "01:30*", "05:30*", "00:00*", "04:00*", "02:00*")),
        CalendarRound(8, "摩纳哥大奖赛", "Monaco Grand Prix", "6月4日–6日", true, null, "monaco", "21:00",
            sprintWeekend("6月4日", "6月5日", "6月6日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(9, "葡萄牙大奖赛", "Portuguese Grand Prix", "6月18日–20日", false, "重磅回归", "portimao", "22:00",
            standardWeekend("6月18日", "6月19日", "6月20日", "19:30", "23:00", "19:30", "23:00", "22:00")),
        CalendarRound(10, "英国大奖赛", "British Grand Prix", "7月2日–4日", true, null, "silverstone", "22:00",
            sprintWeekend("7月2日", "7月3日", "7月4日", "19:30", "23:30", "19:00", "23:00", "22:00")),
        CalendarRound(11, "奥地利大奖赛", "Austrian Grand Prix", "7月9日–11日", false, null, "spielberg", "21:00",
            standardWeekend("7月9日", "7月10日", "7月11日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(12, "比利时大奖赛", "Belgian Grand Prix", "7月23日–25日", false, null, "spa", "21:00",
            standardWeekend("7月23日", "7月24日", "7月25日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(13, "匈牙利大奖赛", "Hungarian Grand Prix", "7月30日–8月1日", false, null, "budapest", "21:00",
            standardWeekend("7月30日", "7月31日", "8月1日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(14, "意大利大奖赛", "Italian Grand Prix", "9月3日–5日", true, null, "monza", "21:00",
            sprintWeekend("9月3日", "9月4日", "9月5日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(15, "西班牙大奖赛", "Spanish Grand Prix (Madrid)", "9月10日–12日", false, "马德里站", "madrid", "21:00",
            standardWeekend("9月10日", "9月11日", "9月12日", "19:30", "23:00", "18:30", "22:00", "21:00")),
        CalendarRound(16, "阿塞拜疆大奖赛", "Azerbaijan Grand Prix", "9月24日–26日", false, null, "baku", "19:00",
            standardWeekend("9月24日", "9月25日", "9月26日", "17:30", "21:00", "16:30", "20:00", "19:00")),
        CalendarRound(17, "土耳其大奖赛", "Turkish Grand Prix", "10月1日–3日", false, "重磅回归", "istanbul", "20:00",
            standardWeekend("10月1日", "10月2日", "10月3日", "17:30", "21:00", "16:30", "20:00", "20:00")),
        CalendarRound(18, "新加坡大奖赛", "Singapore Grand Prix", "10月8日–10日", false, null, "singapore", "20:00",
            standardWeekend("10月8日", "10月9日", "10月10日", "17:30", "21:00", "17:30", "21:00", "20:00")),
        CalendarRound(19, "美国大奖赛", "United States Grand Prix", "10月22日–24日", false, null, "austin", "03:00*",
            standardWeekend("10月22日", "10月23日", "10月24日", "01:30*", "05:00*", "01:30*", "05:00*", "03:00*")),
        CalendarRound(20, "墨西哥城大奖赛", "Mexico City Grand Prix", "10月29日–31日", false, null, "mexico", "04:00*",
            standardWeekend("10月29日", "10月30日", "10月31日", "02:30*", "06:00*", "01:30*", "05:00*", "04:00*")),
        CalendarRound(21, "圣保罗大奖赛", "São Paulo Grand Prix", "11月5日–7日", true, null, "interlagos", "01:00*",
            sprintWeekend("11月5日", "11月6日", "11月7日", "22:30", "02:30*", "22:00", "02:00*", "01:00*")),
        CalendarRound(22, "拉斯维加斯大奖赛", "Las Vegas Grand Prix", "11月18日–20日", false, null, "las_vegas", "12:00",
            standardWeekend("11月18日", "11月19日", "11月20日", "10:30", "14:00", "10:30", "14:00", "12:00")),
        CalendarRound(23, "卡塔尔大奖赛", "Qatar Grand Prix", "12月3日–5日", true, null, "lusail", "00:00*",
            sprintWeekend("12月3日", "12月4日", "12月5日", "21:30", "01:30*", "22:00", "02:00*", "00:00*")),
        CalendarRound(24, "阿布扎比大奖赛", "Abu Dhabi Grand Prix", "12月10日–12日", true, "收官战", "yas_marina", "21:00",
            sprintWeekend("12月10日", "12月11日", "12月12日", "17:30", "21:00", "17:00", "21:00", "21:00")),
    )

    fun findRound(round: Int): CalendarRound =
        rounds.firstOrNull { it.round == round } ?: rounds.first()
}
