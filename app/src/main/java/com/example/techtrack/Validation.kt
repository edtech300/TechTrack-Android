package com.example.techtrack

fun validAddress(value:String):Boolean {
    if(value.isEmpty()) return true
    val parts=value.split('.')
    return parts.size==4 && parts.all {
        it.length in 1..3 && it.all { c -> c in '0'..'9' } && it.toInt()<=255
    }
}
