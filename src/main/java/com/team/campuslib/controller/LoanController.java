package com.team.campuslib.controller;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import com.team.campuslib.dto.LoanRow;
import com.team.campuslib.model.Role;

import com.team.campuslib.model.LoanStatus;
import com.team.campuslib.model.User;
import com.team.campuslib.service.LoanService;
import com.team.campuslib.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

public class LoanController {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final LoanService loanService = new LoanService();

    @FXML
    private Label pageTitle;

    @FXML
    private Label pageSubtitle;

    @FXML
    private Button borrowBookButton;

    @FXML
    private TableView<LoanRow> loansTable;

    @FXML
    private TableColumn<LoanRow, String> bookTitleColumn;

    @FXML
    private TableColumn<LoanRow, String> memberNameColumn;

    @FXML
    private TableColumn<LoanRow, String> borrowDateColumn;

    @FXML
    private TableColumn<LoanRow, String> dueDateColumn;

    @FXML
    private TableColumn<LoanRow, String> returnDateColumn;

    @FXML
    private TableColumn<LoanRow, String> statusColumn;

    @FXML
    private TableColumn<LoanRow, Void> actionsColumn;

    @FXML
    private Label emptyStateLabel;

    @FXML
    private Label infoLabel;

    @FXML
    private void initialize() {
        bookTitleColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getBookTitle()));

        memberNameColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getMemberName()));

        borrowDateColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        formatDate(cellData.getValue().getBorrowDate())));

        dueDateColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        formatDate(cellData.getValue().getDueDate())));

        returnDateColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        formatDate(cellData.getValue().getReturnDate())));

        statusColumn.setCellValueFactory(
                cellData -> new SimpleStringProperty(
                        cellData.getValue().getStatus().name()));

        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button returnButton = new Button("Return");

            {
                returnButton.getStyleClass().add("primary-button");
                returnButton.setOnAction(event -> {
                    LoanRow loan = getTableRow() == null
                            ? null
                            : getTableRow().getItem();

                    if (loan != null) {
                        handleReturn(loan);
                    }
                });

            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || getTableRow() == null
                        || getTableRow().getItem() == null) {
                    setGraphic(null);
                    return;
                }

                LoanRow loan = getTableRow().getItem();

                boolean canReturn =
                        SessionManager.getInstance().getCurrentUser()
                                .getRole() == Role.ADMIN
                                && loan.getStatus() != LoanStatus.RETURNED;

                returnButton.setVisible(canReturn);
                returnButton.setManaged(canReturn);
                setGraphic(canReturn ? returnButton : null);
            }
        });
        loadLoans();
    }

    public void loadLoans() {
        User user = SessionManager.getInstance().getCurrentUser();

        if (user == null) {
            loansTable.setItems(FXCollections.observableArrayList());
            infoLabel.setText("Please log in to view loans.");
            return;
        }

        boolean isAdmin = user.getRole() == Role.ADMIN;

        pageTitle.setText(isAdmin ? "Loans" : "My Loans");

        pageSubtitle.setText(isAdmin
                ? "Review all borrowing and return activity."
                : "Review your borrowing and return activity.");

        borrowBookButton.setVisible(isAdmin);
        borrowBookButton.setManaged(isAdmin);

        try {
            List<LoanRow> loans = isAdmin
                    ? loanService.getAllLoans()
                    : loanService.getLoansByMember(user.getMemberId());

            loansTable.setItems(FXCollections.observableArrayList(loans));

            infoLabel.setText(isAdmin
                    ? "All loans in the CampusLib library."
                    : "Your loans in the CampusLib library.");

        }  catch (RuntimeException exception) {
            exception.printStackTrace();

            loansTable.setItems(FXCollections.observableArrayList());

            infoLabel.setText(
                    "Unable to load loans. Please try again.");
        }
    }

    @FXML
    private void handleBorrowBook() {
        // TODO: Open the Borrow Book dialog after the Books
        // action is approved. Not part of this commit.
    }

    private void handleReturn(LoanRow loan) {
        try {
            loanService.returnBook(loan.getId());
            loadLoans();

        }  catch (RuntimeException exception)  {
            exception.printStackTrace();

            infoLabel.setText(
                    "Unable to return this book. Please try again.");
        }
    }

    private String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_FORMAT);
    }
}