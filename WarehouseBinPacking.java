import java.util.*;
class Item {
    private String id;
    private double weight;

    public Item(String id, double weight) {
        this.id = id;
        this.weight = weight;
    }

    public String getId() { return id; }
    public double getWeight() { return weight; }

    @Override
    public String toString() {
        return id + "(w=" + weight + ")";
    }
}

class Bin {
    private int index;
    private double capacity;
    private double currentWeight;
    private List<Item> items = new ArrayList<>();

    public Bin(int index, double capacity) {
        this.index = index;
        this.capacity = capacity;
        this.currentWeight = 0.0;
    }

    public boolean canAdd(Item item) {
        return currentWeight + item.getWeight() <= capacity;
    }

    public void add(Item item) {
        currentWeight += item.getWeight();
        items.add(item);
    }

    public int getIndex() { return index; }
    public double getCapacity() { return capacity; }
    public double getCurrentWeight() { return currentWeight; }
    public double getUtilization() { return (currentWeight / capacity) * 100.0; }
    public List<Item> getItems() { return items; }

    @Override
    public String toString() {
        return "Bin " + index + " [used " + currentWeight + "/" + capacity +
                " (" + String.format("%.2f", getUtilization()) + "%)] " + items;
    }
}
interface PackingStrategy {
    void pack(List<Item> items, List<Bin> bins, double binCapacity);
}

class FirstFitStrategy implements PackingStrategy {
    @Override
    public void pack(List<Item> items, List<Bin> bins, double binCapacity) {
        bins.clear();
        int binCount = 0;

        for (Item item : items) {
            boolean placed = false;
            for (Bin bin : bins) {
                if (bin.canAdd(item)) {
                    bin.add(item);
                    placed = true;
                    break;
                }
            }
            if (!placed) {
                Bin newBin = new Bin(++binCount, binCapacity);
                newBin.add(item);
                bins.add(newBin);
            }
        }
    }
}
class BestFitStrategy implements PackingStrategy {
    @Override
    public void pack(List<Item> items, List<Bin> bins, double binCapacity) {
        bins.clear();
        int binCount = 0;

        for (Item item : items) {
            int bestIndex = -1;
            double minRemaining = Double.MAX_VALUE;

            for (int i = 0; i < bins.size(); i++) {
                Bin bin = bins.get(i);
                if (bin.canAdd(item)) {
                    double remaining = bin.getCapacity() - (bin.getCurrentWeight() + item.getWeight());
                    if (remaining < minRemaining) {
                        minRemaining = remaining;
                        bestIndex = i;
                    }
                }
            }

            if (bestIndex == -1) {
                Bin newBin = new Bin(++binCount, binCapacity);
                newBin.add(item);
                bins.add(newBin);
            } else {
                bins.get(bestIndex).add(item);
            }
        }
    }
}
public class WarehouseBinPacking {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter bin capacity (max weight per bin): ");
        double capacity = sc.nextDouble();

        System.out.print("Enter number of items: ");
        int n = sc.nextInt();
        List<Item> items = new ArrayList<>();
        for (int i = 0; i < n; i++) {

            System.out.print("Enter weight for item " + (i + 1) + ": ");
            double w = sc.nextDouble();
            items.add(new Item("Item" + (i + 1), w));
        }

        System.out.print("Choose strategy (1 = FirstFit, 2 = BestFit): ");
        int choice = sc.nextInt();

        PackingStrategy strategy;
        if (choice == 2) {
            strategy = new BestFitStrategy();
            System.out.println("Using Best Fit strategy.");
        } else {
            strategy = new FirstFitStrategy();
            System.out.println("Using First Fit strategy.");
        }
        List<Bin> bins = new ArrayList<>();
        strategy.pack(items, bins, capacity);
        System.out.println("\nPacking result:");
        double totalUtil = 0.0;
        for (Bin bin : bins) {
            System.out.println(bin);
            totalUtil += bin.getUtilization();
        }
        double avgUtil = (bins.isEmpty()) ? 0.0 : totalUtil / bins.size();
        System.out.println("\nTotal bins used: " + bins.size());
        System.out.printf("Average bin utilization: %.2f%%\n", avgUtil);

        sc.close();
    }
}