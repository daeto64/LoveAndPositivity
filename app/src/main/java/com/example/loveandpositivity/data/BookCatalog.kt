
package com.example.loveandpositivity.data

data class BookInfo(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val pdfFileName: String
)

val officialBooks: List<BookInfo> = listOf(
    BookInfo(
        id = "livre_1",
        title = "Aimer sans se perdre",
        author = "TONYE DAVID EMMANUEL",
        description = "Cinq piliers pour aimer pleinement sans s'effacer : histoires, conseils et questions pour préserver son identité et bâtir un couple solide.",
        pdfFileName = "Aimer_sans_se_perdre.pdf"
    )
)
