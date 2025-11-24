package lab.repositoryTest.repository;


import lab.repositoryTest.model.Book;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface BookRepository extends MongoRepository<Book, String> {
}


