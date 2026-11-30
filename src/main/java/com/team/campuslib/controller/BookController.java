package com.team.campuslib.controller;

import com.team.campuslib.model.Book;
import com.team.campuslib.service.BookService;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.util.List;
import java.util.Locale;

import com.team.campuslib.model.User;
import com.team.campuslib.service.LoanService;
import com.team.campuslib.util.SessionManager;

import javafx.scene.control.Alert;





public class BookController {

    private final BookService bookService = new BookService();

    private final LoanService loanService = new LoanService();

    @FXML
    private Button addBookButton;

    private String demoRole;

    private Node defaultPlaceholder;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> searchTypeComboBox;

    @FXML
    private TableView<Book> booksTable;

    @FXML
    private TableColumn<Book, String> titleColumn;

    @FXML
    private TableColumn<Book, String> authorColumn;

    @FXML
    private TableColumn<Book, String> isbnColumn;

    @FXML
    private TableColumn<Book, String> categoryColumn;

    @FXML
    private TableColumn<Book, Number> availableCopiesColumn;

    @FXML
    private TableColumn<Book, Void> actionsColumn;

    @FXML
    private void initialize() {
        defaultPlaceholder = booksTable.getPlaceholder();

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
                new TableCell<Book, Void>() {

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

                        borrowButton.setDisable(false);
                        borrowButton.setOnAction(event -> {
                            Book book = getTableRow() == null
                                    ? null
                                    : getTableRow().getItem();

                            if (book != null) {
                                handleBorrow(book);
                            }
                        });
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
                            Book book = getTableRow() == null
                                    ? null
                                    : getTableRow().getItem();

                            borrowButton.setDisable(
                                    book == null
                                            || book.getAvailableCopies() <= 0);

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

        // Actions stay disabled until Login is connected to the session.
        button.setDisable(true);

        return button;
    }

    private void configureTableColumns() {
        titleColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getTitle()
                )
        );

        authorColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getAuthor()
                )
        );

        isbnColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getIsbn()
                )
        );

        categoryColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getCategory()
                )
        );

        availableCopiesColumn.setCellValueFactory(
                cellData -> new SimpleIntegerProperty(
                        cellData.getValue().getAvailableCopies()
                )
        );
    }


    private void handleBorrow(Book book) {
        User user = SessionManager.getInstance().getCurrentUser();

        if (user == null || user.getMemberId() == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Your account is not linked to a library member.");
            return;
        }

        try {
            loanService.borrowBook(book.getId(), user.getMemberId());
            refreshBooks();
            showAlert(Alert.AlertType.INFORMATION,
                    "You borrowed \"" + book.getTitle()
                            + "\". Please return it within 14 days.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showAlert(Alert.AlertType.WARNING, exception.getMessage());
        } catch (RuntimeException exception) {
            exception.printStackTrace();
            showAlert(Alert.AlertType.ERROR,
                    "Unable to borrow this book. Please try again.");
        }
    }

    private void showAlert(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.setHeaderText(null);
        alert.initOwner(booksTable.getScene().getWindow());
        alert.showAndWait();
    }




    private void refreshBooks() {
        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim();

        String selectedType = searchTypeComboBox.getValue() == null
                ? "Title"
                : searchTypeComboBox.getValue();

        try {
            List<Book> books = query.isBlank()
                    ? bookService.getAllBooks()
                    : bookService.searchBooks(
                    selectedType.toLowerCase(Locale.ROOT), query);

            booksTable.setItems(FXCollections.observableArrayList(books));
            booksTable.setPlaceholder(defaultPlaceholder);

        } catch (RuntimeException exception) {
            exception.printStackTrace();
            booksTable.setItems(FXCollections.observableArrayList());
            booksTable.setPlaceholder(new Label("Unable to load books."));
        }
    }
}