import java.util.Arrays;
import java.util.Locale;

public class Task2WorkstationConfigurator {

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        Motherboard board = new Motherboard("ASUS ROG B650", "AM5", 4);
        PowerSupplyUnit psu = new PowerSupplyUnit("Seasonics 750W Gold", 750, 0.90);
        WorkstationPC pc = new WorkstationPC("DeepLearning-Rig", board, psu);

        ProcessorUnit wrongCpu = new ProcessorUnit("Intel Core i9", 14900.0, "LGA1700", 24, 5.8, 253);
        ProcessorUnit cpu = new ProcessorUnit("AMD Ryzen 9 7950X", 25000.0, "AM5", 16, 5.7, 170);
        GraphicsAccelerator gpu = new GraphicsAccelerator("NVIDIA RTX 4080 Super", 38000.0, 16, 552, 320);
        int[] samples = {7400, 7450, 7430};
        NvmeSsdDrive ssd = new NvmeSsdDrive("Samsung 990 Pro 2TB", 15900.0, 2000, 7450, samples);
        GraphicsAccelerator hungryGpu = new GraphicsAccelerator("Monster GPU 600W", 90000.0, 48, 800, 600);

        System.out.println("================ КОНФІГУРАТОР РОБОЧОЇ СТАНЦІЇ (КОМПОЗИЦІЯ) ================");
        System.out.println("[ПЕРЕВІРКА СУМІСНОСТІ]:");
        pc.installComponent(wrongCpu);
        pc.installComponent(cpu);
        pc.installComponent(gpu);
        pc.installComponent(ssd);
        pc.installComponent(hungryGpu);

        System.out.println();
        System.out.println(pc);

