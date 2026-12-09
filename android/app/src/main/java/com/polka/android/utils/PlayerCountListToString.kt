package com.polka.android.utils

fun playerCountListToString(
    playerCount: List<Int>
): String? {
    if (playerCount.isEmpty())
        return null
    
    val size = playerCount.size
    
    var out = playerCount[0].toString()
    var isIntervalOpen = false
    
    for (i in 1..<size) {
        if (playerCount[i] == playerCount[i - 1] + 1) {
            isIntervalOpen = true
        }
        else {
            if (isIntervalOpen) {
                out += " - ${playerCount[i - 1]}, ${playerCount[i]}"
                isIntervalOpen = false
            }
            else {
                out += ", ${playerCount[i]}"
            }
        }
    }
    
    if (isIntervalOpen) {
        out += " - ${playerCount[size - 1]}"
    }
    
    return out
}