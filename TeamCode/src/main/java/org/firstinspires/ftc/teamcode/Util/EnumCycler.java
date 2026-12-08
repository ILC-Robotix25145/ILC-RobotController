package org.firstinspires.ftc.teamcode.Util;

public class EnumCycler<T extends Enum<T>> {
    private final T[] values;
    private T current;

    public EnumCycler(Class<T> enumClass, T initialValue) {
        this.values = enumClass.getEnumConstants();
        current = initialValue;
    }

    public T get() {
        return current;
    }

    public void set(T newVal) {
        current = newVal;
    }

    public T cycle() {
        return cycle(+1);
    }

    public T cycle(int direction) {
        current = values[Math.floorMod(
                current.ordinal() + direction,
                values.length
        )];

        return current;
    }
}
