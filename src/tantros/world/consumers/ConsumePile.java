package tantros.world.consumers;

import arc.func.FloatFloatf;
import arc.func.Floatf;
import arc.func.Intf;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.type.*;
import mindustry.ui.Bar;
import mindustry.ui.MultiReqImage;
import mindustry.ui.ReqImage;
import mindustry.world.Block;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValues;
import mindustry.world.meta.Stats;
import mindustry.world.modules.ItemModule;
import mindustry.world.modules.LiquidModule;
import tantros.ui.UIUtil;
import tantros.world.blocks.BlockExtended;
import tantros.world.meta.stats.PileStatHelpers;

public class ConsumePile extends ExtendedConsume{

    private static final Seq<Item> tempItems = new Seq<>();

    public ItemPileRules itemRules;

    public LiquidPileRules liquidRules;

    public ObjectSet<Item> itemSet = new ObjectSet<>();

    public ObjectSet<Liquid> liquidsSet = new ObjectSet<>();

    public FullnessScale fullnessScale = (f)->f;

    public ConsumePile(ItemPileRules itemRules, LiquidPileRules liquidRules){
        this(itemRules, liquidRules, (f)->f);
    }

    public ConsumePile(ItemPileRules itemRules, LiquidPileRules liquidRules, FullnessScale fullnessScale) {
        this.itemRules = itemRules;
        this.liquidRules = liquidRules;
        this.fullnessScale = fullnessScale;

        for(int i = 0; i < Vars.content.items().size; ++i) {
            Item item = Vars.content.item(i);
            if(itemRules.efficiencyProv.get(item) > 0){
                itemSet.add(item);
            }
        }
        for(int i = 0; i < Vars.content.liquids().size; ++i) {
            Liquid liquid = Vars.content.liquid(i);
            if(liquidRules.efficiencyProv.get(liquid) > 0){
                liquidsSet.add(liquid);
            }
        }
    }

    public ConsumePile() {
    }

    @Override
    public void apply(Block block) {
        itemSet.each((item) -> {
            if (item.id < block.itemFilter.length) {
                block.itemFilter[item.id] = true;
                block.hasItems = true;
                block.acceptsItems = true;
            }
        });
        liquidsSet.each((liquid) -> {
            if (liquid.id < block.liquidFilter.length) {
                block.liquidFilter[liquid.id] = true;
                block.hasLiquids = true;
            }
        });
    }

    @Override
    public void build(Building build, Table table) {
        MultiReqImage image = new MultiReqImage();
        for(Item item: itemSet){
            if(item.unlockedNow() && !item.hidden){
                image.add(new ReqImage(StatValues.stack(item, 1), () -> build.items.has(item)));
            }
        }
        for(Liquid liquid: liquidsSet){
            if(liquid.unlockedNow() && !liquid.hidden){
                image.add(new ReqImage(StatValues.stack(liquid, 1), () -> build.liquids.get(liquid) > 0));
            }
        }
        table.add(image).size(32.0F);
    }

    @Override
    public void update(Building build) {
        float scaling = multiplier.get(build);
        int count = 0;
        for (Liquid liquid : liquidsSet) {
            if(build.liquids.get(liquid) > 0) count += 1;
        }
        for (Liquid liquid : liquidsSet) {
            build.liquids.remove(liquid, (liquidRules.consumptionProv.get(liquid)/count) * build.edelta() * scaling);
        }
    }

    @Override
    public void trigger(Building build) {
        tempItems.clear();
        for(Item item: itemSet){
            if (build.items.has(item)) {
                tempItems.add(item);
            }
        }
        Item found;
        if(tempItems.isEmpty()) {
            found = null;
        } else {
            int selection = Mathf.random(tempItems.size - 1);
            found = tempItems.get(selection);
        }
        if (found != null) {
            build.items.remove(found, 1);
        }
    }

    @Override
    public float efficiency(Building build) {
        float fullness = fullness(build);
        return !build.consumeTriggerValid() && fullness < 0.0001? 0.0F : fullnessScale.get(fullness);
    }

    public float fullness(Building build){
        return total(build, this::itemSpace, this::liquidSpace);
    }

    public float pileLevel(Building build){
        return total(build, this::itemCalc, this::liquidCalc);
    }

    public float total(Building build, ItemModule.ItemCalculator itemCalc, LiquidModule.LiquidCalculator liquidCalc){
        if(build.block.itemCapacity == 0 || build.block.liquidCapacity == 0) return 0;
        float sum = build.items.sum(itemCalc) / build.block.itemCapacity;
        sum += build.liquids.sum(liquidCalc) / build.block.liquidCapacity;
        return sum;
    }

    @Override
    public void display(Stats stats) {
        stats.add(this.booster ? Stat.booster : Stat.input, PileStatHelpers.itemEffMultiplier(itemRules.efficiencyProv, stats.timePeriod, this.itemSet::contains));
        stats.add(this.booster ? Stat.booster : Stat.input, PileStatHelpers.liquidEffMultiplier(liquidRules, this.liquidsSet::contains));
    }

    @Override
    public float efficiencyMultiplier(Building build) {
        return pileLevel(build);
    }

    public float itemSpace(Item item, float amount){
        return (itemSet.contains(item))? amount:0f;
    }

    public float liquidSpace(Liquid liquid, float amount){
        return (liquidsSet.contains(liquid))? amount:0f;
    }

    public float itemCalc(Item item, float amount){
        return (itemSet.contains(item))? itemRules.efficiencyProv.get(item) * amount:0f;
    }

    public float liquidCalc(Liquid liquid, float amount){
        return (liquidsSet.contains(liquid))? liquidRules.efficiencyProv.get(liquid) * amount:0f;
    }

    @Override
    public void displayBars(BlockExtended.BuildExtended owner, Table table){
        //set up liquid bars for liquid outputs
        if(liquidsSet.size > 0){

            //then display output buffer
            for(Liquid liquid : liquidsSet){
                if(owner.liquids.get(liquid) > 0) {
                    UIUtil.addBar(table, new Bar(
                            () -> liquid.localizedName,
                            liquid::barColor,
                            () -> owner.liquids.get(liquid) / owner.block.liquidCapacity
                    ));
                }
            }
        }
    }

    public record ItemPileRules(Floatf<Item> efficiencyProv, Intf<Item> consumptionProv) {

            public ItemPileRules(Floatf<Item> efficiencyProv) {
                this(efficiencyProv, (i) -> 1);
            }

    }

    public record LiquidPileRules(Floatf<Liquid> efficiencyProv, Floatf<Liquid> consumptionProv) {

            public LiquidPileRules(Floatf<Liquid> efficiencyProv) {
                this(efficiencyProv, (i) -> 1 / 60f);
            }

    }

    public interface FullnessScale extends FloatFloatf {

        FullnessScale pow2 = (f)->Mathf.pow(f, 2);

    }
}
