package tantros.type.buildingState.logic.signalling;

import arc.func.Cons;
import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.Bits;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.world.Tile;
import tantros.type.blockConfig.logic.BeamLinkConfig;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

import static mindustry.Vars.world;

public class BeamLinkState implements BuildingState, LinkState {

    public BeamLinkConfig config;

    public boolean[] enabledDir = new boolean[4];
    public Building[] links = new Building[4];
    public Tile[] dests = new Tile[4];
    public Bits dirtyFlags = new Bits(4);

    public Seq<Building> removed = new Seq<>();

    public int lastChange = -2;
    private int lastRotation = 0;
    public boolean refresh = false;
    public boolean any;

    public BeamLinkState(BeamLinkConfig config) {
        this.config = config;
    }

    @Override
    public void initState(BlockExtended ownerType, BlockExtended.BuildExtended owner) {
        System.arraycopy(config.dir, 0, enabledDir, 0, 4);
    }

    @Override
    public void update(BlockExtended ownerType, BlockExtended.BuildExtended build) {
        if(lastRotation != build.rotation) world.tileChanges ++;

        if (this.lastChange != Vars.world.tileChanges || refresh) {
            this.lastChange = Vars.world.tileChanges;
            this.updateDirections(build);
        }
    }

    public void updateDirections(BlockExtended.BuildExtended build) {
        if(dirtyFlags.isEmpty()) removed.clear();
        for(int i = 0; i < 4; ++i) {
            Building prev = this.links[i];
            this.links[i] = null;
            this.dests[i] = null;
            this.any = false;
            if(beamOn(build, i)) {
                Point2 dir = Geometry.d4[i];
                int offset = build.block.size / 2;

                for (int j = 1 + offset; j <= this.config.range + offset; ++j) {
                    Building other = Vars.world.build(build.tile.x + j * dir.x, build.tile.y + j * dir.y);
                    if (other != null && other.isInsulated()) {
                        break;
                    }

                    if (validLink(build, other, i)) {
                        this.links[i] = other;
                        this.dests[i] = Vars.world.tile(build.tile.x + j * dir.x, build.tile.y + j * dir.y);
                        this.any = true;
                        break;
                    }
                }
            }
            if(links[i] != prev){
                dirtyFlags.set(i);
                if(prev != null){
                    removed.add(prev);
                }
            }
        }
    }

    /** Fetches whether this block has a beam in this absolute direction.*/
    public boolean beamOn(BlockExtended.BuildExtended build, int dir){
        return this.enabledDir[build.toLocalDir(dir)];
    }

    @Override
    public String getName() {
        return "SignalBeamState";
    }

    @Override
    public int getVersion() {
        return 0;
    }

    @Override
    public void reset() {

    }

    @Override
    public boolean validLink(BlockExtended.BuildExtended build, Building other) {
        if (other == null) return false;
        return validLink(build, other, build.relativeTo(other));
    }

    @Override
    public boolean containsLink(BlockExtended.BuildExtended build, int other) {
        for (Tile dest : dests) {
            if (dest.pos() == other) {
                return true;
            }
        }
        return false;
    }

    public boolean validLink(BlockExtended.BuildExtended build, Building other, int i) {
        boolean allowed = other != null && other.team == build.team && config.condition.get(build, other);
        if(other instanceof BlockExtended.BuildExtended ex){
            BeamLinkState otherBeam = ex.getState(BeamLinkState.class);
            SignalInputState otherIn = ex.getState(SignalInputState.class);
            allowed &= (otherIn != null && otherIn.config.dir[ex.toLocalDir((i + 2) % 4)]);
            allowed &= otherBeam == null || !otherBeam.beamOn(ex, (i + 2) % 4);
        }
        return allowed;
    }

    @Override
    public void forEachDirtyLink(DirectedLinkCons doer, BlockExtended.BuildExtended build) {
        for(int i = 0; i < links.length; i++){
            if(dirtyFlags.get(i) && links[i] != null && links[i].isValid()){
                doer.get(links[i], i);
            }
            dirtyFlags.set(i, false);
        }
    }

    @Override
    public void forEachLink(DirectedLinkCons doer, BlockExtended.BuildExtended build) {
        for(int i = 0; i < links.length; i++){
            if(links[i] != null && links[i].isValid()){
                doer.get(links[i], i);
            }
        }
    }

    @Override
    public boolean anyDirty() {
        return !dirtyFlags.isEmpty();
    }

    @Override
    public boolean anyRemoved() {
        return !removed.isEmpty();
    }

    @Override
    public boolean any() {
        return any;
    }

    @Override
    public void forEachRemoved(Cons<Building> doer) {
        for(int i = 0; i < removed.size; i++){
            Building remove = removed.get(i);
            if(remove != null && remove.isValid()){
                doer.get(remove);
            }
        }
        removed.clear();
    }

    @Override
    public void forEachAdded(Cons<Building> doer) {
        return;
    }
}
