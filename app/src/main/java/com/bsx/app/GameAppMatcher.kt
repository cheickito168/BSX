package com.bsx.app

object GameAppMatcher {
    fun isBloodStrike(label: CharSequence?): Boolean {
        return label?.toString()
            ?.trim()
            ?.lowercase()
            ?.contains("blood strike") == true
    }
}
