package com.example.music_libraly

object RecordStore {

    private var nextId: Int = 1

    val records: MutableList<MusicalComposition> = mutableListOf()

    init {
        add(MusicalComposition(0, "Queen",              "Bohemian Rhapsody",       "Рок-опера, легендарный сингл 1975 года", "5:55", "Рок"))
        add(MusicalComposition(0, "Кино",               "Группа крови",            "Культовая песня русского рока",          "4:45", "Русский рок"))
        add(MusicalComposition(0, "Michael Jackson",    "Billie Jean",             "Сингл из альбома Thriller",              "4:54", "Поп"))
        add(MusicalComposition(0, "Земфира",            "Хочешь?",                 "Трек с альбома «Прости меня, моя любовь»","3:32", "Русский рок"))
        add(MusicalComposition(0, "Nirvana",            "Smells Like Teen Spirit", "Гранж-гимн 90-х",                        "5:01", "Гранж"))
        add(MusicalComposition(0, "Мумий Тролль",       "Владивосток 2000",        "Хит с альбома «Морская»",                "3:47", "Русский рок"))
        add(MusicalComposition(0, "Adele",              "Rolling in the Deep",     "Соул-хит 2010 года",                     "3:48", "Соул"))
        add(MusicalComposition(0, "Баста",              "Сансара",                 "Одна из самых известных песен",          "5:12", "Русский рэп"))
        add(MusicalComposition(0, "Daft Punk",          "Get Lucky",               "Хит электронной музыки",                 "6:09", "Электроника"))
        add(MusicalComposition(0, "Сплин",              "Выхода нет",              "Рок-баллада с альбома «Фонарь»",          "3:58", "Русский рок"))
        add(MusicalComposition(0, "Billie Eilish",      "Bad Guy",                 "Поп-хит 2019 года",                      "3:14", "Поп"))
        add(MusicalComposition(0, "ДДТ",                "Что такое осень",         "Классика русского рока",                 "4:58", "Русский рок"))
        add(MusicalComposition(0, "Coldplay",           "Yellow",                  "Дебютный сингл группы",                  "4:29", "Рок"))
        add(MusicalComposition(0, "Ленинград",          "WWW",                     "Хит группы Ленинград",                   "2:48", "Ска"))
        add(MusicalComposition(0, "Eminem",             "Lose Yourself",           "Саундтрек к фильму 8 Mile",              "5:26", "Хип-хоп"))
        add(MusicalComposition(0, "Ария",               "Беспечный ангел",         "Легендарная рок-баллада",                "4:19", "Хеви-метал"))
        add(MusicalComposition(0, "Pink Floyd",         "Wish You Were Here",      "Прогрессивный рок",                      "5:34", "Прогрессивный рок"))
        add(MusicalComposition(0, "Виктор Цой",         "Звезда по имени Солнце",  "Культовая песня",                        "4:10", "Русский рок"))
        add(MusicalComposition(0, "The Weeknd",         "Blinding Lights",         "Синтвейв-хит",                           "3:20", "Синт-поп"))
        add(MusicalComposition(0, "Мельница",           "Дорога сна",              "Фолк-рок",                               "4:36", "Фолк-рок"))
    }

    fun add(composition: MusicalComposition): Int {
        val newId = nextId++
        records.add(composition.copy(id = newId))
        return newId
    }

    fun remove(id: Int): Boolean = records.removeAll { it.id == id }

    fun findById(id: Int): MusicalComposition? = records.firstOrNull { it.id == id }

    fun clear() {
        records.clear()
        nextId = 1
    }
}