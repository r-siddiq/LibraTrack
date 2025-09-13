// @author Rahim Siddiq
// Shelf.java
// 07/06/2024

import Utilities.Code;
import java.util.*;

public class Shelf {
    // Constants
    public static final int SHELF_NUMBER_ = 0;
    public static final int SUBJECT_ = 1;

    // Fields
    private String subject;
    private int shelfNumber;
    private HashMap<Book, Integer> books;

    // Constructors
    @Deprecated
    public Shelf() {
        // Deprecated
        this(0, "");
    }

    public Shelf(int shelfNumber, String subject) {
        this.subject = subject;
        this.shelfNumber = shelfNumber;
        this.books = new HashMap<>();
    }

    // Setters and Getters
    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getShelfNumber() {
        return shelfNumber;
    }

    public void setShelfNumber(int shelfNumber) {
        this.shelfNumber = shelfNumber;
    }

    public HashMap<Book, Integer> getBooks() {
        return books;
    }

    public void setBooks(HashMap<Book, Integer> books) {
        this.books = books;
    }

    // equals() and hashCode()
    // Equals and hashCode() both use the shelfNumber and subject fields.
    // The HashMap is NOT used in either equals() or hashCode()
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Shelf)) return false;
        Shelf shelf = (Shelf) o;
        return getShelfNumber() == shelf.getShelfNumber() && Objects.equals(getSubject(), shelf.getSubject());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSubject(), getShelfNumber());
    }

    // toString()
    // Returns a string that looks like:
    // 2 : education
    // Where 2 is the shelfNumber field and education is the subject
    @Override
    public String toString() {
        return shelfNumber + " : " + subject;
    }

    // getBookCount(Book book)
    // This returns the count of the book parameter stored on the shelf. If the book is not stored on the shelf it
    // should return a -1
    public int getBookCount(Book book) {
        return books.getOrDefault(book, -1);
    }

    // addBook(Book book)
    // Adds the parameter 'book' to the HashMap of books stored on the shelf
    // If the book already exists in the HashMap, the count should be incremented, and a SUCCESS code
    // should be returned.
    // If the book does NOT exist on the shelf, and the subject matches, add the book to the shelf, set the
    // count of the book to 1, and return a SUCCESS Code.
    // If the book does NOT exist on the shelf, and the subject DOES NOT match, return a
    // SHELF_SUBJECT_MISMATCH_ERROR Code.
    // If the book is successfully added, print a message that displays the toString for the Book, concatenated
    // with " added to shelf " concatenated with the toString of the current Shelf.
    public Code addBook(Book book) {
        if (books.containsKey(book)) {
            books.put(book, books.get(book) + 1);
            System.out.println(book + " added to shelf " + this);
            return Code.SUCCESS;
        } else {
            if (book.getSubject().equalsIgnoreCase(subject)) {
                books.put(book, 1);
                System.out.println(book + " added to shelf " + this);
                return Code.SUCCESS;
            } else {
                return Code.SHELF_SUBJECT_MISMATCH_ERROR;
            }
        }
    }

    // removeBook(Book book)
    // If the parameter book is not present in the books hashMap, return a
    // BOOK_NOT_IN_INVENTORY_ERROR Code and print a message like
    // Hitchhikers Guide To the Galaxy is not on shelf sci-fi
    // If the parameter book IS present in the books hashMap but has a count of 0, return a
    // BOOK_NOT_IN_INVENTORY_ERROR Code and print a message like
    // No copies of Hitchhikers Guide To the Galaxy remain on shelf sci-fi
    // If the parameter book is in the books hashMap and the count is greater than 0 decrement the count of
    // books in the hashMap, return a SUCCESS Code and print a message like
    // Hitchhikers Guide To the Galaxy successfully removed from shelf sci-fi
    public Code removeBook(Book book) {
        if (!books.containsKey(book)) {
            System.out.println(book + " is not on shelf " + subject);
            return Code.BOOK_NOT_IN_INVENTORY_ERROR;
        } else {
            if (books.get(book) == 0) {
                System.out.println("No copies of " + book + " remain on shelf " + subject);
                return Code.BOOK_NOT_IN_INVENTORY_ERROR;
            } else {
                books.put(book, books.get(book) - 1);
                System.out.println(book + " successfully removed from shelf " + subject);
                return Code.SUCCESS;
            }
        }
    }

    // listBooks()
    // Returns a String listing all of the books on the shelf. The listing of books should match the following
    // (Each of the following is a separate shelf):
    // 2 books on shelf: 2 : education
    // Headfirst Java by Grady Booch ISBN:1337 2
    // 1 book on shelf: 3 : Adventure
    // Count of Monte Cristo by Alexandre Dumas ISBN:5297 1
    // 3 books on shelf: 1 : sci-fi
    // Hitchhiker's Guide To the Galaxy by Douglas Adams ISBN:42-w-87 2
    // Way of Kings by Brandon Sanderson ISBN:23-u-32 0
    // Dune by Frank Herbert ISBN:34-w-34 1
    public String listBooks() {
        StringBuilder list = new StringBuilder();
        int bookCount = books.values().stream().mapToInt(Integer::intValue).sum();
        list.append(bookCount).append(" book").append(bookCount != 1 ? "s" : "").append(" on shelf: ")
                .append(shelfNumber).append(" : ").append(subject);
        for (Map.Entry<Book, Integer> entry : books.entrySet()) {
            list.append("\n").append(entry.getKey().toString()).append(" ").append(entry.getValue());
        }
        return list.toString();
    }
}