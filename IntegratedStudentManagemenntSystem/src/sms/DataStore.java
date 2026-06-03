package sms;

import java.io.*;
import java.util.ArrayList;

public class DataStore {

    // ===============================
    // CENTRAL DATA COLLECTIONS
    // ===============================
    public static ArrayList<Student> students = new ArrayList<>();
    public static ArrayList<Faculty> facultyList = new ArrayList<>();
    public static ArrayList<Subject> subjects = new ArrayList<>();

    // ===============================
    // FILE NAMES
    // ===============================
    private static final String STUDENT_FILE = "students.dat";
    private static final String FACULTY_FILE = "faculty.dat";
    private static final String SUBJECT_FILE = "subjects.dat";

    // ===============================
    // SAVE ALL DATA
    // ===============================
    public static void saveData() {
        saveObject(STUDENT_FILE, students);
        saveObject(FACULTY_FILE, facultyList);
        saveObject(SUBJECT_FILE, subjects);
    }

    // ===============================
    // LOAD ALL DATA
    // ===============================
    public static void loadData() {
        students = loadObject(STUDENT_FILE);
        facultyList = loadObject(FACULTY_FILE);
        subjects = loadObject(SUBJECT_FILE);
    }

    // ===============================
    // GENERIC SAVE METHOD
    // ===============================
    private static void saveObject(String fileName, Object data) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(fileName))) {

            oos.writeObject(data);

        } catch (IOException e) {
            System.out.println("Error saving " + fileName);
        }
    }

    // ===============================
    // GENERIC LOAD METHOD
    // ===============================
    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> loadObject(String fileName) {
        File file = new File(fileName);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(file))) {

            return (ArrayList<T>) ois.readObject();

        } catch (Exception e) {
            System.out.println("Error loading " + fileName);
            return new ArrayList<>();
        }
    }
}
