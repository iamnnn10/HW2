package il.ac.tau.cs.software1.inventory;

public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] items;
	private int count;

	public NaiveInventory() {
		this.items = new Collectible[INITIAL_CAPACITY];
		this.count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (count == items.length) {
			Collectible[] bigger = new Collectible[items.length * 2];
			for (int i = 0; i < count; i++) {
				bigger[i] = items[i];
			}
			items = bigger;
		}
		items[count] = collectible;
		count++;
	}

	@Override
	public float getTotalWeight() {
		float total = 0.0f;
		for (int i = 0; i < count; i++) {
			total += items[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return count;
	}

	public Collectible[] getCollArr() {
		return items;
	}
}
