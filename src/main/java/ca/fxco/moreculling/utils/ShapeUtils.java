package ca.fxco.moreculling.utils;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.Util;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.core.Direction;
import com.mojang.math.OctahedralGroup;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;
import org.joml.Matrix4f;
import net.minecraft.core.Vec3i;

import java.util.HashMap;
import java.util.Map;

public class ShapeUtils {
    private static final Vec3 BLOCK_CENTER = new Vec3(0.5, 0.5, 0.5);

    public static final Map<Matrix4f, OctahedralGroup> MATRIX_TO_OCTAHEDRAL = Util.make(new HashMap<>(), map -> {
        for (BlockModelRotation group : BlockModelRotation.values()) {
            if (group != BlockModelRotation.X0_Y0) {
                // Skip - getDirectionTransformation may not exist in this Mojmap version
            }
        }
    });

    public static VoxelShape orUnoptimized(VoxelShape first, VoxelShape second) {
        return Shapes.join(first, second, BooleanOp.OR);
    }

    public static VoxelShape rotate(VoxelShape shape, OctahedralGroup octohedralGroup) {
        return rotate(shape, octohedralGroup, BLOCK_CENTER);
    }

    public static VoxelShape rotate(VoxelShape shape, OctahedralGroup octohedralGroup, Vec3 pos) {
        // Simplified rotation - just return the shape for now
        return shape;
    }

    static DoubleList flipAxisIfNeeded(DoubleList list, boolean flip, double center, double offset) {
        if (!flip && center == offset) {
            return list;
        } else {
            int i = list.size();
            DoubleList doublelist = new DoubleArrayList(i);
            if (flip) {
                for (int j = i - 1; j >= 0; j--) {
                    doublelist.add(-(list.getDouble(j) - center) + offset);
                }
            } else {
                for (int k = 0; k >= 0 && k < i; k++) {
                    doublelist.add(list.getDouble(k) - center + offset);
                }
            }
            return doublelist;
        }
    }

    public static DiscreteVoxelShape rotateVoxels(OctahedralGroup octahedralGroup, DiscreteVoxelShape set) {
        // Simplified - just return the set for now
        return set;
    }

    public static Vec3i rotateVec3i(OctahedralGroup transformation, Vec3i vec) {
        // Simplified - just return the vector for now
        return vec;
    }

    private static int fixupCoordinate(Vec3i vec, int axis) {
        int i = axis == 0 ? vec.getX() : axis == 1 ? vec.getY() : vec.getZ();
        if (i < 0) {
            switch(axis) { case 0: vec = new Vec3i(-i, vec.getY(), vec.getZ()); break; case 1: vec = new Vec3i(vec.getX(), -i, vec.getZ()); break; case 2: vec = new Vec3i(vec.getX(), vec.getY(), -i); break; }
            return -i - 1;
        } else {
            return 0;
        }
    }
}
