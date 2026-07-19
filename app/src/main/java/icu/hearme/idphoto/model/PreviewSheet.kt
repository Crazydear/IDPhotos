package icu.hearme.idphoto.model

data class PreviewSheet(
    val isFront: Boolean,
    val leftIdx: Int?,     // 对应原始 bitmaps 数组的真实索引
    val rightIdx: Int?,
    val leftLabel: String,  // 页面脚标文本，如 "第8页" 或 "空白页"
    val rightLabel: String
)