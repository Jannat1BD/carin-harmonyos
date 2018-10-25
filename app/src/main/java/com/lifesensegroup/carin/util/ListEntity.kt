package com.lifesensegroup.carin.util

interface ListEntity {
    fun type() : ListEntityEnum
}

enum class ListEntityEnum(val value: String) {
    Video("video"),
    Header("header"),
    Button("button")
}

/*
class VideoEntity() : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }
}*/

class HeaderEntity(val level: Int) : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Header
    }
}

class ButtonEntity : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Button
    }
}
