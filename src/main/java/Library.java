// @author: Rahim Siddiq
// Library.java
// 07/13/2024

import Utilities.Code;
import java.util.*;
import java.io.*;
import java.time.*;

public class Library {
    public static final int LENDING_LIMIT = 5;
    private String name;

    public String getName() {
        return name;
    }
    private static int libraryCard;
    private List<Reader> readers;
    private HashMap<String, Shelf> shelves;
    private HashMap<Book, Integer> books;

    // Constructor initializes the library with a name and empty lists for readers, shelves, and books
    public Library(String name) {
        this.name = name;
        readers = new ArrayList<>();
        shelves = new HashMap<>();
        books = new HashMap<>();
    }

    // Initializes the library from a CSV file
    public Code init(String fileName) {
        try (Scanner sc = new Scanner(new File(fileName))) {
            int bookNum = convertInt(sc.nextLine(), Code.BOOK_COUNT_ERROR);
            if (bookNum < 0) {
                return Code.BOOK_COUNT_ERROR;
            }
            Code bookInitResult = initBooks(bookNum, sc);
            if (bookInitResult != Code.SUCCESS) {
                return bookInitResult;
            }
            int shelfNum = convertInt(sc.nextLine(), Code.SHELF_NUMBER_PARSE_ERROR);
            if (shelfNum < 0) {
                return Code.SHELF_COUNT_ERROR;
            }
            Code shelfInitResult = initShelves(shelfNum, sc);
            if (shelfInitResult != Code.SUCCESS) {
                return shelfInitResult;
            }
            int readerNum = convertInt(sc.nextLine(), Code.READER_COUNT_ERROR);
            if (readerNum < 0) {
                return Code.READER_COUNT_ERROR;
            }
            Code readerInitResult = initReaders(readerNum, sc);
            if (readerInitResult != Code.SUCCESS) {
                return readerInitResult;
            }
        } catch (FileNotFoundException e) {
            return Code.FILE_NOT_FOUND_ERROR;
        }
        return Code.SUCCESS;
    }

    // Lists all books in the library
    public int listBooks() {
        int nBooks = 0;
        for (Book b : books.keySet()) {
            System.out.println(books.get(b) + " copies of " + b);
            nBooks += books.get(b);
        }
        return nBooks;
    }

    // Parses book information from the scanner and adds books to the library
    private Code initBooks(int bookCount, Scanner sc) {
        if (bookCount < 1) {
            return Code.LIBRARY_ERROR;
        }
        System.out.println("parsing " + bookCount + " books");
        for (int i = 0; i < bookCount; i++) {
            String bookLine = sc.nextLine();
            System.out.println("parsing book: " + bookLine);
            String[] attr = bookLine.split(",");
            if (attr.length < 6) {
                System.out.println("Book data is incomplete: " + Arrays.toString(attr));
                return Code.BOOK_COUNT_ERROR;
            }
            int page = convertInt(attr[3], Code.PAGE_COUNT_ERROR);
            LocalDate date = convertDate(attr[5], Code.DATE_CONVERSION_ERROR);
            if (page < 0) {
                return Code.PAGE_COUNT_ERROR;
            }
            Book b = new Book(attr[0], attr[1], attr[2], page, attr[4], date);
            addBook(b);
        }
        System.out.println("SUCCESS");
        listBooks();
        return Code.SUCCESS;
    }



