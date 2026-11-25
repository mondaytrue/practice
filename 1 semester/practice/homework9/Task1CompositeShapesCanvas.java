import java.util.Locale;

public class Task1CompositeShapesCanvas {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        GeometryCanvas canvas = new GeometryCanvas("Інженерне креслення №1", 5);
        canvas.addShape(new Circle2D("Коло-А", new Point2D(0, 0), 5));
        canvas.addShape(new Rectangle2D("Плита-Б", new Point2D(10, 5), 4, 6));
        canvas.addShape(new RightTriangle2D("Клин-В", new Point2D(-3, 2), 3, 4));

        System.out.println("================ ГЕОМЕТРИЧНЕ ПОЛОТНО (КОМПОЗИЦІЯ + ABSTRACT) ================");
        System.out.println(canvas);
        System.out.println("-----------------------------------------------------------------------------");
        System.out.printf("Сумарна площа креслення:    %.2f кв.од.%n", canvas.getTotalArea());
        System.out.printf("Сумарний периметр:          %.2f од.%n", canvas.getTotalPerimeter());
        AbstractShape2D largest = canvas.findLargestShape();
        System.out.printf("Найбільша фігура:           %s (S = %.2f)%n", largest.getName(), largest.getArea());

        Point2D external = new Point2D(100, 100);
        Circle2D testCircle = new Circle2D("Тест", external, 1);
        external.translate(50, 50);
        testCircle.getAnchorPoint().translate(999, 999);
        System.out.println("[Захисне копіювання] зовнішня точка: " + external
                + " | центр у фігурі (не змінився): " + testCircle.getAnchorPoint());

        System.out.println("-> Переміщуємо всі фігури полотна на вектор (+5.0; -2.0)...");
        canvas.moveAllShapes(5.0, -2.0);

        System.out.println("Новий центр 'Коло-А': " + largest.getAnchorPoint());
        System.out.println("=============================================================================");
    }

    static class Point2D {
        private double x;
        private double y;

        public Point2D(double x, double y) {
            this.x = x;
            this.y = y;
        }

        public Point2D(Point2D other) {
            this.x = other.x;
            this.y = other.y;
        }

        public double getX() {
            return x;
        }

        public double getY() {
            return y;
        }

        public void translate(double dx, double dy) {
            this.x += dx;
            this.y += dy;
        }

        public double distanceTo(Point2D other) {
            double dx = x - other.x;
            double dy = y - other.y;
            return Math.sqrt(dx * dx + dy * dy);
        }

        @Override
        public String toString() {
            return String.format("(%.2f; %.2f)", x, y);
        }
    }

    static abstract class AbstractShape2D {
        private final String name;
        private final Point2D anchorPoint;

        public AbstractShape2D(String name, Point2D anchorPoint) {
            this.name = (name == null || name.isBlank()) ? "Без назви" : name;

            this.anchorPoint = (anchorPoint != null) ? new Point2D(anchorPoint) : new Point2D(0, 0);
        }

        public String getName() {
            return name;
        }

        public Point2D getAnchorPoint() {
            return new Point2D(anchorPoint);
        }

        public void moveBy(double dx, double dy) {
            anchorPoint.translate(dx, dy);
        }

        public abstract double getArea();

        public abstract double getPerimeter();

        @Override
        public String toString() {
            return String.format("%s[name='%s', center=%s | S=%.2f, P=%.2f]",
                    getClass().getSimpleName(), name, anchorPoint, getArea(), getPerimeter());
        }
    }

    static class Circle2D extends AbstractShape2D {
        private final double radius;

        public Circle2D(String name, Point2D center, double radius) {
            super(name, center);
            this.radius = (radius > 0) ? radius : 1.0;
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
        public String toString() {
            return String.format("Circle2D[name='%s', center=%s, r=%.2f | S=%.2f, P=%.2f]",
                    getName(), getAnchorPoint(), radius, getArea(), getPerimeter());
        }
    }

    static class Rectangle2D extends AbstractShape2D {
        private final double width;
        private final double height;

        public Rectangle2D(String name, Point2D center, double width, double height) {
            super(name, center);
            this.width = (width > 0) ? width : 1.0;
            this.height = (height > 0) ? height : 1.0;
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
        public String toString() {
            return String.format("Rectangle2D[name='%s', center=%s, %.2fx%.2f | S=%.2f, P=%.2f]",
                    getName(), getAnchorPoint(), width, height, getArea(), getPerimeter());
        }
    }

    static class RightTriangle2D extends AbstractShape2D {
        private final double legA;
        private final double legB;

        public RightTriangle2D(String name, Point2D center, double legA, double legB) {
            super(name, center);
            this.legA = (legA > 0) ? legA : 1.0;
            this.legB = (legB > 0) ? legB : 1.0;
        }

        public double getHypotenuse() {
            return Math.sqrt(legA * legA + legB * legB);
        }

        @Override
        public double getArea() {
            return 0.5 * legA * legB;
        }

        @Override
        public double getPerimeter() {
            return legA + legB + getHypotenuse();
        }

        @Override
        public String toString() {
            return String.format("RightTriangle2D[name='%s', center=%s, a=%.2f, b=%.2f, c=%.2f | S=%.2f, P=%.2f]",
                    getName(), getAnchorPoint(), legA, legB, getHypotenuse(), getArea(), getPerimeter());
        }
    }

    static class GeometryCanvas {
        private final String title;
        private final AbstractShape2D[] shapes;
        private int count;

        public GeometryCanvas(String title, int capacity) {
            this.title = title;
            this.shapes = new AbstractShape2D[Math.max(1, capacity)];
            this.count = 0;
        }

        public boolean addShape(AbstractShape2D shape) {
            if (shape == null || count >= shapes.length) {
                return false;
            }
            shapes[count++] = shape;
            return true;
        }

        public double getTotalArea() {
            double sum = 0;
            for (int i = 0; i < count; i++) {
                sum += shapes[i].getArea();
            }
            return sum;
        }

        public double getTotalPerimeter() {
            double sum = 0;
            for (int i = 0; i < count; i++) {
                sum += shapes[i].getPerimeter();
            }
            return sum;
        }

        public AbstractShape2D findLargestShape() {
            if (count == 0) {
                return null;
            }
            AbstractShape2D best = shapes[0];
            for (int i = 1; i < count; i++) {
                if (shapes[i].getArea() > best.getArea()) {
                    best = shapes[i];
                }
            }
            return best;
        }

        public void moveAllShapes(double dx, double dy) {
            for (int i = 0; i < count; i++) {
                shapes[i].moveBy(dx, dy);
            }
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Полотно: '%s' (Фігур: %d/%d)", title, count, shapes.length));
            for (int i = 0; i < count; i++) {
                sb.append(String.format("%n  %d. %s", i + 1, shapes[i]));
            }
            return sb.toString();
        }
    }
}
