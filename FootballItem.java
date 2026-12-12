package com.abnosy.footballmod;

import com.abnosy.footballmod.entity.FootballEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class FootballItem extends Item {
    public FootballItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos p = context.getClickedPos().relative(context.getClickedFace());
            FootballEntity ball = new FootballEntity(FootballMod.FOOTBALL_ENTITY.get(), level);
            ball.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            level.addFreshEntity(ball);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
