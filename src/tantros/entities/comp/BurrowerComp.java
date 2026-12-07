package tantros.entities.comp;

import arc.graphics.g2d.TextureRegion;
import ent.anno.Annotations.*;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.type.UnitType;
import tantros.TantrosVars;
import tantros.gen.Burrowerc;
import tantros.type.units.BurrowerUnitType;

import static tantros.type.units.BurrowerUnitType.canDislodge;

@EntityComponent
abstract public class BurrowerComp implements Legsc {

    public boolean burrowed = false;

    public int burrowCooldown = 0;

    public void burrowed(boolean burrow){
        if(burrowCooldown <= 0){
            burrowed = burrow;
        }
    }

    public void triggerCooldown(){
        triggerCooldown(burrowCooldown);
    }

    public void triggerCooldown(int cooldown){
        if(cooldown > 0) burrowed = false;
        if(cooldown > burrowCooldown) burrowCooldown = cooldown;
    }

    public void dislodge(Bullet bullet){
        if(canDislodge(bullet)){
            if(this.type() instanceof BurrowerUnitType btype){
                if(this.burrowed) this.apply(btype.dislodgeEffect, btype.dislodgeStatusDuration);
            }
            this.triggerCooldown(90);
        }
    }

    @Replace(1)
    @Override
    public boolean collides(Hitboxc other) {
        return hittable() && (!burrowed || (other instanceof Burrowerc burrower && burrower.burrowed()) || ((other instanceof Bullet bullet) && (canDislodge(bullet) || TantrosVars.sonarTracking.get(bullet.team, this.x(), this.y()))));
    }

    /*@Replace(1)
    @Override
    public boolean checkTarget( boolean targetAir, boolean targetGround) {
        return ((isGrounded() && targetGround) || (isFlying() && targetAir)) && (!burrowed || (TantrosVars.sonarTracking.get((this.team() == Vars.player.team())? Vars.state.rules.waveTeam :Vars.player.team(), this.x(), this.y())));
    }*/

    @Replace(1)
    @Override
    public boolean targetable(Team team) {
        return type().targetable(self(), team)  && (!burrowed || (TantrosVars.sonarTracking.get(team, this.x(), this.y())));
    }

    @Replace(1)
    @Override
    public TextureRegion icon() {
        UnitType type = type();
        return (this.burrowed && Vars.player.team() != this.team() && type instanceof BurrowerUnitType btype) ? btype.minimapDisplay: type.uiIcon;
    }
}
