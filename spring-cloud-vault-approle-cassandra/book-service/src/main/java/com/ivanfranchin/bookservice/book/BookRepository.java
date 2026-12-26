package com.ivanfranchin.bookservice.book;

import com.ivanfranchin.bookservice.book.model.Book;
import java.util.UUID;
import org.springframework.data.cassandra.repository.CassandraRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends CassandraRepository<Book, UUID> {}
