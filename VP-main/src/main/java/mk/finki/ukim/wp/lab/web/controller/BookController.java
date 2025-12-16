package mk.finki.ukim.wp.lab.web.controller;

import mk.finki.ukim.wp.lab.model.Book;
import mk.finki.ukim.wp.lab.service.AuthorService;
import mk.finki.ukim.wp.lab.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/")
public class BookController {

    private final BookService bookService;
    private final AuthorService authorService;
    // constructor injection (Spring ќе го наполни BookService)
    public BookController(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }
    @GetMapping("book-form")
    public String getAddBookPage(Model model) {

        model.addAttribute("book", null); // add режим
        model.addAttribute("authors", authorService.findAll());

        return "book-form";
    }

    @GetMapping("book-form/{id}")
    public String getEditBookForm(@PathVariable Long id, Model model) {

        Book book = bookService.findById(id);
        if (book == null) {
            return "redirect:/books?error=BookNotFound";
        }

        model.addAttribute("book", book);
        model.addAttribute("authors", authorService.findAll());

        return "book-form"; // го рендерира book-form.html
    }

    @PostMapping("add")
    public String saveBook(@RequestParam String title,
                           @RequestParam String genre,
                           @RequestParam Double averageRating,
                           @RequestParam Long authorId) {

        bookService.save(title, genre, averageRating, authorId);
        return "redirect:/";
    }


    @PostMapping("edit/{bookId}")
    public String editBook(@PathVariable Long bookId,
                           @RequestParam String title,
                           @RequestParam String genre,
                           @RequestParam Double averageRating,
                           @RequestParam Long authorId) {

        bookService.edit(bookId, title, genre, averageRating, authorId);
        return "redirect:/";
    }
    @PostMapping("delete/{id}")
    public String deleteBook(@PathVariable Long id) {
        bookService.deleteById(id);
        return "redirect:/";
    }
    @GetMapping
    public String getBooksPage(@RequestParam(required = false) String error,
                               @RequestParam(required = false) String titleSearch,
                               @RequestParam(required = false) Double minRating,
                               Model model) {

        if (error != null && !error.isEmpty()) {
            model.addAttribute("hasError", true);
            model.addAttribute("error", error);
        }

        List<Book> books;
        if((titleSearch != null && !titleSearch.isEmpty()) || minRating != null){
            books = bookService.searchBooks(titleSearch,minRating);
        }else{
            books = bookService.listAll();
        }

        model.addAttribute("titleSearch",titleSearch);
        model.addAttribute("minRating",minRating);
        model.addAttribute("books",books);

        return "listBooks";
    }
}
