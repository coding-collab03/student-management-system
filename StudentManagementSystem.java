import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.util.HashMap;
import java.util.Map;

public class StudentManagementSystem extends Application {

    /* ===================== DATA MODELS ===================== */

    public static class Student {
        private String id;
        private String name;
        private String program;
        private Map<String, String> enrolledCourses = new HashMap<>();

        public Student(String id, String name, String program) {
            this.id = id;
            this.name = name;
            this.program = program;
        }

        public String getId() { return id; }
        public String getName() { return name; }
        public String getProgram() { return program; }
        public Map<String, String> getEnrolledCourses() { return enrolledCourses; }

        public void setName(String name) { this.name = name; }
        public void setProgram(String program) { this.program = program; }

        @Override
        public String toString() {
            return name + " (" + id + ")";
        }
    }

    /* ===================== DATA STORAGE ===================== */

    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<String> courses = FXCollections.observableArrayList();

    private TableView<Student> studentTable;

    /* ===================== APPLICATION ===================== */

    @Override
    public void start(Stage stage) {
        stage.setTitle("Student Management System");

        BorderPane root = new BorderPane();
        root.setTop(createMenuBar());
        root.setCenter(createStudentTable());

        Scene scene = new Scene(root, 900, 500);
        stage.setScene(scene);
        stage.show();
    }

    /* ===================== MENU BAR ===================== */

    private MenuBar createMenuBar() {

        Menu studentMenu = new Menu("Students");
        MenuItem addStudent = new MenuItem("Add Student");
        MenuItem updateStudent = new MenuItem("Update Student");
        MenuItem viewStudents = new MenuItem("View Students");

        addStudent.setOnAction(e -> addStudentDialog());
        updateStudent.setOnAction(e -> updateStudentDialog());
        viewStudents.setOnAction(e -> studentTable.refresh());

        studentMenu.getItems().addAll(addStudent, updateStudent, viewStudents);

        Menu courseMenu = new Menu("Courses");
        MenuItem addCourse = new MenuItem("Add Course");
        addCourse.setOnAction(e -> addCourseDialog());
        courseMenu.getItems().add(addCourse);

        Menu enrollmentMenu = new Menu("Enrollment");
        MenuItem enroll = new MenuItem("Enroll Student");
        enroll.setOnAction(e -> enrollStudentDialog());
        enrollmentMenu.getItems().add(enroll);

        Menu gradeMenu = new Menu("Grades");
        MenuItem assignGrade = new MenuItem("Assign Grade");
        assignGrade.setOnAction(e -> assignGradeDialog());
        gradeMenu.getItems().add(assignGrade);

        return new MenuBar(studentMenu, courseMenu, enrollmentMenu, gradeMenu);
    }

    /* ===================== STUDENT TABLE ===================== */

    private TableView<Student> createStudentTable() {
        studentTable = new TableView<>(students);

        TableColumn<Student, String> idCol = new TableColumn<>("Student ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> programCol = new TableColumn<>("Program");
        programCol.setCellValueFactory(new PropertyValueFactory<>("program"));

        studentTable.getColumns().addAll(idCol, nameCol, programCol);
        studentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        return studentTable;
    }

    /* ===================== ADD STUDENT ===================== */

    private void addStudentDialog() {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle("Add Student");

        GridPane grid = createForm();
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField programField = new TextField();

        grid.addRow(0, new Label("Student ID:"), idField);
        grid.addRow(1, new Label("Name:"), nameField);
        grid.addRow(2, new Label("Program:"), programField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                if (idField.getText().isEmpty() || nameField.getText().isEmpty()) {
                    showError("All fields are required.");
                    return null;
                }
                return new Student(idField.getText(), nameField.getText(), programField.getText());
            }
            return null;
        });

        dialog.showAndWait().ifPresent(students::add);
    }

    /* ===================== UPDATE STUDENT ===================== */

    private void updateStudentDialog() {
        Student selected = studentTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a student to update.");
            return;
        }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Update Student");

        GridPane grid = createForm();
        TextField nameField = new TextField(selected.getName());
        TextField programField = new TextField(selected.getProgram());

        grid.addRow(0, new Label("Name:"), nameField);
        grid.addRow(1, new Label("Program:"), programField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                selected.setName(nameField.getText());
                selected.setProgram(programField.getText());
                studentTable.refresh();
            }
            return null;
        });

        dialog.showAndWait();
    }

    /* ===================== ADD COURSE ===================== */

    private void addCourseDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Add Course");
        dialog.setHeaderText(null);
        dialog.setContentText("Course Name:");

        dialog.showAndWait().ifPresent(course -> {
            if (course.trim().isEmpty()) {
                showError("Course name cannot be empty.");
            } else {
                courses.add(course);
            }
        });
    }

    /* ===================== ENROLLMENT ===================== */

    private void enrollStudentDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Enroll Student");

        GridPane grid = createForm();
        ComboBox<Student> studentBox = new ComboBox<>(students);
        ComboBox<String> courseBox = new ComboBox<>(courses);

        grid.addRow(0, new Label("Student:"), studentBox);
        grid.addRow(1, new Label("Course:"), courseBox);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                if (studentBox.getValue() == null || courseBox.getValue() == null) {
                    showError("Select both student and course.");
                } else {
                    studentBox.getValue()
                            .getEnrolledCourses()
                            .putIfAbsent(courseBox.getValue(), "Not Assigned");
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    /* ===================== GRADING ===================== */

    private void assignGradeDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Assign Grade");

        GridPane grid = createForm();
        ComboBox<Student> studentBox = new ComboBox<>(students);
        ComboBox<String> courseBox = new ComboBox<>();
        TextField gradeField = new TextField();

        studentBox.setOnAction(e -> {
            Student s = studentBox.getValue();
            if (s != null) {
                courseBox.setItems(FXCollections.observableArrayList(s.getEnrolledCourses().keySet()));
            }
        });

        grid.addRow(0, new Label("Student:"), studentBox);
        grid.addRow(1, new Label("Course:"), courseBox);
        grid.addRow(2, new Label("Grade:"), gradeField);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                if (studentBox.getValue() == null || courseBox.getValue() == null ||
                        gradeField.getText().isEmpty()) {
                    showError("All fields are required.");
                } else {
                    studentBox.getValue()
                            .getEnrolledCourses()
                            .put(courseBox.getValue(), gradeField.getText());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    /* ===================== HELPERS ===================== */

    private GridPane createForm() {
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(15));
        grid.setHgap(10);
        grid.setVgap(10);
        return grid;
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