        samples[0] = -1;
        ssd.getSpeedSamples()[1] = -1;
        System.out.println("\n[Захисне копіювання NvmeSsdDrive] зовнішній масив: " + Arrays.toString(samples)
                + " | внутрішній (недоторканий): " + Arrays.toString(ssd.getSpeedSamples()));
        System.out.println("===========================================================================");
    }

    static class Motherboard {
        private final String model;
        private final String socketType;
        private final int maxExpansionSlots;

        public Motherboard(String model, String socketType, int maxExpansionSlots) {
            this.model = model;
            this.socketType = socketType;
            this.maxExpansionSlots = Math.max(1, Math.min(8, maxExpansionSlots));
        }

        public String getModel() {
            return model;
        }

        public String getSocketType() {
            return socketType;
        }

        public int getMaxExpansionSlots() {
            return maxExpansionSlots;
        }

        public boolean isSocketCompatible(String cpuSocket) {
            return socketType.equalsIgnoreCase(cpuSocket);
        }
    }

    static class PowerSupplyUnit {
        private final String model;
        private final int maxOutputWatts;
        private final double efficiencyCoefficient;

        public PowerSupplyUnit(String model, int maxOutputWatts, double efficiencyCoefficient) {
            this.model = model;
            this.maxOutputWatts = Math.max(1, maxOutputWatts);
            this.efficiencyCoefficient = Math.max(0.80, Math.min(0.96, efficiencyCoefficient));
        }

        public String getModel() {
            return model;
        }

        public double getEfficiencyCoefficient() {
            return efficiencyCoefficient;
        }

        public int getSafeContinuousWatts() {
            return (int) (maxOutputWatts * 0.85);
        }

        public double calculateWallPowerDraw(int internalLoadWatts) {
            return internalLoadWatts / efficiencyCoefficient;
        }
    }

    static abstract class AbstractHardwareComponent {
        private final String modelName;
        private final double priceUah;

        public AbstractHardwareComponent(String modelName, double priceUah) {
            this.modelName = modelName;
            this.priceUah = (priceUah >= 0) ? priceUah : 0;
        }

        public String getModelName() {
            return modelName;
        }

        public double getPriceUah() {
            return priceUah;
        }

        public abstract int getPowerWatts();

        public abstract double getBenchmarkScore();

        public abstract String getCategory();

        @Override
        public String toString() {
            return String.format("[%s] %s (%d Вт | Score: %.1f)",
                    getCategory(), modelName, getPowerWatts(), getBenchmarkScore());
        }
    }

    static class ProcessorUnit extends AbstractHardwareComponent {
        private final String socket;
        private final int cores;
        private final double boostClockGhz;
        private final int tdpWatts;

        public ProcessorUnit(String modelName, double priceUah, String socket, int cores,
                             double boostClockGhz, int tdpWatts) {
            super(modelName, priceUah);
            this.socket = socket;
            this.cores = cores;
            this.boostClockGhz = boostClockGhz;
            this.tdpWatts = tdpWatts;
        }

        public String getSocket() {
            return socket;
        }

        @Override
        public int getPowerWatts() {
            return tdpWatts;
        }

        @Override
        public double getBenchmarkScore() {
            return cores * boostClockGhz * 120.0;
        }

        @Override
        public String getCategory() {
            return "CPU";
        }
    }

    static class GraphicsAccelerator extends AbstractHardwareComponent {
        private final int vramGb;
        private final int tensorCores;
        private final int boardPowerWatts;

        public GraphicsAccelerator(String modelName, double priceUah, int vramGb,
                                   int tensorCores, int boardPowerWatts) {
            super(modelName, priceUah);
            this.vramGb = vramGb;
            this.tensorCores = tensorCores;
            this.boardPowerWatts = boardPowerWatts;
        }

        @Override
        public int getPowerWatts() {
            return boardPowerWatts;
        }

        @Override
        public double getBenchmarkScore() {
            return vramGb * 250.0 + tensorCores * 1.5;
        }

        @Override
        public String getCategory() {
            return "GPU";
        }
    }

    static class NvmeSsdDrive extends AbstractHardwareComponent {
        private final int capacityGb;
        private final int readSpeedMbSec;
        private final int[] speedSamples;

        public NvmeSsdDrive(String modelName, double priceUah, int capacityGb,
                            int readSpeedMbSec, int[] speedSamples) {
            super(modelName, priceUah);
            this.capacityGb = capacityGb;
            this.readSpeedMbSec = readSpeedMbSec;

            this.speedSamples = (speedSamples == null)
                    ? new int[0] : Arrays.copyOf(speedSamples, speedSamples.length);
        }

        public int[] getSpeedSamples() {
            return Arrays.copyOf(speedSamples, speedSamples.length);
        }

        @Override
        public int getPowerWatts() {
            return 12;
        }

        @Override
        public double getBenchmarkScore() {
            return readSpeedMbSec * 0.25;
        }

        @Override
        public String getCategory() {
            return "NVMe SSD";
        }
    }

    static class WorkstationPC {
        private final String buildName;
        private final Motherboard motherboard;
        private final PowerSupplyUnit psu;
        private final AbstractHardwareComponent[] components;
        private int componentCount;

        public WorkstationPC(String buildName, Motherboard motherboard, PowerSupplyUnit psu) {
            if (motherboard == null || psu == null) {
                throw new IllegalArgumentException("Материнська плата та БЖ обов'язкові!");
            }
            this.buildName = buildName;
            this.motherboard = motherboard;
            this.psu = psu;
            this.components = new AbstractHardwareComponent[motherboard.getMaxExpansionSlots()];
            this.componentCount = 0;
        }

        public boolean installComponent(AbstractHardwareComponent comp) {
            if (comp == null) {
                System.out.println("Відмова: компонент не вказано (null)!");
                return false;
            }
            if (componentCount >= motherboard.getMaxExpansionSlots()) {
                System.out.println("Відмова: немає вільних слотів на платі " + motherboard.getModel() + "!");
                return false;
            }

            if (comp.getCategory().equals("CPU")) {
                ProcessorUnit cpu = (ProcessorUnit) comp;
                if (!motherboard.isSocketCompatible(cpu.getSocket())) {
                    System.out.println(" Відмова: Процесор " + cpu.getModelName() + " (" + cpu.getSocket()
                            + ") несумісний із платою " + motherboard.getModel()
                            + " (Сокет " + motherboard.getSocketType() + ")!");
                    return false;
                }
            }

            if (getTotalPowerWatts() + comp.getPowerWatts() > psu.getSafeContinuousWatts()) {
                System.out.println("Відмова: " + comp.getModelName() + " (" + comp.getPowerWatts()
                        + " Вт) перевантажить БЖ! Безпечний ліміт: " + psu.getSafeContinuousWatts() + " Вт");
                return false;
            }
            components[componentCount++] = comp;
            System.out.println("Встановлено: " + comp);
            return true;
        }

        public int getTotalPowerWatts() {
            int sum = 0;
            for (int i = 0; i < componentCount; i++) {
                sum += components[i].getPowerWatts();
            }
            return sum;
        }

        public double getTotalSystemScore() {
            double sum = 0;
            for (int i = 0; i < componentCount; i++) {
                sum += components[i].getBenchmarkScore();
            }
            return sum;
        }

        public double getTotalBuildPrice() {
            double sum = 0;
            for (int i = 0; i < componentCount; i++) {
                sum += components[i].getPriceUah();
            }
            return sum;
        }

        @Override
        public String toString() {
            int load = getTotalPowerWatts();
            String status = (load <= psu.getSafeContinuousWatts()) ? "СТАБІЛЬНО!" : "ПЕРЕВАНТАЖЕННЯ!";
            return String.format(
                    "[ПАСПОРТ ЗБІРКИ '%s']:%n"
                            + "  Материнська плата: %s (Socket: %s, Слотів: %d/%d)%n"
                            + "  Блок живлення:     %s (Безпечний ліміт 85%%: %d Вт, ККД: %.0f%%)%n"
                            + "  Внутрішнє споживання: %d Вт (З розетки з урахуванням ККД: %.2f Вт) -> %s%n"
                            + "  Сумарний індекс продуктивності: %.2f балів%n"
                            + "  Загальна вартість конфігурації: %.2f грн",
                    buildName, motherboard.getModel(), motherboard.getSocketType(),
                    componentCount, motherboard.getMaxExpansionSlots(),
                    psu.getModel(), psu.getSafeContinuousWatts(), psu.getEfficiencyCoefficient() * 100,
                    load, psu.calculateWallPowerDraw(load), status,
                    getTotalSystemScore(), getTotalBuildPrice());
        }
    }
}
