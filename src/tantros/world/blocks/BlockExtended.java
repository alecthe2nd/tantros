package tantros.world.blocks;

import arc.func.Cons;
import arc.func.Floatf;
import arc.func.Prov;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Point2;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import arc.util.Eachable;
import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.content.Liquids;
import mindustry.ctype.Content;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.units.BuildPlan;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.type.LiquidStack;
import mindustry.type.UnitType;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.consumers.Consume;
import mindustry.world.draw.DrawDefault;
import tantros.logic.sense.CustomSense;
import tantros.type.blockConfig.BlockConfig;
import tantros.type.blockConfig.ConfigApplier;
import tantros.type.blockInput.BlockInput;
import tantros.type.blockInput.util.InputListener;
import tantros.type.blockUtil.OnDestroyExplosionContext;
import tantros.type.buildConfig.BuildConfigurationUnit;
import tantros.type.buildConfig.CopySchematicState;
import tantros.type.buildingState.BuildingState;
import tantros.type.effect.BlockEffect;
import tantros.type.effect.util.BlockEffectHolder;
import tantros.type.interfaces.BuildingInterface;
import tantros.type.interfaces.InterfaceKey;
import tantros.world.consumers.ConsumeBoostWrapper;
import tantros.world.consumers.ExtendedConsume;
import tantros.world.draw.extended.DrawBlockExtended;
import tantros.world.draw.extended.DrawMultiExtended;
import tantros.world.meta.placement.TantrosPlacement;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;

import static mindustry.Vars.*;
import static mindustry.Vars.state;

public class BlockExtended extends Block implements BlockEffectHolder {

    public static final LiquidStack tempLiquid = new LiquidStack(Liquids.water, 0f);
    public static final OnDestroyExplosionContext tempContext = new OnDestroyExplosionContext();

    public static final ByteArrayOutputStream writeOutputStream = new ByteArrayOutputStream();

    public static final Writes writeDelegate = new Writes(new DataOutputStream(writeOutputStream));
    public static final Seq<BuildingState> tempStates = new Seq<>();

    public DrawBlockExtended drawer = new DrawMultiExtended(new DrawDefault());
    public ObjectMap<Class<? extends BlockConfig>, ? super BlockConfig> blockConfigs = new ObjectMap<>();
    public Seq<ConfigApplier<?,?>> configAppliers = new Seq<>();
    public ObjectMap<String, BuildingStateRequest> stateRequests = new ObjectMap<>();

    public final Seq<BlockEffect> effects =  new Seq<>();

    public Floatf<BuildExtended> warmupSource = (b)->0.0f;

    public Floatf<BuildExtended> progressSource = (b)->0.0f;

    public Floatf<BuildExtended> totalProgressSource = (b)->0.0f;

    public TantrosPlacement placement = (block, seq, i, b)->{};

    public Seq<BlockInput> inputs = new Seq<>();

    public BlockExtended(String name) {
        super(name);
        config(CopySchematicState.class, (b, copy)->{
            try {
                if (!(b instanceof BuildExtended ex)) return;
                copy.resolve(ex);
            } catch(Exception e){
                Log.err("Failed to resolve copy config.", e);
            }
        });
    }

    @Override
    public void init() {
        super.init();
        
        /*effects.removeAll((e)->!e.canBeAppliedTo(this))
                .each((effect)-> Log.warn("Failed to assign effect " + effect + " to block " + name));*/

        for(BlockEffect effect: effects){
            effect.apply(this);
        }

    }

