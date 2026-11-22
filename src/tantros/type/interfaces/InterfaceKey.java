package tantros.type.interfaces;

public interface InterfaceKey<Type extends BuildingInterface> {
    Class<Type> getType();
}
