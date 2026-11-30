//Задача 1
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        
        System.out.print("Введите ФИО: ");
        String fio = sc.nextLine();
        System.out.print("Введите ИНН: ");
        String inn = sc.nextLine();

        try {
            if (!isValidINN(inn)) {
                throw new InvalidINNException("Недействительный ИНН: " + inn);
            }
            System.out.println("Заказ успешно оформлен для " + fio);
        } catch (InvalidINNException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
        
        sc.close();
    }

    static boolean isValidINN(String inn) {
        if (inn.length() != 10 && inn.length() != 12) return false;
        for (char c : inn.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }
}

class InvalidINNException extends Exception {
    public InvalidINNException(String message) {
        super(message);
    }
}



//Задача 2
import java.util.Arrays;
import java.util.Comparator;

public class Main {
    public static void main(String[] args) {
        Student[] students = {
            new Student("Иванов", 4.5),
            new Student("Петров", 3.8),
            new Student("Сидоров", 4.9)
        };

        Arrays.sort(students, Comparator.comparingDouble(Student::getGpa).reversed());

        System.out.println("Отсортированные студенты:");
        for (Student s : students) {
            System.out.println(s);
        }

        try {
            Student found = findStudentByName(students, "Сидоров");
            System.out.println("Найден: " + found);
        } catch (StudentNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        try {
            Student found = findStudentByName(students, "Смирнов");
            System.out.println("Найден: " + found);
        } catch (StudentNotFoundException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    static Student findStudentByName(Student[] students, String name) throws StudentNotFoundException {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        throw new StudentNotFoundException("Студент с именем " + name + " не найден");
    }
}

class StudentNotFoundException extends Exception {
    public StudentNotFoundException(String message) {
        super(message);
    }
}

class Student {
    private String name;
    private double gpa;

    public Student(String name, double gpa) {
        this.name = name;
        this.gpa = gpa;
    }

    public String getName() { return name; }
    public double getGpa() { return gpa; }

    @Override
    public String toString() {
        return "Student{" + name + ", gpa=" + gpa + "}";
    }
}
