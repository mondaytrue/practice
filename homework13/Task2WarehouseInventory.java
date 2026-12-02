import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

class Product {
    private final String sku;
    private final String name;
    private final double price;

    public Product(String sku, String name, double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Ціна має бути більшою за 0");
        }
        this.sku = sku;
        this.name = name;
        this.price = price;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return sku + " (" + name + ")";
    }
}

class Warehouse {
    private final HashMap<String, Product> catalog = new HashMap<>();
    private final HashMap<String, Integer> stock = new HashMap<>();

    public boolean addProduct(Product p, int initialQty) {
        if (p == null || initialQty < 0 || catalog.containsKey(p.getSku())) {
            return false;
        }
        catalog.put(p.getSku(), p);
        stock.put(p.getSku(), initialQty);
        return true;
    }

    public boolean restock(String sku, int amount) {
        if (catalog.containsKey(sku) && amount > 0) {
            stock.put(sku, stock.getOrDefault(sku, 0) + amount);
            return true;
        }
        return false;
    }

    public boolean sell(String sku, int qty) {
        int current = stock.getOrDefault(sku, 0);
        if (qty > 0 && current >= qty) {
            stock.put(sku, current - qty);
            return true;
        }
        return false;
    }

    public int getStock(String sku) {
        return stock.getOrDefault(sku, 0);
    }

    public Product getProduct(String sku) {
        return catalog.get(sku);
    }

    public int removeOutOfStock(Collection<String> removedSkus) {
        int removed = 0;
        Iterator<Map.Entry<String, Integer>> it = stock.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Integer> entry = it.next();
            if (entry.getValue() == 0) {
                catalog.remove(entry.getKey());
                if (removedSkus != null) {
                    removedSkus.add(entry.getKey());
                }
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    public int removeOutOfStock() {
        return removeOutOfStock(null);
    }

    public double getTotalInventoryValue() {
        double total = 0;
        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            total += catalog.get(entry.getKey()).getPrice() * entry.getValue();
        }
        return total;
    }

    public HashMap<String, Integer> getStockCopy() {
        return new HashMap<>(stock);
    }
}

public class Task2WarehouseInventory {
    public static void main(String[] args) {
        Warehouse warehouse = new Warehouse();
        warehouse.addProduct(new Product("SKU-1", "Ноутбук Lenovo", 28000.0), 3);
        warehouse.addProduct(new Product("SKU-2", "Мишка Logitech", 1200.0), 5);
        warehouse.addProduct(new Product("SKU-3", "Клавіатура Keychron", 3500.0), 2);
        warehouse.addProduct(new Product("SKU-4", "Кабель USB-C", 250.0), 4);

        System.out.println("СКЛАД ТОВАРІВ");
        System.out.printf(Locale.US, "Початкова вартість складу (%d позиції): %.2f грн%n",
                warehouse.getStockCopy().size(), warehouse.getTotalInventoryValue());

        System.out.println("\nОперації руху товарів");
        warehouse.restock("SKU-2", 3);
        System.out.println("  ➕ Поповнення SKU-2 (+3 шт.) -> залишок: " + warehouse.getStock("SKU-2"));

        warehouse.sell("SKU-1", 1);
        System.out.println("Продаж SKU-1 (-1 шт.) -> залишок: " + warehouse.getStock("SKU-1"));

        warehouse.sell("SKU-3", 2);
        System.out.println("Продаж SKU-3 (-2 шт.) -> залишок: " + warehouse.getStock("SKU-3"));

        if (!warehouse.sell("SKU-4", 10)) {
            System.out.println("  ⚠️ Відхилено продаж SKU-4 (10 шт.) — на складі лише "
                    + warehouse.getStock("SKU-4") + " шт.!");
        }

        warehouse.sell("SKU-4", 4);
        System.out.println("Продаж SKU-4 (-4 шт.)-> залишок: " + warehouse.getStock("SKU-4"));

        System.out.println("\n Очищення нульових залишків через Iterator");
        TreeSet<String> removedSkus = new TreeSet<>();
        int removed = warehouse.removeOutOfStock(removedSkus);
        System.out.println("Видалено позицій із залишком 0: " + removed
                + " (" + String.join(", ", removedSkus) + ")");

        HashMap<String, Integer> stockCopy = warehouse.getStockCopy();
        System.out.println("  • Активних позицій залишилось: " + stockCopy.size());
        for (String sku : new TreeSet<>(stockCopy.keySet())) {
            Product p = warehouse.getProduct(sku);
            int qty = stockCopy.get(sku);
            System.out.printf(Locale.US, "  • %s (%s): %d шт. x %.2f = %.2f грн%n",
                    sku, p.getName(), qty, p.getPrice(), p.getPrice() * qty);
        }
        System.out.printf(Locale.US, "Підсумкова вартість складу: %.2f грн%n",
                warehouse.getTotalInventoryValue());
    }
}