    // Parses shelf information from the scanner and adds shelves to the library
    private Code initShelves(int shelvesNo, Scanner sc) {
        if (shelvesNo < 1) {
            return Code.SHELF_COUNT_ERROR;
        }
        for (int i = 0; i < shelvesNo; i++) {
            String line = sc.nextLine();
            String[] splitLine = line.split(",");

            int numFields = 2;
            int splitLineLength = splitLine.length;
            if (splitLineLength != numFields) {
                System.out.println("Expected " + numFields + " fields, found " + splitLineLength);
                return Code.SHELF_NUMBER_PARSE_ERROR;
            }
            String shelfNumberString = splitLine[Shelf.SHELF_NUMBER_];
            String subject = splitLine[Shelf.SUBJECT_];

            int shelfNumber = convertInt(shelfNumberString, Code.SHELF_COUNT_ERROR);
            if (shelfNumber <= 0) {
                return Code.SHELF_NUMBER_PARSE_ERROR;
            }

            Shelf shelf = new Shelf(shelfNumber, subject);
            addShelf(shelf);
        }
        int numShelves = shelves.size();
        if (numShelves != shelvesNo) {
            return Code.SHELF_NUMBER_PARSE_ERROR;
        }
        return Code.SUCCESS;
    }

    // Parses reader information from the scanner and adds readers to the library
    private Code initReaders(int readerNo, Scanner sc) {
        if (readerNo <= 0) {
            return Code.READER_COUNT_ERROR;
        }
        for (int i = 0; i < readerNo; i++) {
            String readerLine = sc.nextLine();
            String[] attr = readerLine.split(",");
            Reader r;
            int cardNumber = convertInt(attr[0], Code.READER_CARD_NUMBER_ERROR);
            r = new Reader(cardNumber, attr[1], attr[2]);
            int numBooks = convertInt(attr[3], Code.READER_COUNT_ERROR);
            readers.add(r);
            for (int j = 0; j < numBooks; j++) {
                String isbn = attr[4 + 2 * j];
                String date = attr[4 + 2 * j + 1];
                Book b = getBookByISBN(isbn);
                if (b == null) {
                    System.out.println("ERROR");
                }
                if (b != null) {
                    b.setDueDate(convertDate(date, Code.DATE_CONVERSION_ERROR));
                }
                checkOutBook(r, b);
                System.out.println("SUCCESS");
            }
        }
        System.out.println("SUCCESS");
        return Code.SUCCESS;
    }

    // Adds a new book to the library and assigns it to a shelf if available
    public Code addBook(Book newBook) {
        if (books.containsKey(newBook)) {
            books.put(newBook, books.get(newBook) + 1);
            System.out.println(books.get(newBook) + " copies of " + newBook.getTitle() + " in the stacks");
        } else {
            books.put(newBook, 1);
            System.out.println(newBook + " added to the stacks.");
        }
        if (shelves.containsKey(newBook.getSubject())) {
            shelves.get(newBook.getSubject()).addBook(newBook);
            return Code.SUCCESS;
        }
        System.out.println("No shelf for " + newBook.getSubject() + " books");
        return Code.SHELF_EXISTS_ERROR;
    }

    // Returns a book from a reader and adds it back to the library's inventory
    public Code returnBook(Reader reader, Book book) {
        if (reader.getBooks().isEmpty() || !reader.getBooks().contains(book)) {
            System.out.println(reader.getName() + " doesn't have " + book.getTitle() + " checked out");
            return Code.READER_DOESNT_HAVE_BOOK_ERROR;
        }
        Code c = reader.removeBook(book);
        if (c == Code.SUCCESS) {
            System.out.println(reader.getName() + " is returning " + book);
            return returnBook(book);
        } else {
            System.out.println("Could not return " + book);
            return c;
        }
    }

    // Returns a book to the appropriate shelf
    public Code returnBook(Book book) {
        String subj = book.getSubject();
        Shelf s = shelves.get(subj);
        if (s == null) {
            System.out.println("No shelf for " + book);
            return Code.SHELF_EXISTS_ERROR;
        } else {
            s.addBook(book);
            return Code.SUCCESS;
        }
    }

