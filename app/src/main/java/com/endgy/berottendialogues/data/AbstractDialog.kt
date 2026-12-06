package com.endgy.berottendialogues.data

import java.util.Dictionary

abstract class AbstractDialog {
    var type: String? = null
    var text: String? = null
    var speed: Float = 0f
    var character: String? = null
    var additional: Dictionary<String?, String?>? = null
}