package com.team.campuslib.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.Locale;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import com.team.campuslib.controller.preview.BookPreviewRow;

import java.util.List;

public class BookController {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> searchTypeComboBox;

    @FXML
    private TableView<BookPreviewRow> booksTable;

    @FXML
    private TableColumn<BookPreviewRow, String> titleColumn;

    @FXML
    private TableColumn<BookPreviewRow, String> authorColumn;

    @FXML
    private TableColumn<BookPreviewRow, String> isbnColumn;

    @FXML
    private TableColumn<BookPreviewRow, String> categoryColumn;

    @FXML
    private TableColumn<BookPreviewRow, Number> availableCopiesColumn;

    @FXML
    private TableColumn<BookPreviewRow, Void> actionsColumn;


    @FXML
    private void initialize() {
        configureTableColumns();

        searchTypeComboBox.getItems().setAll(
                "Title", "Author", "ISBN", "Category"
        );
        searchTypeComboBox.setValue("Title");

        searchField.textProperty().addListener(
                (observable, oldValue, newValue) -> refreshBooks()
        );

        searchTypeComboBox.valueProperty().addListener(
                (observable, oldValue, newValue) -> refreshBooks()
        );

        refreshBooks();
    }

    private void configureTableColumns() {
        titleColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().title()
                )
        );

        authorColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().author()
                )
        );

        isbnColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().isbn()
                )
        );

        categoryColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().category()
                )
        );

        availableCopiesColumn.setCellValueFactory(
                cellData -> new SimpleIntegerProperty(
                        cellData.getValue().availableCopies()
                )
        );

        // TODO: Add role-based Add/Edit/Delete/Borrow actions after the
        // approved role-passing and service-integration steps.
    }

    /**
     * Temporary frontend-only sample data.
     *
     * TODO: Replace this sample loader with the approved BookService
     * data contract during backend integration.
     */
    private List<BookPreviewRow> loadSampleBooks() {
        return List.of(
                new BookPreviewRow(
                        1,
                        "Clean Code",
                        "Robert C. Martin",
                        "9780132350884",
                        "Programming",
                        3
                ),
                new BookPreviewRow(
                        2,
                        "Effective Java",
                        "Joshua Bloch",
                        "9780134685991",
                        "Programming",
                        2
                ),
                new BookPreviewRow(
                        3,
                        "Introduction to Algorithms",
                        "Thomas H. Cormen",
                        "9780262046305",
                        "Computer Science",
                        1
                ),
                new BookPreviewRow(
                        4,
                        "The Pragmatic Programmer",
                        "David Thomas",
                        "9780135957059",
                        "Software Engineering",
                        4
                ),
                new BookPreviewRow(
                        5,
                        "Design Patterns",
                        "Erich Gamma",
                        "9780201633610",
                        "Software Engineering",
                        0
                ),
                new BookPreviewRow(
                        6,
                        "The Art of Statistics",
                        "David Spiegelhalter",
                        "9781541618510",
                        "Mathematics",
                        2
                )
        );
    }

    private void refreshBooks() {
        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        String selectedField = searchTypeComboBox.getValue();

        List<BookPreviewRow> matchingBooks = loadSampleBooks().stream()
                .filter(book -> {
                    if (query.isBlank()) {
                        return true;
                    }

                    String value = switch (
                            selectedField == null ? "Title" : selectedField
                            ) {
                        case "Author" -> book.author();
                        case "ISBN" -> book.isbn();
                        case "Category" -> book.category();
                        default -> book.title();
                    };

                    return value != null
                            && value.toLowerCase(Locale.ROOT).contains(query);
                })
                .toList();

        booksTable.setItems(
                FXCollections.observableArrayList(matchingBooks)
        );
    }
}