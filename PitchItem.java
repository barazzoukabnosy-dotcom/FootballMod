package com.abnosy.footballmod;

import com.abnosy.footballmod.entity.FootballEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Builds a 31 x 21 pitch centred on the clicked block. The far goal is red, the near goal blue. */
public class PitchItem extends Item {
    public PitchItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (level.isClientSide || player == null) return InteractionResult.sidedSuccess(level.isClientSide);
        if (!player.getAbilities().instabuild) {
            player.displayClientMessage(Component.translatable("message.footballmod.creative_only"), true);
            return InteractionResult.FAIL;
        }
        BlockPos c = context.getClickedPos();
        Direction forward = context.getHorizontalDirection();
        Direction side = forward.getClockWise();

        for (int l = -18; l <= 18; l++) {
            for (int w = -11; w <= 11; w++) {
                BlockPos p = c.relative(forward, l).relative(side, w);
                int al = Math.abs(l), aw = Math.abs(w);
                boolean inField = al <= 15 && aw <= 10;
                boolean inGoal = al > 15 && al <= 17 && aw <= 2;
                for (int y = 1; y <= 6; y++) place(level, p.above(y), Blocks.AIR.defaultBlockState());

                BlockState floor = Blocks.GREEN_CONCRETE.defaultBlockState();
                long circle = Math.round(Math.sqrt(l * l + w * w));
                if (inField && (al == 15 || aw == 10 || l == 0 || circle == 4)) floor = Blocks.WHITE_CONCRETE.defaultBlockState();
                if (inGoal) floor = (l > 0 ? Blocks.RED_CONCRETE : Blocks.BLUE_CONCRETE).defaultBlockState();
                place(level, p, floor);

                boolean net = (al == 18 && aw <= 3) || (al > 15 && al <= 17 && aw == 3);
                boolean fence = !inField && !inGoal && !net && ((aw == 11 && al <= 16) || (al == 16 && aw <= 10));
                if (net) for (int y = 1; y <= 3; y++) place(level, p.above(y), Blocks.IRON_BARS.defaultBlockState());
                if (inGoal) place(level, p.above(4), Blocks.IRON_BARS.defaultBlockState());
                if (al == 16 && aw == 3) for (int y = 1; y <= 4; y++) place(level, p.above(y), Blocks.QUARTZ_BLOCK.defaultBlockState());
                if (fence) place(level, p.above(1), Blocks.OAK_FENCE.defaultBlockState());
            }
        }
        FootballEntity ball = new FootballEntity(FootballMod.FOOTBALL_ENTITY.get(), level);
        ball.setPos(c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5);
        level.addFreshEntity(ball);
        return InteractionResult.SUCCESS;
    }

    private static void place(Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, Block.updateFromNeighbourShapes(state, level, pos), 3);
    }
}
