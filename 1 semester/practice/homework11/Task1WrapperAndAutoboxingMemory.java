import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Task1WrapperAndAutoboxingMemory {

    public static void main(String[] args) {
        System.out.println("================ ДОСЛІДЖЕННЯ WRAPPER CLASSES ТА INTEGER CACHE ================");

        System.out.println("[1. ЕКСПЕРИМЕНТ: INTEGER CACHE [-128..127] (== проти .equals())]:");
        inspectIntegerCache(new int[]{-128, -50, 0, 127, 128, 500, 2026});

        System.out.println();
        System.out.println("[2. AUTOBOXING / UNBOXING ПІД КАПОТОМ ТА ЗАХИСТ ВІД NULL]:");
        demonstrateAutoboxingUnderTheHood();

        System.out.println();
        System.out.println("[3. ПАРСИНГ РЯДКІВ (Integer.parseInt) ТА ЕКСТРЕМУМИ (MAX_VALUE / MIN_VALUE)]:");
        String[] rawPackets = {"  145 ", "-30", "ERR_404", "980", "", null, "2147483647", "-85"};
        List<Integer> validData = parseTelemetryStream(rawPackets);
        printExtremesAndStats(validData);

        System.out.println("==============================================================================");
    }

        public static void inspectIntegerCache(int[] testValues) {
        for (int val : testValues) {
            Integer first = Integer.valueOf(val);
            Integer second = Integer.valueOf(val);

            boolean sameReference = (first == second);
            boolean sameValue = first.equals(second);
            boolean inCache = val >= -128 && val <= 127;

            System.out.printf("  Значення: %5d | (a == b): %-5b | a.equals(b): %-5b | Джерело: %s%n",
                    val, sameReference, sameValue,
                    inCache ? "IntegerCache" : "Новий об'єкт у Heap!");
        }
    }

        public static void demonstrateAutoboxingUnderTheHood() {
        Integer implicitInt = 42;
        Integer explicitInt = Integer.valueOf(42);
        int unboxedInt = implicitInt;
        int explicitUnboxedInt = explicitInt.intValue();

        Double implicitDouble = 3.14;
        Double explicitDouble = Double.valueOf(3.14);
        double unboxedDouble = implicitDouble;
        double explicitUnboxedDouble = explicitDouble.doubleValue();

        Boolean implicitBool = true;
        Boolean explicitBool = Boolean.valueOf(true);
        boolean unboxedBool = implicitBool;
        boolean explicitUnboxedBool = explicitBool.booleanValue();

        System.out.println("  Явне пакування: Integer.valueOf(42) -> " + explicitInt
                + " | Розпакування: .intValue() -> " + explicitUnboxedInt
                + " | Неявно: " + implicitInt + " -> " + unboxedInt);
        System.out.println("  Double: Double.valueOf(3.14) -> " + explicitDouble
                + " | .doubleValue() -> " + explicitUnboxedDouble
                + " | Неявно: " + implicitDouble + " -> " + unboxedDouble);
        System.out.println("  Boolean: Boolean.valueOf(true) -> " + explicitBool
                + " | .booleanValue() -> " + explicitUnboxedBool
                + " | Неявно: " + implicitBool + " -> " + unboxedBool);

        List<Integer> sensors = new ArrayList<>(Arrays.asList(45, null, -12, 88, null, 102));
        System.out.println("  Вхідний список із датчиків (з null): " + sensors);

        int sum = 0;
        List<Integer> nullIndexes = new ArrayList<>();
        for (int i = 0; i < sensors.size(); i++) {
            Integer value = sensors.get(i);
            if (value == null) {
                nullIndexes.add(i);
                continue;
            }
            sum += value.intValue();
        }
        if (!nullIndexes.isEmpty()) {
            System.out.println("  ⚠️ Пропущено null-елемент на індексах " + joinIndexes(nullIndexes)
                    + " (запобігання NullPointerException при intValue()!)");
        }
        System.out.println("  Сума валідних розпакованих елементів: " + sum);
    }

        public static List<Integer> parseTelemetryStream(String[] rawPackets) {
        List<Integer> result = new ArrayList<>();
        System.out.println("  Початкові межі пошуку: min = " + Integer.MAX_VALUE
                + " (MAX_VALUE), max = " + Integer.MIN_VALUE + " (MIN_VALUE)");

        for (String packet : rawPackets) {
            if (packet == null || packet.trim().isEmpty()) {
                System.out.println("Порожній або null-пакет відхилено");
                continue;
            }
            String cleaned = packet.trim();
            try {
                result.add(Integer.parseInt(cleaned));
            } catch (NumberFormatException e) {
                System.out.println("Пакет '" + cleaned + "' відхилено (NumberFormatException)");
            }
        }
        System.out.println("  Успішно розпізнаний список Integer: " + result);
        return result;
    }

        public static void printExtremesAndStats(List<Integer> validData) {
        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;
        long sum = 0;

        for (Integer value : validData) {
            int v = value.intValue();
            if (v < min) {
                min = v;
            }
            if (v > max) {
                max = v;
            }
            sum += v;
        }
        System.out.println("  Знайдений мінімум: " + min + " | Знайдений максимум: " + max + " | Сума: " + sum);

        List<Integer> byValue = new ArrayList<>(validData);
        byValue.remove(Integer.valueOf(-30));
        System.out.println("  Після remove(Integer.valueOf(-30)) (за значенням): " + byValue);

        List<Integer> byIndex = new ArrayList<>(validData);
        byIndex.remove(0);
        System.out.println("  Після remove(0) (за індексом, видалено перший елемент): " + byIndex);
    }

    private static String joinIndexes(List<Integer> indexes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < indexes.size(); i++) {
            if (i > 0) {
                sb.append(i == indexes.size() - 1 ? " та " : ", ");
            }
            sb.append(indexes.get(i));
        }
        return sb.toString();
    }
}
