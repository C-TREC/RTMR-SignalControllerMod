package jp.masa.signalcontrollermod.utils;

import net.minecraft.nbt.CompoundTag;

/** the mod's own mutable position (1.7.10 had no BlockPos); NBT {x, y, z} as 1.7.10 */
public class BlockPos {
    public int X;
    public int Y;
    public int Z;

    public BlockPos() {
        this.X = 0;
        this.Y = 0;
        this.Z = 0;
    }

    public BlockPos(int x, int y, int z) {
        this.X = x;
        this.Y = y;
        this.Z = z;
    }

    public boolean equals(BlockPos pos) {
        return this.X == pos.X && this.Y == pos.Y && this.Z == pos.Z;
    }

    public static CompoundTag writeToNBT(BlockPos blockPos) {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt("x", blockPos.X);
        nbt.putInt("y", blockPos.Y);
        nbt.putInt("z", blockPos.Z);
        return nbt;
    }

    public static BlockPos readFromNBT(CompoundTag nbt) {
        int x = nbt.getInt("x");
        int y = nbt.getInt("y");
        int z = nbt.getInt("z");
        return new BlockPos(x, y, z);
    }

    public static BlockPos fromIntArray(int[] intArray) {
        if (intArray.length == 3) {
            return new BlockPos(intArray[0], intArray[1], intArray[2]);
        } else {
            return new BlockPos();
        }
    }

    public net.minecraft.core.BlockPos toMc() {
        return new net.minecraft.core.BlockPos(this.X, this.Y, this.Z);
    }

    @Override
    public String toString() {
        return "(" + this.X + ", " + this.Y + ", " + this.Z + ")";
    }
}
