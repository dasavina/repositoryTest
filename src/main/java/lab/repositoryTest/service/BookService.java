package lab.repositoryTest.service;


import jakarta.annotation.PostConstruct;
import lab.repositoryTest.model.Book;
import lab.repositoryTest.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    private List<Book> books = new ArrayList<>();

    {
        books.add(new Book("1", "The Hobbit", "J.R.R. Tolkien", "9780261103344",
                "Fantasy adventure"));
        books.add(new Book("2", "1984", "George Orwell", "9780451524935",
                "Dystopian novel"));
        books.add(new Book("3", "Brave New World", "Aldous Huxley", "9780060850524",
                "Futuristic society"));
    }

    @PostConstruct
    void init() {
        bookRepository.deleteAll();
        bookRepository.saveAll(books);
    }

    public List<Book> getAll() {
        return bookRepository.findAll();
    }

    public Book getById(String id) {
        return bookRepository.findById(id).orElse(null);
    }

    public Book create(Book book) {
        return bookRepository.save(book);
    }

    public Book update(Book book) {
        return bookRepository.save(book);
    }

    public void deleteById(String id) {
        bookRepository.deleteById(id);
    }
}
