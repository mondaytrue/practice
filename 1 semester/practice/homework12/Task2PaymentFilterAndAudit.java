import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

abstract class Payment {
    private final String id;
    private final String shopName;
    private final double amount;

    Payment(String id, String shopName, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount має бути > 0");
        }
        this.id = id;
        this.shopName = shopName;
        this.amount = amount;
    }

    String getId() {
        return id;
    }

    String getShopName() {
        return shopName;
    }

    double getAmount() {
        return amount;
    }

    abstract double calculateFee();

    double getNetAmount() {
        return amount - calculateFee();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Payment other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

class CardPayment extends Payment {
    CardPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    double calculateFee() {
        return getAmount() * 0.015;
    }
}

class TransferPayment extends Payment {
    TransferPayment(String id, String shopName, double amount) {
        super(id, shopName, amount);
    }

    @Override
    double calculateFee() {
        return getAmount() * 0.02 + 20.0;
    }
}

class PaymentProcessor {
    private final ArrayList<Payment> payments = new ArrayList<>();
    private final HashSet<String> blockedShops;
    private final double maxLimit;

    PaymentProcessor(HashSet<String> blockedShops, double maxLimit) {
        this.blockedShops = new LinkedHashSet<>(blockedShops);
        this.maxLimit = maxLimit;
    }

    void addPayment(Payment p) {
        payments.add(p);
    }

    HashSet<String> getBlockedShopsCopy() {
        return new LinkedHashSet<>(blockedShops);
    }

    ArrayList<Payment> getPaymentsCopy() {
        return new ArrayList<>(payments);
    }

    int cleanPayments() {
        HashSet<String> seenIds = new HashSet<>();
        int removed = 0;
        Iterator<Payment> it = payments.iterator();
        while (it.hasNext()) {
            Payment p = it.next();
            String label = String.format(Locale.US, "%s | %s (%.2f грн) - видалено!", p.getId(), p.getShopName(), p.getAmount());
            if (!seenIds.add(p.getId())) {
                System.out.println("[ДУБЛІКАТ]  " + label);
                it.remove();
                removed++;
            } else if (blockedShops.contains(p.getShopName())) {
                System.out.println("[ЧОРНИЙ СПИСОК] " + label);
                it.remove();
                removed++;
            } else if (p.getAmount() > maxLimit) {
                System.out.println("[ПОНАД ЛІМІТ] " + label);
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    double getTotalGross() {
        double total = 0;
        for (Payment p : payments) {
            total += p.getAmount();
        }
        return total;
    }

    double getTotalFees() {
        double total = 0;
        for (Payment p : payments) {
            total += p.calculateFee();
        }
        return total;
    }

    HashSet<String> getApprovedShops() {
        HashSet<String> shops = new LinkedHashSet<>();
        for (Payment p : payments) {
            shops.add(p.getShopName());
        }
        return shops;
    }
}

public class Task2PaymentFilterAndAudit {

    public static void main(String[] args) {
        HashSet<String> blocked = new LinkedHashSet<>(List.of("ScamShop", "FakeStore"));
        double maxLimit = 20000.0;
        PaymentProcessor processor = new PaymentProcessor(blocked, maxLimit);

        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0));
        processor.addPayment(new TransferPayment("P-02", "Comfy", 10000.0));
        processor.addPayment(new CardPayment("P-01", "Rozetka", 4000.0));
        processor.addPayment(new CardPayment("P-03", "ScamShop", 5000.0));
        processor.addPayment(new TransferPayment("P-04", "LuxWatch", 25000.0));
        processor.addPayment(new CardPayment("P-05", "Rozetka", 2000.0));
        processor.addPayment(new TransferPayment("P-06", "Allo", 5000.0));

        int incoming = processor.getPaymentsCopy().size();
        HashSet<String> blockedCopy = processor.getBlockedShopsCopy();

        System.out.println(" БАНКІВСЬКИЙ ПЛАТІЖНИЙ ФІЛЬТР");
        System.out.println("Чорний список магазинів [" + blockedCopy.size() + "]: " + blockedCopy);
        System.out.printf(Locale.US, "Ліміт одного платежу: %.2f грн | Вхідних платежів: %d%n", maxLimit, incoming);
        System.out.println();
        System.out.println("Очищення черги через Iterator.remove()");
        int removed = processor.cleanPayments();

        ArrayList<Payment> approved = processor.getPaymentsCopy();
        System.out.println();
        System.out.println("Схвалені платежі (залишилось " + approved.size() + ")");
        for (Payment p : approved) {
            System.out.println(String.format(Locale.US, "  %s | %-7s | Сума: %8.2f | Комісія: %6.2f | Нетто: %8.2f грн",
                    p.getId(), p.getShopName(), p.getAmount(), p.calculateFee(), p.getNetAmount()));
        }

        double gross = processor.getTotalGross();
        double fees = processor.getTotalFees();
        HashSet<String> shops = processor.getApprovedShops();

        System.out.println();
        System.out.println("Фінансовий підсумок");
        System.out.println("Видалено платежів: " + removed + " | Схвалено: " + approved.size());
        System.out.println(String.format(Locale.US, "Загальна сума (брутто): %.2f грн", gross));
        System.out.println(String.format(Locale.US, "Загальна комісія:       %.2f грн", fees));
        System.out.println(String.format(Locale.US, "Чиста сума (нетто):     %.2f грн", gross - fees));
        System.out.println("Унікальні магазини [" + shops.size() + "]: " + shops);
    }
}
