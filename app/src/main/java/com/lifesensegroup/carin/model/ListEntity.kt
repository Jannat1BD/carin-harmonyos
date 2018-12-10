package com.lifesensegroup.carin.model

interface ListEntity {
    fun type() : ListEntityEnum
}

enum class ListEntityEnum(val value: String) {
    Video("video"),
    Header("header"),
    Button("button")
}

class HeaderEntity(val week: Int) : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Header
    }
}

class ButtonEntity : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Button
    }
}