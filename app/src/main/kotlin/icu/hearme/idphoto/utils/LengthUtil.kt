package icu.hearme.idphoto.utils

object LengthUtil {
    fun mmToPixels(mm: Float): Float {
        return mm * 72f / 25.4f
    }
}