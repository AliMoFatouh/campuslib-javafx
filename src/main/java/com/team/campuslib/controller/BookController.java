package com.team.campuslib.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.Locale;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.layout.HBox;

import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

import com.team.campuslib.controller.preview.BookPreviewRow;

import java.util.List;

public class BookController {

    @FXML
    private Button addBookButton;

    private String demoRole;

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


    public void configureDemoRole(String role) {
        if (!"ADMIN".equals(role) && !"STUDENT".equals(role)) {
            throw new IllegalArgumentException("Unsupported demo role");
        }

        demoRole = role;

        boolean isAdmin = "ADMIN".equals(demoRole);

        addBookButton.setVisible(isAdmin);
        addBookButton.setManaged(isAdmin);
        addBookButton.setDisable(true);

        configureActionCells();
        booksTable.refresh();
    }



    private void configureActionCells() {
        actionsColumn.setSortable(false);

        actionsColumn.setCellFactory(column ->
                new TableCell<BookPreviewRow, Void>() {

                    private final Button editButton =
                            createPreviewButton("Edit", "secondary-button");

                    private final Button deleteButton =
                            createPreviewButton("Delete", "danger-button");

                    private final Button borrowButton =
                            createPreviewButton("Borrow", "primary-button");

                    private final HBox actionButtons = new HBox(6);

                    {
                        actionButtons.setAlignment(Pos.CENTER_LEFT);
                        setAlignment(Pos.CENTER_LEFT);
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        setText(null);
                        setGraphic(null);
                        actionButtons.getChildren().clear();

                        if (empty || demoRole == null) {
                            return;
                        }

                        if ("ADMIN".equals(demoRole)) {
                            actionButtons.getChildren().setAll(
                                    editButton, deleteButton
                            );
                        } else if ("STUDENT".equals(demoRole)) {
                            actionButtons.getChildren().setAll(borrowButton);
                        }

                        setGraphic(actionButtons);
                    }
                }
        );
    }

    private Button createPreviewButton(String text, String styleClass) {
        Button button = new Button(text);

        button.getStyleClass().addAll(
                styleClass,
                "table-action-button"
        );

        // Preview only: no operation is available before service integration.
        button.setDisable(true);

        return button;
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