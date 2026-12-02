import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

class StudentGradeBook {
    private final String studentName;
    private final HashMap<String, Integer> grades = new HashMap<>();

    public StudentGradeBook(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentName() {
        return studentName;
    }

    public boolean setGrade(String subject, int score) {
        if (subject == null || subject.isBlank() || score < 0 || score > 100) {
            return false;
        }
        grades.put(subject, score);
        return true;
    }

    public int getGrade(String subject) {
        return grades.getOrDefault(subject, 0);
    }

    public double getAverageGrade() {
        if (grades.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (int score : grades.values()) {
            sum += score;
        }
        return sum / grades.size();
    }

    public String getBestSubject() {
        String best = "Немає";
        int bestScore = -1;
        for (Map.Entry<String, Integer> entry : grades.entrySet()) {
            if (entry.getValue() > bestScore) {
                bestScore = entry.getValue();
                best = entry.getKey();
            }
        }
        return best;
    }

    public int removeFailingSubjects(int minPassScore) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = grades.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() < minPassScore) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public HashMap<String, Integer> getGradesCopy() {
        return new HashMap<>(grades);
    }
}

public class Task1StudentGradeBook {
    public static void main(String[] args) {
        StudentGradeBook book = new StudentGradeBook("Ларп Бравлстарсович");

        System.out.println("ЕЛЕКТРОННИЙ ЖУРНАЛ СТУДЕНТА");
        System.out.println("Студент: " + book.getStudentName());

        book.setGrade("Java", 67);
        book.setGrade("Алгоритми", 55);
        book.setGrade("Вища математика", 52);
        book.setGrade("Бази даних", 90);
        book.setGrade("Фізика", 66);

        if (!book.setGrade("Англ", 167)) {
            System.out.println("Відхилено некоректну оцінку: Англ -> 167");
        }

        System.out.println("\nСтан до відсіву (" + book.getGradesCopy().size() + " предметів) ");
        System.out.printf(Locale.US, " Середній бал:      %.2f%n", book.getAverageGrade());
        String best = book.getBestSubject();
        System.out.println(" Найкращий предмет: " + best + " (" + book.getGrade(best) + ")");
        System.out.println(" Оцінка з \"Англійська\" (getOrDefault): " + book.getGrade("Англійська"));

        System.out.println("\nОчищення нескладених предметів (< 60) через Iterator ");
        TreeSet<String> failing = new TreeSet<>();
        for (Map.Entry<String, Integer> entry : book.getGradesCopy().entrySet()) {
            if (entry.getValue() < 60) {
                failing.add(entry.getKey());
            }
        }
        int removed = book.removeFailingSubjects(60);
        System.out.println("Видалено предметів: " + removed + " (" + String.join(", ", failing) + ")");
        System.out.println("Залишилось предметів: " + book.getGradesCopy().size());
        System.out.printf(Locale.US, "Новий середній бал:   %.2f%n", book.getAverageGrade());

        System.out.println("\nПеревірка захисної копії");
        HashMap<String, Integer> copy = book.getGradesCopy();
        copy.clear();
        String mark = book.getGradesCopy().size() == 3 ? "ok" : "neok";
        System.out.println("  Розмір copy після clear(): " + copy.size()
                + " | Розмір у журналі: " + book.getGradesCopy().size() + " " + mark);
    }
}
