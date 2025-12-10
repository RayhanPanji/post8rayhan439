package com.rayhan439.postest8

data class Task(
    var id: String? = null,
    var title: String? = null,
    var desc: String? = null,
    var date: String? = null,
    var done: Boolean = false
)