package tantros.type.buildingState.logic;

import arc.math.geom.Geometry;
import arc.math.geom.Point2;
import arc.struct.IntSet;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import tantros.logic.operations.Operation;
import tantros.logic.operations.Operations;
import tantros.type.blockConfig.OperationConfig;
import tantros.type.buildConfig.CopySchematicState;
import tantros.type.buildConfig.SetOperation;
import tantros.type.buildingState.BuildingState;
import tantros.world.blocks.BlockExtended;

import java.util.Objects;

public class OperationSettingState implements BuildingState {

    public static final Point2[] tmpPoints = new Point2[4];

    public static IntSet tmpSet = new IntSet();

    public OperationConfig config;

    public Operation currentOperation = Operations.none;

    public int[] paramPriority = new int[]{0,1,2,3};

    public boolean dirty = false;

    public OperationSettingState(OperationConfig config){
        this.config = config;
    }

    @Override
    public <E> void onConfig(BlockExtended.BuildExtended owner, E config) {
        if( config instanceof SetOperation setOp){
            this.currentOperation = setOp.operation;
            this.dirty = true;
            int min = Math.min(paramPriority.length, setOp.paramPriority.length);
            System.arraycopy(setOp.paramPriority, 0, this.paramPriority, 0, min);
            ensure();
            Pools.free(setOp);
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
        return "OperationSettingState";
    }

    @Override
    public int getVersion() {
        return 2;
    }

    @Override
    public void write(Writes write) {
        write.bool(this.dirty);
        write.str(this.currentOperation.name);
        write.b(paramPriority.length);
        for (int j : paramPriority) {
            write.b(j);
        }
    }

    @Override
    public void writeSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointWrites write) {
        write.str(this.currentOperation.name);
        write.b(paramPriority.length);
        for (int j : paramPriority) {
            write.b(j);
        }
        for(Point2 point: Geometry.getD4Points()){
            write.point(point);
        }
    }

    @Override
    public void read(Reads read) {
        this.dirty = read.bool();
        this.currentOperation = Operations.namedAll.get(read.str());
        if (this.currentOperation == null){
            this.currentOperation = Operations.none;
        }
        int size = read.b();
        for(int i = 0; i < size; i++){
            paramPriority[i] = read.b();
        }
        ensure();
    }

    @Override
    public void readSchematic(BlockExtended.BuildExtended build, CopySchematicState.PointReads read) {
        this.currentOperation = Operations.namedAll.get(read.str());
        if (this.currentOperation == null){
            this.currentOperation = Operations.none;
        }
        int size = read.b();
        int left = -1, right = -1;
        for(int i = 0; i < size; i++){
            paramPriority[i] = read.b();
            if(paramPriority[i] == 1) left = i;
            if(paramPriority[i] == 3) right = i;
        }
        int indexfirst = -1;
        for(int i = 0; i < 4; i++){
            tmpPoints[i] = read.point();
            if(Objects.equals(tmpPoints[i], Geometry.d4(0))){
                indexfirst = i;
            };
        }
        if(indexfirst != -1 && left != -1 && right != -1 && !Objects.equals(tmpPoints[(indexfirst + 1) % 4], Geometry.d4[1])){
            int temp = paramPriority[left];
            paramPriority[left] = paramPriority[right];
            paramPriority[right] = temp;
        }
        ensure();
    }

    @Override
    public void reset() {
        this.dirty = true;
        this.currentOperation = Operations.none;
        paramPriority = new int[]{0,1,2,3};
        ensure();
    }

    public void ensure(){
        tmpSet.clear();
        for(int i = 0; i < paramPriority.length; i++){
            int prio = paramPriority[i];
            if(!tmpSet.contains(prio)){
                tmpSet.add(prio);
            } else {
                paramPriority[i] = -1;
            }
        }
        int next = 0;
        for(int i = 0; i < paramPriority.length; i++){
            int prio = paramPriority[i];
            if(prio == -1){
                while(tmpSet.contains(next)){
                    next++;
                }
                paramPriority[i] = next;
                tmpSet.add(next);
            }
        }
    }
}
