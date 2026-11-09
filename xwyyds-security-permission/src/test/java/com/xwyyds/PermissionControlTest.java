package com.xwyyds;

import com.xwyyds.annotation.*;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PermissionControlTest {

    private final Log logger = LogFactory.getLog(PermissionControlTest.class);

    @Test
    void test() {
        AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(PermissionConfig.class);
        BookService bookService = context.getBean(BookService.class);
        logger.info(bookService.getBook(1));
        context.close();
    }

    @Configuration
    @EnablePermissionControl
    public static class PermissionConfig {

        @Bean
        public BookService bookService(BookRepository bookRepository) {
            return new BookServiceImpl(bookRepository);
        }

        @Bean
        public BookRepository bookRepository() {
            return new BookRepositoryImpl();
        }
    }

    static class Book {
        private long id;
        private String name;
        private double price;

        public Book(long id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        @Override
        public String toString() {
            return "Book{" +
                    "id=" + id +
                    ", name='" + name + '\'' +
                    ", price=" + price +
                    '}';
        }
    }

    interface BookService {

        boolean hasBook(long id);

        @RequiresRead("book")
        Book getBook(long id);

        void addBook(long id, String name, double price);

        void deleteBook(long id);
    }

    @RequiresRoles("ADMIN")
    @AccessControl("hasPermission('book:read,write')")
//    @AccessControl("#root.targetClass.getSimpleName() == 'BookServiceImpl'")
    @DataPermissionControl(resource = "bookService")
    public static class BookServiceImpl implements BookService {

        private final BookRepository bookRepository;

        public BookServiceImpl(BookRepository bookRepository) {
            this.bookRepository = bookRepository;
        }

        @RequiresRead("book")
        @DataPermissionControl(resource = "book",actions = "read")
        @Override
        public boolean hasBook(long id) {
            return bookRepository.hasBook(id);
        }

        @RequiresRead("book")
        @DataPermissionControl(resource = "book",actions = "read")
        @Override
        public Book getBook(long id) {
            return bookRepository.getBook(id);
        }

        @RequiresWrite("book")
        @DataPermissionControl(resource = "book",actions = "write")
        @Override
        public void addBook(long id, String name, double price) {
            this.bookRepository.addBook(id, name, price);
        }

        @RequiresWrite("book")
        @DataPermissionControl(resource = "book",actions = "write")
        @Override
        public void deleteBook(long id) {
            this.bookRepository.deleteBook(id);
        }
    }

    interface BookRepository {

        boolean hasBook(long id);

        @Nullable Book getBook(long id);

        void addBook(long id, String name, double price);

        void deleteBook(long id);
    }

    public static class BookRepositoryImpl implements BookRepository {

        private final Map<Long, Book> books;

        public BookRepositoryImpl() {
            this.books = new LinkedHashMap<>();
            for (int i = 0; i < 10; i++) {
                books.put((long) i, new Book(i, "book" + i, i));
            }
        }

        @Override

        public boolean hasBook(long id) {
            return books.containsKey(id);
        }

        @Override
        public @Nullable Book getBook(long id) {
            return books.get(id);
        }

        @Override
        public void addBook(long id, String name, double price) {
            books.put(id, new Book(id, name, price));
        }

        @Override
        public void deleteBook(long id) {
            books.remove(id);
        }
    }

}
