package com.skybonsai.fluid;

import com.skybonsai.registry.ModFluids;
import com.skybonsai.registry.ModItems;
import com.skybonsai.tree.TreeType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCauldronInteractionEvent;
import net.neoforged.neoforge.fluids.FluidType;

public final class ResinCauldronInteractions {
    private static final Identifier MILK_DISPATCHER = Identifier.fromNamespaceAndPath("skybonsai", "milk_cauldron");
    private static final int FULL_LEVEL = 3;

    private ResinCauldronInteractions() {
    }

    @SubscribeEvent
    public static void registerDispatcher(RegisterCauldronInteractionEvent.Dispatcher event) {
        event.register(MILK_DISPATCHER, ModFluids.MILK_CAULDRON_INTERACTIONS);
        for (TreeType type : TreeType.values()) {
            event.register(Identifier.fromNamespaceAndPath("skybonsai", type.getId() + "_resin_cauldron"), ModFluids.RESIN_CAULDRON_INTERACTIONS.get(type));
        }
    }

    @SubscribeEvent
    public static void registerInteractions(RegisterCauldronInteractionEvent.Interaction event) {
        event.registerToAll(Items.MILK_BUCKET, ResinCauldronInteractions::addMilk);
        event.registerToAll(ModFluids.MILK_BUCKET.get(), ResinCauldronInteractions::addMilk);
        event.registerToAll(Items.BUCKET, ResinCauldronInteractions::takeFluid);
        for (TreeType type : TreeType.values()) {
            event.registerToAll(type.getRefinedDrop(), (state, level, pos, player, hand, stack) -> makeResin(type, state, level, pos, player, hand, stack));
            Identifier dispatcher = Identifier.fromNamespaceAndPath("skybonsai", type.getId() + "_resin_cauldron");
            event.register(dispatcher, ModItems.COMMON_ACORN.get(), (state, level, pos, player, hand, stack) -> convertAcorn(type, state, level, pos, player, hand, stack));
            event.register(dispatcher, ItemTags.SHOVELS, (state, level, pos, player, hand, stack) -> extractResin(type, state, level, pos, player, hand, stack));
        }
    }

    @SubscribeEvent
    public static void registerFluidContent(net.neoforged.neoforge.fluids.RegisterCauldronFluidContentEvent event) {
        event.register(ModFluids.MILK_CAULDRON.get(), ModFluids.MILK.get(), FluidType.BUCKET_VOLUME, LayeredCauldronBlock.LEVEL);
        for (TreeType type : TreeType.values()) {
            event.register(ModFluids.RESIN_CAULDRONS.get(type).get(), ModFluids.RESIN.get(type).get(), FluidType.BUCKET_VOLUME, LayeredCauldronBlock.LEVEL);
        }
    }

    private static InteractionResult addMilk(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.is(Blocks.CAULDRON) && hasFireBelow(level, pos)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, ModFluids.MILK_CAULDRON.get().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, FULL_LEVEL));
                consumeAndGiveEmpty(player, hand, stack);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult makeResin(TreeType type, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.is(ModFluids.MILK_CAULDRON.get()) && state.getValue(LayeredCauldronBlock.LEVEL) == FULL_LEVEL && hasFireBelow(level, pos)) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, ModFluids.RESIN_CAULDRONS.get(type).get().defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, FULL_LEVEL));
                stack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult convertAcorn(TreeType type, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(LayeredCauldronBlock.LEVEL) > 0) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, state.getValue(LayeredCauldronBlock.LEVEL) == 1
                        ? Blocks.CAULDRON.defaultBlockState()
                        : state.setValue(LayeredCauldronBlock.LEVEL, state.getValue(LayeredCauldronBlock.LEVEL) - 1));
                stack.shrink(1);
                giveOrDrop(player, hand, stack, ModItems.ACORNS.get(type).get().getDefaultInstance());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult extractResin(TreeType type, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.getValue(LayeredCauldronBlock.LEVEL) == FULL_LEVEL) {
            if (!level.isClientSide()) {
                level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                stack.hurtAndBreak(30, player, hand);
                giveOrDrop(player, hand, stack, ModItems.RESINS.get(type).get().getDefaultInstance());
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static InteractionResult takeFluid(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (state.is(ModFluids.MILK_CAULDRON.get()) || isResinCauldron(state)) {
            if (!level.isClientSide() && state.getValue(LayeredCauldronBlock.LEVEL) == FULL_LEVEL) {
                ItemStack bucket = state.is(ModFluids.MILK_CAULDRON.get())
                        ? ModFluids.MILK_BUCKET.get().getDefaultInstance()
                        : findResinBucket(state);
                if (!bucket.isEmpty()) {
                    level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    stack.shrink(1);
                    giveOrDrop(player, hand, stack, bucket);
                }
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    private static boolean isResinCauldron(BlockState state) {
        for (TreeType type : TreeType.values()) {
            if (state.is(ModFluids.RESIN_CAULDRONS.get(type).get())) {
                return true;
            }
        }
        return false;
    }

    private static ItemStack findResinBucket(BlockState state) {
        for (TreeType type : TreeType.values()) {
            if (state.is(ModFluids.RESIN_CAULDRONS.get(type).get())) {
                return ModFluids.RESIN_BUCKETS.get(type).get().getDefaultInstance();
            }
        }
        return ItemStack.EMPTY;
    }

    private static boolean hasFireBelow(Level level, BlockPos pos) {
        return level.getBlockState(pos.below()).is(Blocks.FIRE) || level.getBlockState(pos.below()).is(Blocks.SOUL_FIRE);
    }

    private static void consumeAndGiveEmpty(Player player, InteractionHand hand, ItemStack stack) {
        stack.shrink(1);
        if (stack.isEmpty()) {
            player.setItemInHand(hand, new ItemStack(Items.BUCKET));
        } else if (!player.getInventory().add(new ItemStack(Items.BUCKET))) {
            player.drop(new ItemStack(Items.BUCKET), false);
        }
    }

    private static void giveOrDrop(Player player, InteractionHand hand, ItemStack stack, ItemStack result) {
        if (stack.isEmpty()) {
            player.setItemInHand(hand, result);
        } else if (!player.getInventory().add(result)) {
            player.drop(result, false);
        }
    }
}
