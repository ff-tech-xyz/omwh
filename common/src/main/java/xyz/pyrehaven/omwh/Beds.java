package xyz.pyrehaven.omwh;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Bed checks that work on every supported Minecraft version.
 *
 * 26.3 added straw beds and a new AbstractBedBlock parent class that 26.1 and 26.2 don't have.
 * Every bed on every version has the same two block-state properties (which half it is and which
 * way it faces), so OMWH looks at those instead of the block's class.
 */
final class Beds {
    private Beds() {}

    static boolean isBed(BlockState state) {
        return state.hasProperty(BlockStateProperties.BED_PART)
                && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING);
    }

    static Direction facing(BlockState state) {
        return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    /** Direction from this half of the bed to the other half (same as the game's own rule). */
    static Direction connectedDirection(BlockState state) {
        Direction facing = facing(state);
        return state.getValue(BlockStateProperties.BED_PART) == BedPart.FOOT ? facing : facing.getOpposite();
    }
}
