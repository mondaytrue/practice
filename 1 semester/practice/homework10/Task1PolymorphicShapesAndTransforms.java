import java.util.Locale;

interface Scalable2D {
    double MIN_SCALE_FACTOR = 0.1;

    void scale(double factor);
}

interface Rotatable2D {
    void rotate(double deltaDegrees);

    double getRotationAngle();
}

abstract class AbstractShape2D {
    private final String name;
    private double centerX;
    private double centerY;

    protected AbstractShape2D(String name, double centerX, double centerY) {
        this.name = name;
        this.centerX = centerX;
        this.centerY = centerY;
    }

    public String getName() {
        return name;
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public abstract double getArea();

    public abstract double getPerimeter();

    public final double getIsoperimetricQuotient() {
        double p = getPerimeter();
        return 4 * Math.PI * getArea() / (p * p);
    }

    protected String header() {
        return String.format(Locale.US, "'%s', center=(%.1f; %.1f)", name, centerX, centerY);
    }

    protected String metrics() {
        return String.format(Locale.US, "S=%.2f, P=%.2f, Q=%.4f", getArea(), getPerimeter(), getIsoperimetricQuotient());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + header() + " | " + metrics() + "]";
    }
}

class CircleShape extends AbstractShape2D implements Scalable2D {
    private double radius;

    public CircleShape(String name, double centerX, double centerY, double radius) {
        super(name, centerX, centerY);
        if (radius <= 0) {
            throw new IllegalArgumentException("radius must be positive");
        }
        this.radius = radius;
    }

    @Override
    public double getArea() {
        return Math.PI * radius * radius;
    }

    @Override
    public double getPerimeter() {
        return 2 * Math.PI * radius;
    }

    @Override
    public void scale(double factor) {
        double f = Math.max(factor, MIN_SCALE_FACTOR);
        radius *= f;
        System.out.printf(Locale.US, "   [Scalable2D] '%s' масштабовано в %.1f разів (новий r=%.2f)%n", getName(), f, radius);
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s[%s, r=%.2f | %s]", getClass().getSimpleName(), header(), radius, metrics());
    }
}

class RectangleShape extends AbstractShape2D implements Scalable2D, Rotatable2D {
    private double width;
    private double height;
    private double rotationAngle;

    public RectangleShape(String name, double centerX, double centerY, double width, double height) {
        super(name, centerX, centerY);
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("sides must be positive");
        }
        this.width = width;
        this.height = height;
    }

    @Override
    public double getArea() {
        return width * height;
    }

    @Override
    public double getPerimeter() {
        return 2 * (width + height);
    }

    @Override
    public void scale(double factor) {
        double f = Math.max(factor, MIN_SCALE_FACTOR);
        width *= f;
        height *= f;
        System.out.printf(Locale.US, "   [Scalable2D] '%s' масштабовано в %.1f разів (%.2fx%.2f)%n", getName(), f, width, height);
    }

    @Override
    public void rotate(double deltaDegrees) {
        rotationAngle = (rotationAngle + deltaDegrees) % 360.0;
        if (rotationAngle < 0) {
            rotationAngle += 360.0;
        }
        System.out.printf(Locale.US, "   [Rotatable2D] '%s' повернуто на %+.1f° (поточний кут: %.1f°)%n", getName(), deltaDegrees, rotationAngle);
    }

    @Override
    public double getRotationAngle() {
        return rotationAngle;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s[%s, %.2fx%.2f, angle=%.1f° | %s]", getClass().getSimpleName(), header(), width, height, rotationAngle, metrics());
    }
}

final class ImmutableReferenceSquare extends AbstractShape2D {
    private final double side;

    public ImmutableReferenceSquare(String name, double centerX, double centerY, double side) {
        super(name, centerX, centerY);
        if (side <= 0) {
            throw new IllegalArgumentException("side must be positive");
        }
        this.side = side;
    }

    @Override
    public double getArea() {
        return side * side;
    }

    @Override
    public double getPerimeter() {
        return 4 * side;
    }

    @Override
    public String toString() {
        return String.format(Locale.US, "%s[%s, side=%.2f | %s]", getClass().getSimpleName(), header(), side, metrics());
    }
}

public class Task1PolymorphicShapesAndTransforms {

    public static double calculateTotalArea(AbstractShape2D[] shapes) {
        double total = 0;
        for (AbstractShape2D shape : shapes) {
            total += shape.getArea();
        }
        return total;
    }

    public static void transformScene(AbstractShape2D[] shapes, double scaleFactor, double rotateDeg) {
        for (AbstractShape2D shape : shapes) {
            boolean transformed = false;
            if (shape instanceof Scalable2D s) {
                s.scale(scaleFactor);
                transformed = true;
            }
            if (shape instanceof Rotatable2D r) {
                r.rotate(rotateDeg);
                transformed = true;
            }
            if (!transformed) {
                System.out.printf("   [Info] '%s' (final class) пропущено — не підтримує трансформації.%n", shape.getName());
            }
        }
    }

    private static void printScene(AbstractShape2D[] shapes) {
        for (int i = 0; i < shapes.length; i++) {
            System.out.println("  " + (i + 1) + ". " + shapes[i]);
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        AbstractShape2D[] shapes = {
                new CircleShape("Коло-Лінза", 0.0, 0.0, 5.0),
                new RectangleShape("Рамка-А", 2.0, 3.0, 4.0, 6.0),
                new ImmutableReferenceSquare("Еталон-Квадрат", 10.0, 10.0, 5.0)
        };

        System.out.println("================ ПОЛІМОРФНА ГЕОМЕТРІЯ ТА ІНТЕРФЕЙСИ ТРАНСФОРМАЦІЙ ================");
        System.out.println("[СТАН СЦЕНИ ДО ТРАНСФОРМАЦІЇ]:");
        printScene(shapes);
        System.out.printf("Сумарна площа сцени: %.2f кв.од.%n%n", calculateTotalArea(shapes));

        System.out.println("-> Виконуємо пакетну трансформацію (scale x2.0, rotate +45.0°) через instanceof...");
        transformScene(shapes, 2.0, 45.0);

        System.out.println();
        System.out.println("[СТАН СЦЕНИ ПІСЛЯ ТРАНСФОРМАЦІЇ]:");
        printScene(shapes);
        System.out.printf("Нова сумарна площа сцени: %.2f кв.од.%n", calculateTotalArea(shapes));
        System.out.println("==================================================================================");
    }
}
