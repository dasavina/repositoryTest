package lab.repositoryTest;

import lab.repositoryTest.model.Book;
import lab.repositoryTest.repository.BookRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataMongoTest
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")

public class RepositoryTest {

    @Autowired
    BookRepository underTest;

    @BeforeEach
    void setUp() {
        Book b1 = new Book("1", "The Hobbit", "J.R.R. Tolkien", "9780261103344", "Fantasy###test");
        Book b2 = new Book("2", "1984", "George Orwell", "9780451524935", "Dystopian###test");
        Book b3 = new Book("3", "Brave New World", "Aldous Huxley", "9780060850524", "Science Fiction###test");

        underTest.saveAll(List.of(b1, b2, b3));
    }

    @AfterEach
    void tearDown() {
        List<Book> booksToDelete = underTest.findAll().stream()
                .filter(b -> b.getDescription().contains("###test"))
                .toList();
        underTest.deleteAll(booksToDelete);
    }

    // 1. Save book and assign ID
    @Test
    void shouldSaveBookAndAssignId() {
        Book newBook = new Book(null, "Animal Farm", "George Orwell", "9780451526342", "Satire###test");

        Book savedBook = underTest.save(newBook);
        assertNotNull(savedBook);
        assertNotNull(savedBook.getId());
        assertEquals(24, savedBook.getId().length());
    }

    // 2. Find book by ID
    @Test
    void shouldFindBookById() {
        Optional<Book> found = underTest.findById("1");
        assertTrue(found.isPresent());
        Book book = found.get();
        assertEquals("The Hobbit", book.getTitle());
        assertEquals("J.R.R. Tolkien", book.getAuthor());
    }

    // 3. Delete book by ID
    @Test
    void shouldDeleteBookById() {
        underTest.deleteById("2");
        assertFalse(underTest.existsById("2"));
    }

    // 4. Update book fields
    @Test
    void shouldUpdateBookFields() {
        Book book = underTest.findById("3").orElseThrow();
        book.setDescription("Updated###test");
        underTest.save(book);

        Book updated = underTest.findById("3").orElseThrow();
        assertEquals("Updated###test", updated.getDescription());
    }

    // 5. Return all test books
    @Test
    void shouldReturnAllBooks() {
        List<Book> allBooks = underTest.findAll().stream()
                .filter(b -> b.getDescription().contains("###test"))
                .toList();
        assertEquals(3, allBooks.size());
    }

    // 6. Not find non-existing ID
    @Test
    void shouldNotFindNonExistingId() {
        Optional<Book> found = underTest.findById("999");
        assertTrue(found.isEmpty());
    }

    // 7. Keep custom ID
    @Test
    void shouldKeepCustomIdWhenProvided() {
        Book book = new Book("custom123", "Custom Book", "Author", "1111111111", "Custom###test");
        Book saved = underTest.save(book);
        assertEquals("custom123", saved.getId());
    }

    // 8. Override existing record
    @Test
    void shouldOverrideRecordWhenIdAlreadyExists() {
        Book existing = new Book("1", "Changed Title", "New Author", "0000000000", "Classic###test");
        underTest.save(existing);

        Book fromDb = underTest.findById("1").orElseThrow();
        assertEquals("Changed Title", fromDb.getTitle());
        assertEquals("New Author", fromDb.getAuthor());
    }

    // 9. Delete all test records
    @Test
    void shouldDeleteAllTestRecords() {
        List<Book> allBooks = underTest.findAll().stream()
                .filter(b -> b.getDescription().contains("###test"))
                .toList();
        underTest.deleteAll(allBooks);

        List<Book> remaining = underTest.findAll().stream()
                .filter(b -> b.getDescription().contains("###test"))
                .toList();
        assertTrue(remaining.isEmpty());
    }

    // 10. Delete only specific book
    @Test
    void shouldDeleteOnlySpecificBook() {
        underTest.deleteById("3");
        List<Book> remaining = underTest.findAll().stream()
                .filter(b -> b.getDescription().contains("###test"))
                .toList();
        assertEquals(2, remaining.size());
        assertTrue(remaining.stream().noneMatch(b -> b.getId().equals("3")));
    }

    // 11. Save multiple books at once
    @Test
    void shouldSaveMultipleBooksAtOnce() {
        Book a = new Book(null, "Bulk A", "Author A", "1111111111", "Bulk###test");
        Book b = new Book(null, "Bulk B", "Author B", "2222222222", "Bulk###test");

        underTest.saveAll(List.of(a, b));

        List<Book> saved = underTest.findAll().stream()
                .filter(bk -> bk.getDescription().contains("Bulk###test"))
                .toList();
        assertEquals(2, saved.size());
    }

    // 12. Check existence by ID
    @Test
    void shouldCheckIfBookExistsById() {
        assertTrue(underTest.existsById("1"));
        assertFalse(underTest.existsById("999"));
    }
}
