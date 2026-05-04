package com.example.aurasync.data.model

data class Phq9Question(
    val id: Int,
    val text: String
)

val phq9Questions = listOf(
    Phq9Question(1, "Kurang berminat atau bergairah dalam melakukan sesuatu"),
    Phq9Question(2, "Merasa sedih, muram, atau putus asa"),
    Phq9Question(3, "Sulit tidur atau mudah terbangun, atau terlalu banyak tidur"),
    Phq9Question(4, "Merasa lelah atau kurang tenaga"),
    Phq9Question(5, "Kurang nafsu makan atau terlalu banyak makan"),
    Phq9Question(6, "Kurang percaya diri — atau merasa bahwa Anda adalah orang yang gagal atau telah mengecewakan keluarga Anda"),
    Phq9Question(7, "Sulit berkonsentrasi pada sesuatu, misalnya membaca koran atau menonton televisi"),
    Phq9Question(8, "Bergerak atau berbicara sangat lambat sehingga orang lain menyadarinya. Atau sebaliknya; merasa gelisah atau cemas sehingga Anda lebih sering bergerak dari biasanya"),
    Phq9Question(9, "Merasa lebih baik mati atau ingin menyakiti diri sendiri dengan cara apapun")
)

enum class Phq9Option(val score: Int, val label: String) {
    NOT_AT_ALL(0, "Tidak pernah sama sekali"),
    SEVERAL_DAYS(1, "Beberapa hari"),
    MORE_THAN_HALF(2, "Lebih dari separuh waktu"),
    NEARLY_EVERY_DAY(3, "Hampir setiap hari")
}