    @Override
    public void drawPlanRegion(BuildPlan plan, Eachable<BuildPlan> list){
        drawer.drawPlan(this, plan, list);
    }

    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        drawer.drawPlace(x,y,rotation,valid, this);
    }
    @Override
    public TextureRegion[] icons(){
        return drawer.finalIcons(this);
    }

    @Override
    public void postInit() {

        for(BlockInput input: inputs){
            input.apply(this);
        }

        for(ObjectMap.Entry<Class<? extends BlockConfig>, ? super BlockConfig> entry: blockConfigs){
            if(entry.value instanceof BlockConfig config){
                config.apply(this);
            }
        }

        for(ConfigApplier<?,?> applier: configAppliers){
            applier.apply(this);
        }
        super.postInit();
    }

    @Override
    public void setStats(){
        super.setStats();
        for(BlockEffect effect: effects){
            effect.setStats(this);
        }
    }

    @Override
    public void setBars() {
        super.setBars();
        for(Consume consume: consumers){
            if(consume instanceof ExtendedConsume cons){
                cons.setBars(this);
            }
        }
    }

    @Override
    public void load(){
        super.load();

        drawer.load(this);
    }

    @Override
    public void changePlacementPath(Seq<Point2> points, int rotation, boolean diagonalOn) {
        placement.changePlacementPath(this, points, rotation, diagonalOn);
    }

    @Override
    public void getRegionsToOutline(Seq<TextureRegion> out){
        drawer.getRegionsToOutline(this, out);
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        boolean allowed = super.canPlaceOn(tile, team, rotation);
        for(BlockEffect effect : effects){
            allowed &= effect.placementAllowed(this, tile, team, rotation);
        }
        return allowed;
    }

    @SuppressWarnings("unchecked")
    public <T extends BlockConfig> T getBlockConfig(Class<T> type){
        return (T) this.blockConfigs.get(type);
    }

    public <T extends BlockConfig> void putBlockConfig(T state){
        this.blockConfigs.put(state.getClass(), state);
    }

    public int computeNumberOfIdenticalStateRequestNames(String name){
        int i = 0;
        for(BuildingStateRequest request: stateRequests.values()){
            if(request.name.equals(name)){
                i++;
            }
        }
        return i;
    }

    /**
     * Adds a state request to the block.
     * @return The generated name for later reference.
     */
    @Deprecated
    public <state extends BuildingState> String postStateRequest(BuildingStateSource<state> factory){
        return postStateRequest(factory, "State");
    }

    /**
     * Adds a state request with the given name to this block.
     * State requests added this way will look like "x-name", where x is the number of requests added with name 'name' before this one.
     * @return The generated name for later reference.
     */
    public <state extends BuildingState> String postStateRequest(BuildingStateSource<state> factory, String name){
        int nameId = computeNumberOfIdenticalStateRequestNames(name);
        String newName = nameId + "-" + name;
        this.stateRequests.put(newName, new BuildingStateRequest(factory, name));
        return newName;
    }

    public <state extends BuildingState> String postStateRequest(BuildingStateSource<state> factory, String name, Class<state> stateType, Seq<Class<?>> buildConfigs){
        String newName = postStateRequest(factory, name);
        for(Class<?> configType: buildConfigs){
            this.configAppliers.add(new ConfigApplier<>(stateType, configType));
        }
        return newName;
    }

    public BlockEffect effect(BlockEffect effect){
        this.effects.add(effect);
        effect.applySubEffects(this);
        return effect;
    }

    public void effect(BlockEffect... effects){
        for(BlockEffect effect: effects){
            effect(effect);
        }
    }

    public Consume consumeBoost(Consume consume, float efficiency){
        return consume(new ConsumeBoostWrapper(consume, efficiency));
    }

    @Override
    public Object pointConfig(Object config, Cons<Point2> transformer) {
        if(config instanceof byte[] in){
            try {
                BuildConfigurationUnit unit = BuildConfigurationUnit.fromByteArray(in);
                if (!(unit instanceof CopySchematicState copied)) return in;
                for (Point2 point : copied.points) {
                    transformer.get(point);
                }
                byte[] out = copied.toByteArray();
                Pools.free(copied);
                return out;
            }catch(Exception e){
                Log.err("Failed to apply point config: ", e);
                return config;
            }
        } else {
            return super.pointConfig(config, transformer);
        }
    }

    public class BuildExtended extends Building implements CustomSense.CustomSenseable {
        public ObjectMap<String, BuildingState> statesAsSerialized = new ObjectMap<>();
        public ObjectMap<String, BuildingState> states = new ObjectMap<>();
        public ObjectSet<Class<? extends BuildingState>> stateTypes = new ObjectSet<>();
        private final ObjectMap.Values<BuildingState> stateValuesForSearching = new ObjectMap.Values<>(states);
        private final Seq<BuildingState> allStates = new Seq<>();

        public Seq<InputListener<?>> listeners = new Seq<>();

        public ObjectMap<InterfaceKey<?>, Prov<BuildingInterface>> interfaces = new ObjectMap<>();

        public boolean initializedStates = false;
        public boolean inOptionalSection = false;


        @Override
        public void draw(){
            drawer.draw(this);
        }

        @Override
        public void drawLight(){
            super.drawLight();
            drawer.drawLight(this);
        }

        @Override
        public void drawConfigure(){
            super.drawConfigure();

            drawer.drawConfigure(this);
        }

        @Override
        public void drawSelect() {
            super.drawSelect();

            drawer.drawSelect(this);
        }

        public <state extends BuildingState> state getState(Class<state> type, String name){
            if(name == null) return null;
            BuildingState found = this.states.get(name);
            if(type.isInstance(found)){
                return type.cast(found);
            }
            return null;
        }

        public BuildingState getState(String name){
            if(name == null) return null;
            return this.states.get(name);
        }

        public BuildingState getStatesAsSerialized(String name){
            if(name == null) return null;
            return this.statesAsSerialized.get(name);
        }

        public <state extends BuildingState> state getState(Class<state> type){
            stateValuesForSearching.reset();
            for(BuildingState state : stateValuesForSearching){
                if(type.isInstance(state)){
                    return type.cast(state);
                }
            }
            return null;
        }

        @Override
        public Building create(Block block, Team team) {
            super.create(block, team);

            for(ObjectMap.Entry<String,BuildingStateRequest> entry: stateRequests){
                BuildingState state = entry.value.factory.get();
                this.states.put(entry.key, state);
                this.statesAsSerialized.put(state.getName() + entry.key, state);
                this.stateTypes.add(state.getClass());
                this.allStates.add(state);
            }

            for(BuildingState state : this.states.values()){
                state.initState((BlockExtended) this.block, this);
            }

            for(BlockInput input: inputs){
                input.post(this);
            }
            return this;
        }

        @Override
        public void remove() {

            for(BlockInput input: inputs){
                input.remove(this);
            }

            for(InputListener<?> listener: listeners){
                listener.detach();
            }
            super.remove();
        }

        @Override
        public void placed() {
            super.placed();
            for(int i = 0; i < allStates.size; i++){
                BuildingState state = allStates.get(i);
                if(state != null) state.onPlace(this);
            }
            for(int i = 0; i < effects.size; i++){
                BlockEffect effect = effects.get(i);
                if(effect != null) effect.onPlace(this);
            }
        }

        @Override
        public void onRemoved() {
            super.onRemoved();

            for(BlockEffect effect: effects){
                effect.onRemoved(this);
            }

            for(ObjectMap.Entry<String, BuildingState> entry: states){
                entry.value.onRemove(this);
            }
        }

        @Override
        public void updateTile() {
            super.updateTile();

            tempStates.clear();
            this.states.values().toSeq(tempStates);

            for( int i = 0; i < tempStates.size; i++ ){
                BuildingState state = tempStates.get(i);
                state.update((BlockExtended) this.block, this);
            }

            for(int i = 0; i < effects.size; i++){
                BlockEffect effect = effects.get(i);
                effect.updateAlways(this);
            }
            if(efficiency > 0){
                for(int i = 0; i < effects.size; i++){
                    BlockEffect effect = effects.get(i);
                    effect.update(this);
                }
            }
        }

        @Override
        public void configure(Object value) {
            Object trueValue = value;
            if(value instanceof BuildConfigurationUnit buildConfig){
                trueValue = buildConfig.toByteArray();
            }
            super.configure(trueValue);
        }

        @Override
        public void configureAny(Object value) {
            Object trueValue = value;
            if(value instanceof BuildConfigurationUnit buildConfig){
                trueValue = buildConfig.toByteArray();
                Pools.free(buildConfig);
            }
            super.configureAny(trueValue);
        }

        @Override
        public Object config() {
            CopySchematicState state = CopySchematicState.get(CopySchematicState.class);
            state.subject = this;
            byte[] out = state.toByteArray();
            Pools.free(state);
            return out;
        }

        @Override
        @SuppressWarnings("unchecked")
        public void configured(Unit builder, Object value) {
            boolean found = false;
            Class<?> type = selectClass(value);

            if (builder != null && builder.isPlayer()) {
                this.updateLastAccess(builder.getPlayer());
            }
            if(value instanceof byte[] bytes){
                this.configured(builder, BuildConfigurationUnit.fromByteArray(bytes));
            }else if (this.block.configurations.containsKey(type)) {
                this.block.configurations.get(type).get(this, value);
                found = true;
            } else if (value instanceof Building build) {
                Object conf = build.config();
                if (conf != null && !(conf instanceof Building)) {
                    this.configured(builder, conf);
                }
            }
            if(!found && value instanceof BuildConfigurationUnit){
                Pools.free(value);
            }
        }

        @SuppressWarnings("DuplicatedCode")
        private static Class<?> selectClass(Object value) {
            Class<?> type = value == null ? Void.TYPE : (value.getClass().isAnonymousClass() ? value.getClass().getSuperclass() : value.getClass());
            if (value instanceof Item) {
                type = Item.class;
            }

            if (value instanceof Block) {
                type = Block.class;
            }

            if (value instanceof Liquid) {
                type = Liquid.class;
            }

            if (value instanceof UnitType) {
                type = UnitType.class;
            }

            if (value instanceof Unit) {
                type = Unit.class;
            }
            return type;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount) {
            if(amount > liquidCapacity - liquids.get(liquid)){
                float overflow = amount - (liquidCapacity - liquids.get(liquid));
                amount = amount - overflow;
                tempLiquid.set(liquid, overflow);
                for(BuildingState state: this.statesAsSerialized.values()){
                    state.onOverflow(tempLiquid);
                }
            }
            super.handleLiquid(source, liquid, amount);
        }

        /** Called when the block is destroyed. The tile is still intact at this stage. */
        @SuppressWarnings("DuplicatedCode")
        @Override
        public void onDestroyed(){
            float explosiveness = block.baseExplosiveness;
            float flammability = 0f;
            float power = 0f;

            if(block.hasItems){
                for(Item item : content.items()){
                    int amount = Math.min(items.get(item), explosionItemCap());
                    explosiveness += item.explosiveness * amount;
                    flammability += item.flammability * amount;
                    power += item.charge * Mathf.pow(amount, 1.1f) * 150f;
                }
            }

            if(block.hasLiquids){
                flammability += liquids.sum((liquid, amount) -> liquid.flammability * amount / 2f);
                explosiveness += liquids.sum((liquid, amount) -> liquid.explosiveness * amount / 2f);
            }

            if(block.consPower != null && block.consPower.buffered){
                power += this.power.status * block.consPower.capacity;
            }

            if(block.hasLiquids && state.rules.damageExplosions){
                liquids.each(this::splashLiquid);
            }
            tempContext.clear();
            tempContext.explosiveness = explosiveness * 3.5f * block.explosivenessScale;
            tempContext.flammability = flammability * block.flammabilityScale;
            tempContext.radius = tilesize * block.size / 2f;

            for(BlockEffect effect : effects){
                effect.onDestroyedExplosion(this, tempContext);
            }

            //cap explosiveness so fluid tanks/vaults don't instakill units
            Damage.dynamicExplosion(x, y,tempContext.flammability, tempContext.explosiveness, power, tempContext.radius, state.rules.damageExplosions, block.destroyEffect, block.baseShake);

            if(block.createRubble && !floor().solid && !floor().isLiquid){
                Effect.rubble(x, y, block.size);
            }
        }

        @Override
        public void removeFromProximity() {
            super.removeFromProximity();

            for(int i = 0; i < effects.size; i++){
                effects.get(i).removeFromProximity(this);
            }
        }

        @Override
        public void write(Writes write){
            super.write(write);
            //step one, count the non-transient states
            int count = 0;
            for(ObjectMap.Entry<String, BuildingState> entry : statesAsSerialized.entries()){
                if(!entry.value.isTransient()){
                    count++;
                }
            }

            //step two: perform write operations
            if(count > 255){
                Log.err("There are somehow more than 255 non-transient states on block " + this.block.name +". This is ridiculous.\nTo prevent save corruption, all states past the 255th will be discarded.");
                count = 255;
            }
            write.b(count);

            //guard against ever writing more states than count. This may happen if some building ends up with more than 255 states.
            int guardCount = 0;
            for(ObjectMap.Entry<String, BuildingState> entry : statesAsSerialized.entries()){
                if(!entry.value.isTransient() && guardCount < count){
                    write.str(entry.key);
                    write.i(entry.value.getVersion());

                    //prepare buffer to count the size of the data to be written
                    writeOutputStream.reset();

                    //send state data to buffer
                    entry.value.write(writeDelegate);

                    //write the number of bytes in the buffer, then write the contents of the buffer
                    write.i(writeOutputStream.size());
                    write.b(writeOutputStream.toByteArray());

                    guardCount++;
                }
            }
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            int numStates = read.b();
            for(int i = 0; i < numStates; i++){
                //read name of the state
                String name = read.str();
                //read version of the state
                int version = read.i();
                //read number of incoming bytes, for later.
                int size = read.i();

                BuildingState state = getStatesAsSerialized(name);

                if(state != null && state.getVersion() == version){
                    //state looks valid, should be safe to read it
                    state.read(read);
                } else {
                    //state is missing or wrong version, all bytes that
                    //   make up its data should be read and dumped
                    Log.warn("Dumped potentially invalid state with name " + name + " and version " + version);
                    read.b(size);
                }
            }
        }

        public BlockExtended getBlock(){
            return (BlockExtended) block;
        }

        @Override
        public boolean onConfigureBuildTapped(Building other) {
            boolean unconsumed = true;
            for(BlockInput input: inputs){
                unconsumed &= input.onConfigureBuildTapped(this, other);
            }
            return unconsumed && super.onConfigureBuildTapped(other);
        }

        @Override
        public void buildConfiguration(Table table) {
            for(BlockInput input: inputs){
                input.buildConfiguration(this, table);
            }
        }

        @Override
        public void displayBars(Table table) {
            super.displayBars(table);
            for(BuildingState state : this.states.values()){
                state.displayBars(this, table);
            }

            for(Consume consume: consumers){
                if(consume instanceof ExtendedConsume extend){
                    extend.displayBars(this, table);
                }
            }
        }

        @Override
        public float efficiencyScale() {
            if(inOptionalSection) return 1f;
            inOptionalSection = true;
            float scale = 1f;
            for(Consume consume: consumers){
                scale *= consume.efficiencyMultiplier(this);
            }
            inOptionalSection = false;
            return scale;
        }

        @Override
        public float edelta() {
            if(inOptionalSection){
                return (efficiency < 0.0001f)?0:(super.edelta() / efficiency) * potentialEfficiency;
            }
            return super.edelta();
        }

        @Override
        public float warmup() {
            return warmupSource.get(this);
        }

        @Override
        public float progress() {
            return progressSource.get(this);
        }

        @Override
        public float totalProgress() {
            return totalProgressSource.get(this);
        }

        /** Converts a local direction (e.g. front back left right) into a global direction (e.g. north south east west)*/
        public int fromLocalDir(int dir){
            return (this.block.rotate)? Mathf.mod(this.rotation + dir, 4): dir;
        }

        /** Converts a global direction (e.g. north south east west) into a local direction (e.g. front back left right)*/
        public int toLocalDir(int dir){
            return (this.block.rotate)? Mathf.mod(dir - this.rotation, 4): dir;
        }



        @Override
        public double sense(CustomSense sensor) {
            double result = Double.NaN;
            for(int i = 0; i < allStates.size; i++){
                BuildingState state = allStates.get(i);
                result = state.sense(sensor);
                if(!Double.isNaN(result)) break;
            }
            return result;
        }

        @Override
        public double sense(LAccess sensor) {
            double result = super.sense(sensor);
            if(Double.isNaN(result)){
                double out = Double.NaN;
                for(int i = 0; i < allStates.size; i++){
                    BuildingState state = allStates.get(i);
                    out = state.sense(sensor);
                    if(!Double.isNaN(out))break;
                }
                result = out;
            }
            return result;
        }

        @Override
        public double sense(Content content) {
            double result = super.sense(content);
            if(Double.isNaN(result)){
                double out = Double.NaN;
                for(int i = 0; i < allStates.size; i++){
                    BuildingState state = allStates.get(i);
                    out = state.sense(content);
                    if(!Double.isNaN(out))break;
                }
                result = out;
            }
            return result;
        }

        @Override
        public Object senseObject(CustomSense sensor) {
            Object result = noSensed;
            for(int i = 0; i < allStates.size; i++){
                BuildingState state = allStates.get(i);
                result = state.senseObject(sensor);
                if(result != noSensed)break;
            }
            return result;
        }

        @Override
        public Object senseObject(LAccess sensor) {
            Object result = noSensed;
            for(int i = 0; i < allStates.size; i++){
                BuildingState state = allStates.get(i);
                result = state.senseObject(sensor);
                if(result != noSensed)break;
            }
            return result;
        }
    }

    public interface BuildingStateSource<state extends BuildingState> extends Prov<state>{

    }

    public record BuildingStateRequest(BuildingStateSource<? extends BuildingState> factory, String name){}


}
