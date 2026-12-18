package com.example.booksystem.data

/**
 * Pre-populated set of books that is used as a sample for demoing the app
 * This was AI-assisted for simplicity
 */
object SampleBookCatalog {

    val initialBooks = listOf(
        Book(
            title = "Clean Code",
            author = "Robert C. Martin",
            year = 2008,
            genre = "Software Engineering",
            isbn = "978-0132350884",
            rating = 5,
            isFavourite = true,
            description = "A handbook of agile software craftsmanship covering readable, maintainable code."
        ),
        Book(
            title = "Kotlin in Action",
            author = "Dmitry Jemerov & Svetlana Isakova",
            year = 2017,
            genre = "Programming",
            isbn = "978-1617293290",
            rating = 5,
            description = "Practical guide to Kotlin language features, lambdas, coroutines, and DSLs."
        ),
        Book(
            title = "The Pragmatic Programmer",
            author = "David Thomas & Andrew Hunt",
            year = 2019,
            genre = "Software Engineering",
            isbn = "978-0135957059",
            rating = 5,
            isFavourite = true,
            description = "Classic advice on software design, testing, adaptability, and career habits."
        ),
        Book(
            title = "Dune",
            author = "Frank Herbert",
            year = 1965,
            genre = "Science Fiction",
            isbn = "978-0441172719",
            rating = 5,
            description = "Epic science fiction set on the desert planet Arrakis."
        ),
        Book(
            title = "The Hobbit",
            author = "J.R.R. Tolkien",
            year = 1937,
            genre = "Fantasy",
            isbn = "978-0547928227",
            rating = 5,
            description = "Bilbo Baggins embarks on an unexpected journey to the Lonely Mountain."
        ),
        Book(
            title = "Atomic Habits",
            author = "James Clear",
            year = 2018,
            genre = "Self-Help",
            isbn = "978-0735211292",
            rating = 4,
            description = "An easy and proven way to build good habits and break bad ones."
        ),
        Book(
            title = "Normal People",
            author = "Sally Rooney",
            year = 2018,
            genre = "Fiction",
            isbn = "978-0571334650",
            rating = 4,
            description = "Follows Connell and Marianne from school in County Sligo to university in Dublin."
        ),
        Book(
            title = "Designing Data-Intensive Applications",
            author = "Martin Kleppmann",
            year = 2017,
            genre = "Computer Science",
            isbn = "978-1449373320",
            rating = 5,
            description = "Big ideas behind reliable, scalable, and maintainable data systems."
        ),
        Book(
            title = "Project Hail Mary",
            author = "Andy Weir",
            year = 2021,
            genre = "Science Fiction",
            isbn = "978-0593135204",
            rating = 5,
            description = "A lone astronaut must save Earth using science, ingenuity, and an unexpected ally."
        ),
        Book(
            title = "The Design of Everyday Things",
            author = "Don Norman",
            year = 2013,
            genre = "UX Design",
            isbn = "978-0465050659",
            rating = 4,
            description = "Foundational book on human-centered design, affordances, and usability."
        )
    )
}
