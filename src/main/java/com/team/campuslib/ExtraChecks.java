package com.team.campuslib;

import com.team.campuslib.model.Book;
import com.team.campuslib.model.Role;
import com.team.campuslib.observer.DataChangeListener;
import com.team.campuslib.observer.DataChangePublisher;
import com.team.campuslib.observer.DataChangeType;
import com.team.campuslib.service.AuthService;
import com.team.campuslib.model.Member;
import com.team.campuslib.model.User;
import com.team.campuslib.service.BookService;
import com.team.campuslib.service.MemberService;
import com.team.campuslib.util.DatabaseManager;
import com.team.campuslib.util.SeedDataInitializer;
import com.team.campuslib.util.Transactions;

import java.util.ArrayList;
import java.util.List;

public class ExtraChecks {

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }
        System.out.println("PASS: " + name);
    }

    private static void expectError(String name, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            System.out.println("PASS: " + name + " -> " + e.getMessage());
            return;
        }
        throw new AssertionError("FAIL: " + name);
    }

    public static void main(String[] args) {
        SeedDataInitializer.seedIfEmpty();

        AuthService auth = new AuthService();
        BookService books = new BookService();
        String tag = String.valueOf(System.nanoTime());
        String username = "stu" + tag;
        String adminUsername = "adm" + tag;
        String studentUsername = "newstu" + tag;
        String signupUsername = "signup" + tag;

        List<DataChangeType> events = new ArrayList<>();

       MemberService members = new MemberService();
       Member testMember = new Member(
               "Extra Checks Member",
               "extra" + tag + "@campuslib.test",
               "0000000000");
        Member studentMember = new Member(
                "Extra Checks Student Member",
                "studentmember" + tag + "@campuslib.test",
                "0000000000");

          auth.login("admin", "admin123");
          members.addMember(testMember);
        DataChangeListener listener = events::add;

        try {
            auth.login("admin", "admin123");
            DataChangePublisher.getInstance().subscribe(listener);

            Book book = new Book("Observer Check " + tag, "Tester", null, null, 1);
            books.addBook(book);
            check("BOOKS event published after addBook",
                    events.contains(DataChangeType.BOOKS));

            DataChangePublisher.getInstance().unsubscribe(listener);
            events.clear();
            books.deleteBook(book.getId());
            check("no event after unsubscribe", events.isEmpty());
          auth.registerStudent(username, "secret1", testMember.getId());
           auth.logout();
           check("registered student can log in",
                   auth.login(username, "secret1").getRole() == Role.STUDENT);

           expectError("null member ID rejected",
                   () -> auth.registerStudent("nullmember" + tag, "secret1", null));
           expectError("duplicate username rejected",
                   () -> auth.registerStudent(username, "secret1", testMember.getId()));
           expectError("short password rejected",
                   () -> auth.registerStudent("another" + tag, "123", testMember.getId()));
            auth.login("admin", "admin123");

          User createdAdmin = auth.createUser(
                  adminUsername, "adminpass", Role.ADMIN, null);
          check("admin user created",
                  createdAdmin.getRole() == Role.ADMIN);
          members.addMember(studentMember);

          User createdStudent = auth.createUser(
                  studentUsername, "studentpass", Role.STUDENT,
                  studentMember.getId());
          check("student user created",
                  createdStudent.getRole() == Role.STUDENT);

          expectError("admin cannot be linked to a member",
                  () -> auth.createUser(
                          "badadmin" + tag, "adminpass", Role.ADMIN,
                          studentMember.getId()));

          User signedUpStudent = auth.signUp(
                  "Signup Member " + tag,
                  "signup" + tag + "@campuslib.test",
                  "0000000000",
                  signupUsername,
                  "secret1");

          check("public signup creates student account",
                  signedUpStudent.getRole() == Role.STUDENT);

          System.out.println("\nALL EXTRA CHECKS PASSED!");

        } finally {
            DataChangePublisher.getInstance().unsubscribe(listener);
            Transactions.write(em -> {
               em.createQuery("DELETE FROM User u WHERE u.username IN :names")
                       .setParameter("names", List.of(
                               username, adminUsername, studentUsername,
                               signupUsername))
                       .executeUpdate();
               return null;
           });
         auth.login("admin", "admin123");
          members.deleteMember(testMember.getId());
          members.deleteMember(studentMember.getId());
          Transactions.write(em -> {
              em.createQuery(
                      "DELETE FROM Member m WHERE m.email = :email")
                      .setParameter(
                              "email",
                              "signup" + tag + "@campuslib.test")
                      .executeUpdate();
              return null;
          });
            DatabaseManager.getInstance().shutdown();
        }
    }
}
