package com.example.aurasync.data.model

data class Pmq9Question(
    val id: Int,
    val text: String
)

val pmq9Questions = listOf(
    Pmq9Question(1, "Merasa sangat bersemangat, sangat senang, atau 'di puncak dunia'"),
    Pmq9Question(2, "Merasa sangat mudah tersinggung atau marah"),
    Pmq9Question(3, "Merasa lebih percaya diri dari biasanya"),
    Pmq9Question(4, "Tidur lebih sedikit dari biasanya tetapi masih merasa memiliki banyak energi"),
    Pmq9Question(5, "Berbicara lebih banyak atau lebih cepat dari biasanya"),
    Pmq9Question(6, "Pikiran berlomba atau melompat dari satu ide ke ide lain"),
    Pmq9Question(7, "Mudah teralihkan oleh hal-hal di sekitar Anda"),
    Pmq9Question(8, "Memiliki lebih banyak energi atau lebih aktif dari biasanya"),
    Pmq9Question(9, "Melakukan hal-hal yang berisiko atau impulsif (seperti belanja berlebihan atau keputusan mendadak)")
)

enum class Pmq9Option(val score: Int, val label: String) {
    NOT_AT_ALL(0, "Tidak pernah sama sekali"),
    SEVERAL_DAYS(1, "Beberapa hari"),
    MORE_THAN_HALF(2, "Lebih dari separuh waktu"),
    NEARLY_EVERY_DAY(3, "Hampir setiap hari")
}
