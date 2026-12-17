package com.tirera.library.controller;

import com.tirera.library.dto.CreateBookDTO;
import com.tirera.library.entity.Author;
import com.tirera.library.entity.Book;
import com.tirera.library.entity.Category;
import com.tirera.library.repository.AuthorRepository;
import com.tirera.library.repository.BookRepository;
import com.tirera.library.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = true)
@Transactional
@ActiveProfiles("test")
class BookControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuthorRepository authorRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Author author;
    private Category category;

    @BeforeEach
    void setUp() {
        bookRepository.deleteAll();
        bookRepository.flush();
        authorRepository.deleteAll();
        authorRepository.flush();
        categoryRepository.deleteAll();
        categoryRepository.flush();

        author = new Author("Лев", "Толстой");
        author = authorRepository.save(author);

        category = new Category();
        category.setName("Художественная литература");
        category.setDescription("Романы");
        category = categoryRepository.save(category);
    }

    @Test
    void getAllBooks_ShouldReturnEmptyList() throws Exception {
        mockMvc.perform(get("/api/books").with(user("admin@library.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void createBook_ShouldReturnCreatedBook() throws Exception {
        CreateBookDTO createBookDTO = new CreateBookDTO();
        createBookDTO.setTitle("Война и мир");
        createBookDTO.setIsbn("978-5-17-123456-7");
        createBookDTO.setPublicationDate(LocalDate.of(1869, 1, 1));
        createBookDTO.setAvailableCopies(5);
        createBookDTO.setAuthorId(author.getId());
        createBookDTO.setCategoryId(category.getId());

        mockMvc.perform(post("/api/books")
                        .with(user("admin@library.com").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(createBookDTO)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Война и мир"))
                .andExpect(jsonPath("$.isbn").value("978-5-17-123456-7"));
    }

    @Test
    void getBookById_WhenBookExists_ShouldReturnBook() throws Exception {
        Book book = new Book("Война и мир", "978-5-17-123456-7",
                LocalDate.of(1869, 1, 1), 5);
        book.setAuthor(author);
        book.setCategory(category);
        book = bookRepository.save(book);

        mockMvc.perform(get("/api/books/{id}", book.getId()).with(user("admin@library.com").roles("USER")))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(book.getId()))
                .andExpect(jsonPath("$.title").value("Война и мир"));
    }

    @Test
    void getBookById_WhenBookNotExists_ShouldReturnNotFound() throws Exception {
        mockMvc.perform(get("/api/books/999").with(user("admin@library.com").roles("USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void searchBooks_ShouldReturnMatchingBooks() throws Exception {
        Book book = new Book("Война и мир", "978-5-17-123456-7",
                LocalDate.of(1869, 1, 1), 5);
        book.setAuthor(author);
        book.setCategory(category);
        bookRepository.save(book);

        mockMvc.perform(get("/api/books/search")
                        .with(user("admin@library.com").roles("USER"))
                        .param("title", "война"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Война и мир"));
    }
}