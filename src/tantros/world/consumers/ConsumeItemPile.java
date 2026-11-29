package tantros.world.consumers;

import arc.func.Boolf;
import arc.func.Floatf;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Nullable;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.type.Item;
import mindustry.ui.MultiReqImage;
import mindustry.ui.ReqImage;
import mindustry.world.Block;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValues;
import mindustry.world.meta.Stats;

public class ConsumeItemPile extends ExtendedConsume{

    private static final Seq<Item> tempItems = new Seq<>();

    public Boolf<Item> filter = (i) -> false;

    public Floatf<Item> efficiencyProv = (i)->1f;

    public ConsumeItemPile(Boolf<Item> filter, Floatf<Item> efficiencyProv) {
        this.filter = filter;
        this.efficiencyProv = efficiencyProv;
    }

    public ConsumeItemPile() {
    }

    @Override
    public void apply(Block block) {
        block.hasItems = true;
        block.acceptsItems = true;
        Vars.content.items().each(this.filter, (item) -> {
            if (item.id < block.itemFilter.length) {
                block.itemFilter[item.id] = true;
            }

        });
    }

    @Override
    public void build(Building build, Table table) {
        MultiReqImage image = new MultiReqImage();
        Vars.content.items().each((i) -> this.filter.get(i) && i.unlockedNow() && !i.hidden, (item) -> image.add(new ReqImage(StatValues.stack(item, 1), () -> build.items.has(item))));
        table.add(image).size(32.0F);
    }

    @Override
    public void update(Building build) {
    }

    @Override
    public void trigger(Building build) {
        Item item = this.getConsumed(build);
        if (item != null) {
            build.items.remove(item, 1);
        }
    }

    @Override
    public float efficiency(Building build) {
        return !build.consumeTriggerValid() && this.getConsumed(build) == null ? 0.0F : Mathf.pow((build.items.total() * 1f) / build.block.itemCapacity, 2);
    }

    @Nullable
    public Item getConsumed(Building build) {
        tempItems.clear();
        for(int i = 0; i < Vars.content.items().size; ++i) {
            Item item = Vars.content.item(i);
            if (build.items.has(item) && this.filter.get(item)) {
                tempItems.add(item);
            }
        }
        if(tempItems.isEmpty()) return null;
        return tempItems.get(Mathf.random(tempItems.size - 1));
    }

    @Override
    public void display(Stats stats) {
        stats.add(this.booster ? Stat.booster : Stat.input, StatValues.items(stats.timePeriod, this.filter));
    }

    @Override
    public float efficiencyMultiplier(Building build) {
        float total = build.items.total();
        float sum = build.items.sum(this::itemCalc);
        return (total > 0)? sum / total : 0f;
    }

    public float itemCalc(Item item, float amount){
        return efficiencyProv.get(item) * amount;
    }
}
