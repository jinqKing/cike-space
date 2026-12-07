package com.cike.space.campus

/** Fictional data, debug only. Real building names are anchors, not evidence of real events. */
internal data class PreviewItem(val building: String, val title: String, val activity: Boolean, val start: Int, val end: Int, val date: java.time.LocalDate? = null, val room: String = "")
internal data class BuildingCounts(val building: String, val courses: Int, val activities: Int) {
    val label get() = listOf(building.substringBefore("（"), courses.takeIf { it > 0 }, activities.takeIf { it > 0 }).filterNotNull().joinToString(" · ")
}
internal object CampusPreviewSchedule {
    const val START_MINUTE = 14 * 60 + 10
    val items = listOf(
        PreviewItem("第一教学楼", "示例 · 普通物理", false, 780, 890),
        PreviewItem("第一教学楼", "示例 · 数学基础", false, 840, 890),
        PreviewItem("理科教学楼（黄廷方楼）", "示例 · 光学导论", false, 780, 890),
        PreviewItem("理科教学楼（黄廷方楼）", "示例 · 研究方法", false, 840, 900),
        PreviewItem("理科教学楼（黄廷方楼）", "示例 · 学术分享会", true, 840, 930),
        PreviewItem("百周年纪念讲堂", "示例 · 校园音乐会", true, 840, 960),
        PreviewItem("经济学院", "示例 · 经济学基础", false, 840, 900),
        PreviewItem("经济学院", "示例 · 公共政策讨论", false, 910, 1020),
        PreviewItem("图书馆", "示例 · 阅读交流", true, 930, 1020),
        PreviewItem("英杰交流中心", "示例 · 跨学科论坛", true, 960, 1050),
    )
    fun active(minute: Int) = items.filter { minute in it.start until it.end }
    fun counts(minute: Int) = active(minute).groupBy { it.building }.map { (name, values) ->
        BuildingCounts(name, values.count { !it.activity }, values.count { it.activity })
    }
}
