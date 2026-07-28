package icu.hearme.idphoto.model

data class PreviewSheet(
    val isFront: Boolean,
    val leftIdx: Int?,
    val rightIdx: Int?,
    val leftLabel: String,
    val rightLabel: String
)