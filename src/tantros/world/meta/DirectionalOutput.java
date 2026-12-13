package tantros.world.meta;

import arc.math.Mathf;
import arc.struct.IntMap;
import arc.struct.ObjectIntMap;
import mindustry.type.Liquid;

public interface DirectionalOutput<T> {

    DirectionalOutput<Liquid> DEFAULT_LIQUID_OUTPUT = DirectionalOutput.<Liquid>create().build();

    T get(int dir);

    int get(T item);

    boolean outputs(T item, int dir);

    boolean any();

    static <V> Builder<V> create() {
        return new Builder<>();
    }

    class Builder<T> {

        public final IntMap<T> dirItem = new IntMap<>();

        public Builder<T> add(T item, int dir) {
            dirItem.put(dir, item);
            return this;
        }

        public Builder<T> add(T item) {
            return this.add(item, -1);
        }

        public DirectionalOutput<T> build() {
            return new DirectionalOutputInternal<>(dirItem);
        }

    }

    class DirectionalOutputInternal<T> implements DirectionalOutput<T> {
        private final ObjectIntMap<T> itemDir = new ObjectIntMap<>();
        private final IntMap<T> dirItem = new IntMap<>();

        private DirectionalOutputInternal(IntMap<T> items) {
            for (IntMap.Entry<T> entry : items) {
                dirItem.put(entry.key, entry.value);
                itemDir.put(entry.value, entry.key);
            }
        }

        @Override
        public T get(int dir) {
            return dirItem.get(Mathf.mod(dir, 4), (T) null);
        }

        @Override
        public int get(T item) {
            return itemDir.get(item, -1);
        }

        @Override
        public boolean outputs(T item, int dir) {
            if (!itemDir.containsKey(item)) return false;
            int thisDir = itemDir.get(item);
            return thisDir == -1 || dir == thisDir;
        }

        @Override
        public boolean any() {
            return dirItem.size > 1 || !dirItem.containsKey(-1);
        }
    }
}
