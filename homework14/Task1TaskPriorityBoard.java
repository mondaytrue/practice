import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.Map;

enum Priority {
    LOW, MEDIUM, HIGH, CRITICAL
}

class TaskBoard {
    private final EnumMap<Priority, ArrayList<String>> board = new EnumMap<>(Priority.class);

    public TaskBoard() {
        for (Priority priority : Priority.values()) {
            board.put(priority, new ArrayList<>());
        }
    }

    public void addTask(Priority priority, String task) {
        board.computeIfAbsent(priority, p -> new ArrayList<>()).add(task);
    }

    public int getTasksCount(Priority priority) {
        return board.getOrDefault(priority, new ArrayList<>()).size();
    }

    public int getTotalCount() {
        int total = 0;
        for (Priority priority : Priority.values()) {
            total += getTasksCount(priority);
        }
        return total;
    }

    public EnumMap<Priority, ArrayList<String>> getBoard() {
        return board;
    }

    public void printBoard() {
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            System.out.printf("  %-10s (%d шт.): %s%n",
                    "[" + entry.getKey() + "]", entry.getValue().size(), entry.getValue());
        }
    }
}

public class Task1TaskPriorityBoard {

    public static int removeCompletedTasks(EnumMap<Priority, ArrayList<String>> board) {
        int removed = 0;
        for (Map.Entry<Priority, ArrayList<String>> entry : board.entrySet()) {
            ArrayList<String> tasks = entry.getValue();
            Iterator<String> it = tasks.iterator();
            while (it.hasNext()) {
                String task = it.next();
                if (task.contains("[DONE]")) {
                    it.remove();
                    removed++;
                    System.out.printf("%-10s Видалено через Iterator.remove(): %s%n",
                     "[" + entry.getKey() + "]", task);
                }
            }
        }
        return removed;
    }

    public static void main(String[] args) {
        System.out.println("ДОШКА ПРІОРИТЕТІВ ЗАДАЧ");

        TaskBoard taskBoard = new TaskBoard();
        taskBoard.addTask(Priority.LOW, "Оновити README проєкту");
        taskBoard.addTask(Priority.LOW, "Очистити старі логи [DONE]");
        taskBoard.addTask(Priority.MEDIUM, "Додати unit-тести для сервісу");
        taskBoard.addTask(Priority.MEDIUM, "Налаштувати GitHub Actions [DONE]");
        taskBoard.addTask(Priority.HIGH, "Оптимізувати SQL-запит");
        taskBoard.addTask(Priority.HIGH, "Виправити баг авторизації [DONE]");
        taskBoard.addTask(Priority.CRITICAL, "Усунути витік пам'яті на проді");
        taskBoard.addTask(Priority.CRITICAL, "Відновити резервну копію БД [DONE]");

        System.out.println("[1.ПОЧАТКОВИЙ СТАН ДОШКИ (ПОРЯДОК ENUM: LOW -> CRITICAL)]:");
        taskBoard.printBoard();
        System.out.println("Загальна кількість задач на дошці: " + taskBoard.getTotalCount());

        System.out.println();
        System.out.println("[2.ПЕРЕВІРКА ЗАБОРОНИ NULL-КЛЮЧА В ENUMMAP]:");
        System.out.println("Спроба виконати board.put(null, ...):");
        try {
            taskBoard.getBoard().put(null, new ArrayList<>());
        } catch (NullPointerException e) {
            System.out.println("Перехоплено NullPointerException! EnumMap не дозволяє null-ключі (індексація за enum.ordinal()).");
        }

        System.out.println();
        System.out.println("[3.БЕЗПЕЧНЕ ОЧИЩЕННЯ ВИКОНАНИХ ЗАДАЧ ([DONE]) ЧЕРЕЗ ITERATOR.REMOVE()]:");
        int removed = removeCompletedTasks(taskBoard.getBoard());
        System.out.println("Всього очищено виконаних задач: " + removed);

        System.out.println();
        System.out.println("[4. АКТУАЛЬНИЙ СТАН ДОШКИ ПІСЛЯ ОЧИЩЕННЯ]:");
        taskBoard.printBoard();
        System.out.println("  Залишилося активних задач: " + taskBoard.getTotalCount());
    }
}
