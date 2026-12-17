package com.tirera.library.config;

import com.tirera.library.entity.*;
import com.tirera.library.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!test")
public class DataLoader implements CommandLineRunner {

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (bookRepository.count() > 0) {
            System.out.println("Données déjà présentes, chargement ignoré.");
            return;
        }

        Category fiction = new Category();
        fiction.setName("Художественная литература");
        fiction.setDescription("Романы, повести, рассказы");

        Category science = new Category();
        science.setName("Научная литература");
        science.setDescription("Учебники, научные труды");

        Category history = new Category();
        history.setName("История");
        history.setDescription("Исторические книги");

        categoryRepository.save(fiction);
        categoryRepository.save(science);
        categoryRepository.save(history);

        Author tolstoy = new Author("Лев", "Толстой");
        tolstoy.setBirthDate(LocalDate.of(1828, 9, 9));
        tolstoy.setBiography("Русский писатель и мыслитель");

        Author pushkin = new Author("Александр", "Пушкин");
        pushkin.setBirthDate(LocalDate.of(1799, 6, 6));
        pushkin.setBiography("Русский поэт, драматург и прозаик");

        authorRepository.save(tolstoy);
        authorRepository.save(pushkin);

        Book warAndPeace = new Book("Война и мир", "978-5-17-123456-7", LocalDate.of(1869, 1, 1), 5);
        warAndPeace.setAuthor(tolstoy);
        warAndPeace.setCategory(fiction);

        Book eugeneOnegin = new Book("Евгений Онегин", "978-5-17-123457-4", LocalDate.of(1833, 1, 1), 3);
        eugeneOnegin.setAuthor(pushkin);
        eugeneOnegin.setCategory(fiction);

        bookRepository.save(warAndPeace);
        bookRepository.save(eugeneOnegin);

        User admin = new User();
        admin.setEmail("admin@library.com");
        admin.setPassword("admin123");
        admin.setFirstName("Администратор");
        admin.setLastName("Системы");
        admin.setCreatedAt(LocalDateTime.now());

        User librarian = new User();
        librarian.setEmail("librarian@library.com");
        librarian.setPassword("librarian123");
        librarian.setFirstName("Библиотекарь");
        librarian.setLastName("Главный");
        librarian.setCreatedAt(LocalDateTime.now());

        userRepository.save(admin);
        userRepository.save(librarian);

        System.out.println("Данные успешно загружены!");
    }
}