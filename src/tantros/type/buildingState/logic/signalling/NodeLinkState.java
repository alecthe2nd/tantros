package tantros.type.buildingState.logic.signalling;

import arc.func.Cons;
import arc.math.geom.Point2;
import arc.struct.Bits;
import arc.struct.IntSeq;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.core.World;
import mindustry.gen.Building;
import mindustry.world.Tile;
import tantros.type.blockConfig.logic.NodeLinkConfig;
import tantros.type.buildConfig.CopySchematicState;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.*;

public class NodeLinkState implements LinkState {

    public static final IntSeq tmpToRemove = new IntSeq();

    public IntSeq links = new IntSeq();
    public Bits dirtyFlags = new Bits();

    public IntSeq removed = new IntSeq();
    public IntSeq added = new IntSeq();

    public int lastChange = -2;

    public boolean dirty = false;

    public NodeLinkConfig nodeConfig;

    public NodeLinkState(NodeLinkConfig nodeConfig){
        this.nodeConfig = nodeConfig;
    }

    @Override
    public void onRemove(BlockExtended.BuildExtended build) {
        LinkState.super.onRemove(build);
    }

    @Override
    public void update(BlockExtended ownerType, BlockExtended.BuildExtended build) {
        if (this.lastChange != Vars.world.tileChanges) {
            this.lastChange = Vars.world.tileChanges;
            tmpToRemove.clear();
            for(int i = 0; i < links.size; i++){
                Building other = world.build(links.get(i));
                if(!this.validLink(build, other)){
                    tmpToRemove.add(links.get(i));
                }
            }
            for(int i = 0; i < tmpToRemove.size; i++){
                int removedValue = tmpToRemove.get(i);
                removed.add(removedValue);
                links.removeValue(removedValue);
                this.dirty = true;
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <E> void onConfig(BlockExtended.BuildExtended owner, E config) {
        if(config instanceof Point2[] points){
            IntSeq old = new IntSeq(links);

            //clear old
            for(int i = 0; i < old.size; i++){
                owner.block.configurations.get(Integer.class).get(owner, old.get(i));
            }

            //set new
            for(Point2 p : points){
                owner.block.configurations.get(Integer.class).get(owner, Point2.pack(p.x + owner.tileX(), p.y + owner.tileY()));
            }
        }
        if(config instanceof Integer integer){
            Building other = world.build(integer);
            NodeLinkState otherLink = null;
            if(nodeConfig.syncedLink && other instanceof BlockExtended.BuildExtended ex){
                otherLink = ex.getState(NodeLinkState.class);
            }
            boolean contains = links.contains(integer), valid = other != null && this.validLink(owner, other);
            boolean wouldAcceptLink = links.size < nodeConfig.connections && ((!nodeConfig.syncedLink || otherLink == null) || otherLink.links.size < otherLink.nodeConfig.connections);
            if(contains && other != null){
                //unlink
                remove(other.pos());
                if(otherLink != null){
                    otherLink.remove(owner.pos());
                }
                dirty = true;
            }else if(valid && wouldAcceptLink){
                add(other.pos());
                if(otherLink != null){
                    otherLink.add(owner.pos());
                }
                dirty = true;
            }
        }
    }

    @Override
    public boolean isTransient() {
        return false;
    }

    @Override
    public boolean isSchematicCopiable() {
        return true;
    }

    @Override
    public String getName() {
        return "NodeLinkState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void write(Writes write) {
        write.i(links.size);
        for(int i = 0; i < links.size; i++){
            write.i(links.get(i));
        }
    }

    @Override
    public void writeSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointWrites write) {
        write.i(links.size);
        for(int i = 0; i < links.size; i++){
            write.point(Point2.unpack(links.get(i)).sub(build.tile.x, build.tile.y));
        }
    }

    @Override
    public void read(Reads read) {
        links.clear();
        int size  = read.i();
        for(int i = 0; i < size; i++){
            add(read.i());
        }
    }

    @Override
    public void readSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointReads read) {
        links.clear();
        int size  = read.i();
        for(int i = 0; i < size; i++){
            add(read.point().add(build.tile.x, build.tile.y).pack());
        }
    }

    @Override
    public void reset() {
        links.clear();
        links.clear();
        dirtyFlags.clear();
    }

    @Override
    public boolean validLink(BlockExtended.BuildExtended build, Building other) {
        return other != null && build != other && other.isValid() && nodeConfig.filter.get(build, other) && !insulated(build, other);
    }

    @Override
    public boolean containsLink(BlockExtended.BuildExtended build, int other) {
        return links.contains(other);
    }

    @Override
    public void forEachDirtyLink(DirectedLinkCons doer, BlockExtended.BuildExtended build) {
        for(int i = 0; i < links.size; i++){
            Building found = Vars.world.build(links.get(i));
            if(dirtyFlags.get(i) && found != null && found.isValid()){
                doer.get(found, build.relativeTo(found));
            }
            dirtyFlags.set(i, false);
        }
    }

    @Override
    public void forEachLink(DirectedLinkCons doer, BlockExtended.BuildExtended build) {
        for(int i = 0; i < links.size; i++){
            Building found = Vars.world.build(links.get(i));
            if(found != null && found.isValid()){
                doer.get(found, build.relativeTo(found));
            }
        }
    }

    @Override
    public boolean anyDirty() {
        return !dirtyFlags.isEmpty();
    }

    @Override
    public boolean any() {
        return !links.isEmpty();
    }

    @Override
    public boolean anyRemoved() {
        return !removed.isEmpty();
    }

    @Override
    public void forEachAdded(Cons<Building> doer) {
        for(int i = 0; i < added.size; i++){
            Building add = Vars.world.build(added.get(i));
            if(add != null && add.isValid()){
                doer.get(add);
            }
        }
        added.clear();
    }

    @Override
    public void forEachRemoved(Cons<Building> doer) {
        for(int i = 0; i < removed.size; i++){
            Building remove = Vars.world.build(removed.get(i));
            if(remove != null && remove.isValid()){
                doer.get(remove);
            }
        }
        removed.clear();
    }

    public static boolean insulated(Tile tile, Tile other){
        return insulated(tile.x, tile.y, other.x, other.y);
    }

    public static boolean insulated(Building tile, Building other){
        return insulated(tile.tileX(), tile.tileY(), other.tileX(), other.tileY());
    }

    public static boolean insulated(int x, int y, int x2, int y2){
        return World.raycast(x, y, x2, y2, (wx, wy) -> {
            Building tile = world.build(wx, wy);
            return tile != null && tile.isInsulated();
        });
    }

    public void add(int i){
        added.addUnique(i);
        links.addUnique(i);
    }

    public void remove(int i){
        links.removeValue(i);
        removed.addUnique(i);
    }
}
