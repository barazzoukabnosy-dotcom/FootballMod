package com.abnosy.footballmod;

import com.abnosy.footballmod.entity.FootballBot;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class BotItem extends Item {
    public BotItem(Properties properties) { super(properties); }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!level.isClientSide) {
            BlockPos p = context.getClickedPos().relative(context.getClickedFace());
            FootballBot bot = new FootballBot(FootballMod.BOT.get(), level);
            bot.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            level.addFreshEntity(bot);
            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
