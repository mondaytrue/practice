import java.util.Locale;

interface CashbackCapable {
    double MAX_CASHBACK_UAH = 500.0;

    double getCashbackRate();

    default double calculateCashback(double baseAmount) {
        return Math.min(MAX_CASHBACK_UAH, baseAmount * getCashbackRate());
    }
}

interface Refundable {
    boolean requestRefund(String reason);

    boolean isRefunded();
}

interface BlockchainVerifiable {
    String getTxHash();

    int getConfirmations();

    default boolean isFinalized() {
        return getConfirmations() >= 12;
    }
}

abstract class AbstractPaymentTransaction {
    private final String txId;
    private final double baseAmountUah;
    private boolean processed;

    protected AbstractPaymentTransaction(String txId, double baseAmountUah) {
        this.txId = txId;
        this.baseAmountUah = baseAmountUah;
    }

    public abstract double calculateFee();

    public abstract String getPaymentChannel();

    public final boolean process() {
        if (baseAmountUah <= 0 || processed) {
            return false;
        }
        processed = true;
        return true;
    }

    public final double getTotalCharged() {
        return baseAmountUah + calculateFee();
    }

    public final String getTxId() {
        return txId;
    }

    public final double getBaseAmountUah() {
        return baseAmountUah;
    }

    public final boolean isProcessed() {
        return processed;
    }
}

class PremiumCardPayment extends AbstractPaymentTransaction implements CashbackCapable, Refundable {
    private final double cashbackRate = 0.03;
    private boolean refunded;

    public PremiumCardPayment(String txId, double baseAmountUah) {
        super(txId, baseAmountUah);
    }

    @Override
    public double calculateFee() {
        return getBaseAmountUah() * 0.01;
    }

    @Override
    public String getPaymentChannel() {
        return "Visa Infinite";
    }

    @Override
    public double getCashbackRate() {
        return cashbackRate;
    }

    @Override
    public boolean requestRefund(String reason) {
        if (isProcessed() && !refunded) {
            refunded = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean isRefunded() {
        return refunded;
    }
}

class CryptoUsdtPayment extends AbstractPaymentTransaction implements CashbackCapable, BlockchainVerifiable {
    private final String txHash;
    private final int confirmations;

    public CryptoUsdtPayment(String txId, double baseAmountUah, String txHash, int confirmations) {
        super(txId, baseAmountUah);
        this.txHash = txHash;
        this.confirmations = confirmations;
    }

    @Override
    public double calculateFee() {
        return 40.0;
    }

    @Override
    public String getPaymentChannel() {
        return "USDT TRC-20";
    }

    @Override
    public double getCashbackRate() {
        return 0.01;
    }

    @Override
    public String getTxHash() {
        return txHash;
    }

    @Override
    public int getConfirmations() {
        return confirmations;
    }
}

final class TaxTreasuryPayment extends AbstractPaymentTransaction implements Refundable {
    private final String taxCode;
    private boolean refunded;

    public TaxTreasuryPayment(String txId, double baseAmountUah, String taxCode) {
        super(txId, baseAmountUah);
        this.taxCode = taxCode;
    }

    public String getTaxCode() {
        return taxCode;
    }

    @Override
    public double calculateFee() {
        return 0.0;
    }

    @Override
    public String getPaymentChannel() {
        return "ДержКазначейство";
    }

    @Override
    public boolean requestRefund(String reason) {
        if (isProcessed() && !refunded) {
            refunded = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean isRefunded() {
        return refunded;
    }
}

public class Task2SmartPaymentAndAuditGateway {

    public static void auditLedger(AbstractPaymentTransaction[] ledger) {
        double turnover = 0;
        double fees = 0;
        double cashbackTotal = 0;
        boolean refundTested = false;

        System.out.println("[1. ПРОВЕДЕННЯ ПАКЕТУ ТРАНЗАКЦІЙ (final process())]:");
        for (AbstractPaymentTransaction tx : ledger) {
            if (tx.process()) {
                turnover += tx.getBaseAmountUah();
                fees += tx.calculateFee();
                String label = String.format("[%s | %s]", tx.getTxId(), tx.getPaymentChannel());
                System.out.printf("   %-24s Сума: %8.2f грн | Комісія: %6.2f грн | Всього: %8.2f грн%n",
                        label, tx.getBaseAmountUah(), tx.calculateFee(), tx.getTotalCharged());
            } else {
                System.out.printf("   [%s | %s] Транзакцію відхилено%n", tx.getTxId(), tx.getPaymentChannel());
            }
        }

        System.out.println();
        System.out.println("[2. АВТОМАТИЧНИЙ АУДИТ МОЖЛИВОСТЕЙ (Pattern Matching instanceof)]:");
        for (AbstractPaymentTransaction tx : ledger) {
            if (tx instanceof CashbackCapable cb) {
                double raw = tx.getBaseAmountUah() * cb.getCashbackRate();
                double granted = cb.calculateCashback(tx.getBaseAmountUah());
                cashbackTotal += granted;
                if (raw > CashbackCapable.MAX_CASHBACK_UAH) {
                    System.out.printf("   [CashbackCapable] %s: розрахунковий %.0f%% = %.0f грн -> нараховано %.2f грн (Ліміт MAX_CASHBACK_UAH!)%n",
                            tx.getTxId(), cb.getCashbackRate() * 100, raw, granted);
                } else {
                    String bonus = tx instanceof BlockchainVerifiable ? "крипто-бонусу" : "бонусу";
                    System.out.printf("  [CashbackCapable] %s: нараховано %.0f%% %s = %.2f грн%n",
                            tx.getTxId(), cb.getCashbackRate() * 100, bonus, granted);
                }
            }
        }
        for (AbstractPaymentTransaction tx : ledger) {
            if (tx instanceof BlockchainVerifiable bc) {
                System.out.printf("  [BlockchainVerifiable] %s: Hash=%s, Підтверджень=%d (Finalized: %b)%n",
                        tx.getTxId(), bc.getTxHash(), bc.getConfirmations(), bc.isFinalized());
            }
        }
        for (AbstractPaymentTransaction tx : ledger) {
            if (!refundTested && tx instanceof Refundable rf) {
                refundTested = true;
                String reason = "Подвійне списання";
                boolean ok = rf.requestRefund(reason);
                System.out.printf("  [Refundable] Спроба повернення %s ('%s'): %s%n",
                        tx.getTxId(), reason, ok ? "УСПІШНО ПОВЕРНЕНО!" : "ВІДХИЛЕНО");
            }
        }

        System.out.println();
        System.out.println("[ПІДСУМКОВИЙ ЗВІТ ШЛЮЗУ]:");
        System.out.printf("  Сумарний базовий оборот:  %.2f грн%n", turnover);
        System.out.printf("  Сумарна комісія шлюзу:      %.2f грн%n", fees);
        System.out.printf("  Сумарний виплачений кешбек: %.2f грн%n", cashbackTotal);
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        AbstractPaymentTransaction[] ledger = {
                new PremiumCardPayment("TX-101", 20000.0),
                new CryptoUsdtPayment("TX-102", 8500.0, "0x9f8a...c4", 18),
                new TaxTreasuryPayment("TX-103", 5000.0, "101")
        };

        System.out.println("================ ПРОЦЕСИНГОВИЙ ЦЕНТР FINTECH (POLYMORPHISM & INTERFACES) ================");
        auditLedger(ledger);
        System.out.println("=========================================================================================");
    }
}