    // Adds a book to a shelf
    private Code addBookToShelf(Book book, Shelf shelf) {
        if (!book.getSubject().equals(shelf.getSubject())) {
            return Code.SHELF_SUBJECT_MISMATCH_ERROR;
        }
        Code addBook = Code.SUCCESS;
        for (int i = 0; i < books.get(book); i++) {
            addBook = shelf.addBook(book);
            if (addBook != Code.SUCCESS) {
                System.out.println("Could not add " + book + " to shelf " + shelf);
            } else {
                System.out.println(book + " added to shelf " + shelf);
            }
        }
        return addBook;
    }

    // Checks out a book to a reader
    public Code checkOutBook(Reader reader, Book book) {
        if (!readers.contains(reader)) {
            System.out.println(reader.getName() + " doesn't have an account here");
            return Code.READER_NOT_IN_LIBRARY_ERROR;
        }
        if (reader.getBooks().size() == LENDING_LIMIT) {
            System.out.println(reader.getName() + " has reached the lending limit, " + LENDING_LIMIT);
            return Code.BOOK_LIMIT_REACHED_ERROR;
        }
        if (!books.containsKey(book)) {
            System.out.println("ERROR: could not find " + book);
            return Code.BOOK_NOT_IN_INVENTORY_ERROR;
        }
        String shelfName = book.getSubject();
        Shelf shelf = shelves.get(shelfName);
        if (shelf == null) {
            System.out.println("no shelf for " + book + " books!");
            return Code.SHELF_EXISTS_ERROR;
        }
        if (shelf.getBooks().get(book) < 1) {
            System.out.println("ERROR: no copies of " + book + " remain");
            return Code.BOOK_NOT_IN_INVENTORY_ERROR;
        }
        if (reader.addBook(book) != Code.SUCCESS) {
            System.out.println("Couldn't checkout " + book);
            return reader.addBook(book);
        }
        Code removeResult = shelf.removeBook(book);
        if (removeResult == Code.SUCCESS) {
            System.out.println(book + " checked out successfully");
        }
        return removeResult;
    }

    // Returns the book associated with the given ISBN
    public Book getBookByISBN(String isbn) {
        for (Book b : books.keySet()) {
            if (b.getISBN().equals(isbn)) {
                return b;
            }
        }
        System.out.println("ERROR: Could not find a book with isbn: " + isbn);
        return null;
    }

    // Returns listShelves(false)
    public int listShelves() {
        return listShelves(false);
    }

    // Lists all shelves and optionally shows the books they contain
    public int listShelves(boolean showbooks) {
        if (showbooks) {
            for (Shelf s : shelves.values()) {
                System.out.println(s.listBooks());
            }
        } else {
            for (Shelf s : shelves.values()) {
                System.out.println(s);
            }
        }
        return shelves.size();
    }

    // Adds a new shelf to the library
    public Code addShelf(String shelfSubject) {
        Shelf sh = new Shelf(shelves.size() + 1, shelfSubject);
        return addShelf(sh);
    }

    // Adds a new shelf to the library and assigns books to it
    public Code addShelf(Shelf shelf) {
        if (shelves.containsValue(shelf)) {
            System.out.println("ERROR: Shelf already exists " + shelf);
            return Code.SHELF_EXISTS_ERROR;
        }

        shelves.put(shelf.getSubject(), shelf);
        for (Book b : books.keySet()) {
            if (b.getSubject().equals(shelf.getSubject())) {
                addBookToShelf(b, shelf);
            }
        }
        return Code.SUCCESS;
    }

    // Returns the shelf associated with the given shelf number
    public Shelf getShelf(Integer shelfNumber) {
        for (Shelf s : shelves.values()) {
            if (s.getShelfNumber() == shelfNumber) {
                return s;
            }
        }
        System.out.println("No shelf number " + shelfNumber + " found");
        return null;
    }

    // Returns the shelf associated with the given subject
    public Shelf getShelf(String subject) {
        if (shelves.containsKey(subject)) {
            return shelves.get(subject);
        } else {
            System.out.println("No shelf for " + subject + " books");
            return null;
        }
    }

