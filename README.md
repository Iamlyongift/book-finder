# 📚 Book Finder API

A REST API built with **Spring Boot** that lets you search for books using multiple criteria — title, author, genre, and ISBN — by pulling and merging results from two external APIs: **Google Books** and **Open Library**.

---

## 🚀 Features

- 🔍 Search books by **title, author, genre, or ISBN**
- 🌐 Fetches results from **Google Books API** and **Open Library API**
- 🔀 **Merges and deduplicates** results from both sources
- 📄 **Pagination** support on all search endpoints
- ❤️ **Favorites system** — save, view, and remove favorite books
- 🗄️ **H2 in-memory database** for storing favorites
- ⚠️ **Global exception handling** for clean error responses

---

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17 | Programming language |
| Spring Boot 3.x | Backend framework |
| Spring Web | REST API |
| Spring Data JPA | Database access |
| H2 Database | In-memory storage for favorites |
| Lombok | Reduce boilerplate code |
| RestTemplate | HTTP calls to external APIs |
| Maven | Dependency management |

---

## 📁 Project Structure

```
src/main/java/com/bookfinder/
├── Main.java
├── config/
│   └── AppConfig.java           # RestTemplate bean
├── controller/
│   ├── BookController.java      # Search endpoints
│   ├── FavoriteController.java  # Favorites endpoints
│   └── GlobalExceptionHandler.java
├── client/
│   ├── GoogleBooksClient.java   # Google Books API integration
│   └── OpenLibraryClient.java  # Open Library API integration
├── service/
│   ├── BookSearchService.java   # Merges & deduplicates results
│   └── FavoriteService.java     # Favorites business logic
├── entity/
│   ├── Book.java                # Book model
│   └── Favorite.java            # Favorite JPA entity
├── model/
│   ├── SearchRequest.java       # Search criteria DTO
│   ├── SearchResponse.java      # Search results wrapper
│   └── ErrorResponse.java       # Error response model
└── repository/
    └── FavoriteRepository.java  # JPA repository
```

---

## ⚙️ Setup & Installation

### Prerequisites
- Java 17+
- Maven
- IntelliJ IDEA (recommended) or any IDE
- Google Books API Key ([Get one here](https://console.cloud.google.com))

### Steps

**1. Clone the repository**
```bash
git clone https://github.com/YOUR_USERNAME/book-finder.git
cd book-finder
```

**2. Add your Google Books API Key**

Open `src/main/resources/application.properties` and replace:
```properties
google.books.api.key=YOUR_GOOGLE_BOOKS_API_KEY
```
with your actual key.

**3. Run the app**
```bash
mvn spring-boot:run
```
Or run `Main.java` directly from your IDE.

**4. App is running at:**
```
http://localhost:8080
```

---

## 📡 API Endpoints

### 🔍 Search Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/books/search` | Search by multiple criteria |
| GET | `/api/books/title` | Search by title |
| GET | `/api/books/author` | Search by author |
| GET | `/api/books/genre` | Search by genre |
| GET | `/api/books/isbn` | Search by ISBN |

### ❤️ Favorites Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/favorites` | Get all saved favorites |
| POST | `/api/favorites` | Save a book as favorite |
| DELETE | `/api/favorites/{id}` | Remove a favorite by ID |
| GET | `/api/favorites/check/{bookId}` | Check if a book is favorited |

---

## 💡 Usage Examples

**Search by title:**
```
GET http://localhost:8080/api/books/title?q=harry+potter
```

**Search by author with pagination:**
```
GET http://localhost:8080/api/books/author?q=james+clear&page=0&size=5
```

**Search by multiple criteria:**
```
GET http://localhost:8080/api/books/search?title=atomic&author=james+clear&page=0&size=10
```

**Search by genre:**
```
GET http://localhost:8080/api/books/genre?q=fantasy
```

**Search by ISBN:**
```
GET http://localhost:8080/api/books/isbn?q=9780132350884
```

**Save a favorite (POST body):**
```json
{
  "id": "google_tOBwtgEACAAJ",
  "title": "Harry Potter",
  "authors": ["J.K. Rowling"],
  "isbn": "9789750803451",
  "source": "GOOGLE"
}
```

---

## 📦 Sample Response

```json
{
  "books": [
    {
      "id": "google_tOBwtgEACAAJ",
      "title": "Harry Potter",
      "authors": ["J. K. Rowling"],
      "description": "",
      "isbn": "9789750803451",
      "publisher": "",
      "publishedDate": "2001",
      "genre": "Children's stories",
      "thumbnail": "",
      "source": "GOOGLE",
      "averageRating": null,
      "pageCount": null
    }
  ],
  "currentPage": 0,
  "totalResults": 12,
  "resultsPerPage": 10,
  "source": "BOTH"
}
```

---

## 🗄️ H2 Database Console

While the app is running, access the H2 database UI at:
```
http://localhost:8080/h2-console
```
| Field | Value |
|-------|-------|
| JDBC URL | `jdbc:h2:mem:bookfinderdb` |
| Username | `sa` |
| Password | *(leave empty)* |

---

## ⚠️ Error Response Format

All errors return a consistent JSON structure:
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Required parameter 'q' is missing",
  "path": "/api/books/title",
  "timestamp": "2026-05-31T20:45:00"
}
```

---

## 🔮 Future Improvements

- [ ] Add JWT authentication
- [ ] Switch to PostgreSQL for production
- [ ] Add Swagger / OpenAPI documentation
- [ ] Add caching with Redis
- [ ] Build a frontend with React or Angular
- [ ] Add unit and integration tests

---

## 🤝 Contributing

Pull requests are welcome! For major changes, please open an issue first to discuss what you would like to change.

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
