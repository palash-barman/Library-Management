# Library Management System (Android · Java · SQLite)

A single-librarian (Admin) Android app for managing books and borrowing activity, built to satisfy the accompanying SRS.

## How to open and run

1. Open **Android Studio** → `File > Open` → select the `LibraryManagementSystem` folder.
2. Let Gradle sync (it will download the Gradle wrapper jar automatically the first time — an internet connection is needed for that one-time sync).
3. Run on an emulator or device (`minSdk 21`, `targetSdk/compileSdk 34`).
4. Login screen: default credentials are `admin` / `admin123`, or tap **Skip Login** since FR-01 marks login as optional.

No external services or permissions are required — everything runs fully offline against a local SQLite database (`library.db`).

## Project structure

```
app/src/main/java/com/example/librarymanagementsystem/
├── activity/        Splash, Login, Main, AddBook, BookList, EditBook,
│                     IssueBook, ReturnBook, Reports, About
├── model/            Person (abstract), Librarian, Book, IssueBook, Searchable (interface)
├── db/               DBHelper (SQLiteOpenHelper, implements Searchable)
└── adapter/          BookAdapter, IssuedBookAdapter (RecyclerView.Adapter)
```

## Functional requirements → implementation map

| Requirement | Where |
|---|---|
| FR-01 Login (optional) | `LoginActivity` — hardcoded admin creds + Skip option |
| FR-02 Dashboard | `MainActivity` — live counts + navigation buttons |
| FR-03 Add Book | `AddBookActivity` — required fields, unique ISBN, non-negative quantity |
| FR-04 Update Book | `EditBookActivity` — Title/Author/Category/Quantity editable, ISBN locked |
| FR-05 Delete Book | `BookListActivity.onDelete()` — blocked while book is issued |
| FR-06 View Book List | `BookListActivity` + `BookAdapter` (RecyclerView) |
| FR-07 Search Book | `DBHelper.search()` (Title/Author/ISBN/Category), live-filtered in `BookListActivity` |
| FR-08 Issue Book | `IssueBookActivity` — spinner of available books, date pickers, decrements quantity |
| FR-09 Return Book | `ReturnBookActivity` + `IssuedBookAdapter` — marks Returned, restores quantity |
| FR-10 Reports | `ReportsActivity` — Total/Available/Issued/Returned counts |

## OOP concepts demonstrated

- **Encapsulation** — private fields with getters/setters in `Book`, `IssueBook`, `Person`
- **Constructors** — overloaded constructors in `Book` (with/without id)
- **Inheritance** — `Librarian extends Person`
- **Abstraction** — abstract class `Person`, abstract method `displayInfo()`
- **Interface** — `Searchable`, implemented by `DBHelper`
- **Polymorphism** — `Librarian.displayInfo()` overrides `Person.displayInfo()`
- **Exception Handling** — number parsing / SQLite validation in activities
- **Collections** — `ArrayList<Book>` / `ArrayList<IssueBook>` for in-memory lists
- **RecyclerView** — `BookAdapter`, `IssuedBookAdapter`

## Database schema (SQLite)

**Books**

| Field | Type |
|---|---|
| id | INTEGER PK AUTOINCREMENT |
| title | TEXT |
| author | TEXT |
| isbn | TEXT UNIQUE |
| category | TEXT |
| quantity | INTEGER (current available count) |

**IssuedBooks**

| Field | Type |
|---|---|
| id | INTEGER PK AUTOINCREMENT |
| studentName | TEXT |
| studentId | TEXT |
| bookId | INTEGER (FK → Books.id) |
| issueDate | TEXT |
| returnDate | TEXT |
| status | TEXT (`Issued` / `Returned`) |

## Notes / possible follow-ups

- This is a project skeleton ready to build in Android Studio; it hasn't been compiled here since no Android SDK/emulator is available in this environment. The code follows standard AndroidX/Material APIs (API 21+) and should build cleanly on a normal Android Studio setup.
- Future Enhancements from the SRS (barcode scanning, fines, multi-librarian accounts, PDF export, cloud sync, reservations, dark mode, due-date notifications) are intentionally left out of this first version, matching the SRS's own "Future Enhancements" section.