    // Lists all readers in the library
    public int listReaders() {
        for (Reader reader : readers) {
            System.out.println(reader);
        }
        return readers.size();
    }

    // Lists all readers and optionally shows their checked out books
    public int listReaders(Boolean showBooks) {
        if (showBooks) {
            for (Reader reader : readers) {
                System.out.println(reader.getName() + "(#" + reader.getCardNumber() + ") has the following books:" + reader.getBooks());
            }
        } else
            listReaders();
        return readers.size();
    }

    // Returns the reader associated with the given card number
    public Reader getReaderByCard(int cardNumber) {
        for (Reader r : readers) {
            if (r.getCardNumber() == cardNumber) {
                return r;
            }
        }
        System.out.println("Could not find a reader with card #" + cardNumber);
        return null;
    }

    // Adds a new reader to the library
    public Code addReader(Reader reader) {
        if (readers.contains(reader)) {
            System.out.println(reader.getName() + " already has an account!");
            return Code.READER_ALREADY_EXISTS_ERROR;
        }
        for (Reader r : readers) {
            if (r.getCardNumber() == r.getCardNumber()) {
                System.out.println(r.getName() + " and " + r.getName() + " have the same card number!");
                return Code.READER_CARD_NUMBER_ERROR;
            }
        }
        readers.add(reader);
        System.out.println(reader.getName() + " added to the library!");
        if (reader.getCardNumber() > libraryCard) {
            libraryCard = reader.getCardNumber();
        }
        return Code.SUCCESS;
    }

    // Removes a reader from the library if they have no books checked out
    public Code removeReader(Reader reader) {
        if (readers.contains(reader)) {
            if (reader.getBooks().isEmpty()) {
                readers.remove(reader);
                return Code.SUCCESS;
            } else {
                System.out.println(reader.getName() + " must return all books!\"");
                return Code.READER_STILL_HAS_BOOKS_ERROR;
            }
        } else {
            System.out.println(reader + " is not part of this Library");
            return Code.READER_NOT_IN_LIBRARY_ERROR;
        }
    }

    // Converts a string to an integer and handles errors
    public static int convertInt(String recordCountString, Code code) {
        int rcs = 0;
        try {
            rcs = Integer.parseInt(recordCountString);
            return rcs;
        } catch (NumberFormatException e) {
            System.out.println("Value which caused the error: " + recordCountString + "\n" + "Error message: " + code.getMessage());
            return code.getCode();
        }
    }

    // Converts a string to a LocalDate object and handles errors
    public static LocalDate convertDate(String date, Code errorCode) {
        if (date.equals("0000")) {
            return LocalDate.of(1970, 1, 1);
        }
        String[] attr = date.split("-");
        if (attr.length != 3) {
            System.out.println("ERROR: date conversion error, could not parse " + date + "\n" + "Using default date (01-jan-1970)");
            return LocalDate.of(1970, 1, 1);
        }
        if ((Integer.parseInt(attr[0]) < 0) || (Integer.parseInt(attr[1]) < 0) || (Integer.parseInt(attr[2]) < 0)) {
            System.out.println("Error converting date: Year " + attr[0] + "\n" + "Error converting date: Month " + attr[1]
                    + "\n" + "Error converting date: Day " + attr[2] + "\n" + "Using default date (01-jan-1970)");
            return LocalDate.of(1970, 1, 1);
        }
        return LocalDate.of(Integer.parseInt(attr[0]), Integer.parseInt(attr[1]), Integer.parseInt(attr[2]));
    }

    // Returns the next library card number
    public static int getLibraryCardNumber() {
        return libraryCard + 1;
    }

    // Returns the Code object associated with the given code number
    public Code errorCode(int codeNumber) {
        Code[] codes = Code.values();
        for (Code code : codes) {
            if (code.getCode() == codeNumber) {
                return code;
            }
        }
        return Code.UNKNOWN_ERROR;
    }
}