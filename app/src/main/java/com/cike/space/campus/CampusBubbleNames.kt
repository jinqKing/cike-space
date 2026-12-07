package com.cike.space.campus

/** Web source: cike 1ad7542d, campus-vector-map.js compactBuildingName + place-metadata.js. */
internal object CampusBubbleNames {
    private val aliases = mapOf(
        "36、37楼" to "37楼",
        "中国语言文学系" to "中文系",
        "光华管理学院" to "光华",
        "光华管理学院1号楼" to "光华",
        "农园餐厅" to "农园",
        "勺园食堂" to "勺园",
        "北大-港理工中国社会工作研究中心" to "社工中心",
        "历史学系" to "历史系",
        "古籍图书馆" to "古籍馆",
        "吕志和楼" to "吕志和",
        "哲学楼" to "哲学",
        "国际关系学院" to "国关",
        "图书馆" to "图书馆",
        "地学楼" to "地学",
        "外国语学院" to "外院",
        "外文楼" to "外院",
        "学一食堂" to "学一",
        "学五食堂" to "学五",
        "对外汉语教育学院 / 信息管理系" to "汉语/信管",
        "微纳电子大厦" to "微纳",
        "政府管理学院" to "政管",
        "文史楼" to "文史",
        "新太阳学生中心" to "新太阳",
        "新闻与传播学院" to "新传",
        "智华楼" to "数院",
        "校医院" to "校医院",
        "燕南食堂" to "燕南",
        "王克桢楼" to "王克桢",
        "环境科学与工程学院" to "环科",
        "理科一号楼" to "理一",
        "理科三号楼（曙东楼）" to "理科三号楼",
        "理科二号楼（逸夫苑）" to "理科二号楼",
        "理科五号楼" to "理五",
        "理科教学楼（黄廷方楼）" to "理教",
        "生命科学学院大楼" to "生科楼",
        "百周年纪念讲堂" to "讲堂",
        "科维理天文与天体物理研究所" to "科维理",
        "第一教学楼" to "一教",
        "第三教学楼（刘卿楼）" to "三教",
        "第二体育馆" to "二体",
        "第二教学楼（李兆基楼）" to "二教",
        "第四教学楼" to "四教",
        "经济学院" to "经院",
        "综合科研1号楼（逸夫楼）" to "综合科研1号楼",
        "综合科研2号楼" to "综合科研2号楼",
        "老生物楼" to "老生物楼",
        "考古文博学院" to "红五楼",
        "英杰交流中心" to "英杰",
        "资源楼" to "资源",
        "赛克勒考古与艺术博物馆" to "赛克勒",
        "遥感楼" to "遥感",
        "邱德拔体育馆" to "邱德拔",
    )
    fun compact(name: String): String {
        aliases[name]?.let { return it }
        val text = name.replace(Regex("（[^）]*）|\\([^)]*\\)"), "").replace(Regex("教学楼$"), "").replace(Regex("大楼$"), "楼")
        return if (text.length > 7) text.take(7) + "…" else text
    }
}
