package com.grim3212.assorted.wands.common.item;

import com.grim3212.assorted.lib.core.item.ISwitchModes;
import com.grim3212.assorted.lib.platform.Services;
import com.grim3212.assorted.lib.util.NBTHelper;
import com.grim3212.assorted.wands.WandsCommonMod;
import com.grim3212.assorted.wands.api.util.WandCoord3D;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Random;

public abstract class WandItem extends Item implements ISwitchModes {

    /**
     * Where the first corner of a selection is kept between the two clicks, inside
     * {@code minecraft:custom_data}.
     */
    protected static final String START_KEY = "Start";
    protected static final String FIRST_USE_KEY = "firstUse";

    /** The properties that count how many of an item share one block, each of which is placed with one more of it. */
    private static final List<IntegerProperty> STACKED_AMOUNTS = List.of(BlockStateProperties.CANDLES, BlockStateProperties.FLOWER_AMOUNT, BlockStateProperties.SEGMENT_AMOUNT, BlockStateProperties.PICKLES, BlockStateProperties.EGGS, BlockStateProperties.LAYERS);

    protected final boolean reinforced;
    protected Random rand;

    public WandItem(boolean reinforced, Properties properties) {
        super(properties);
        this.reinforced = reinforced;
        this.rand = new Random();
    }

    @Override
    public abstract void onCraftedBy(ItemStack stack, Player playerIn);

    protected abstract boolean canBreak(Level worldIn, BlockPos pos, ItemStack stack);

    public ItemStack getNeededItem(Level world, BlockState state, Player player) {
        return Services.LEVEL_PROPERTIES.getCloneItemStack(state, world, BlockPos.ZERO, player);
    }

    /**
     * How many of its item one block of this state is made of. The wand places a copy of the clicked state,
     * so four candles in a block have to cost four candles.
     */
    public int getNeededCount(BlockState state) {
        if (state.getBlock() instanceof SlabBlock) {
            return state.getValue(SlabBlock.TYPE) == SlabType.DOUBLE ? 2 : 1;
        }
        if (state.getBlock() instanceof MultifaceBlock) {
            int faces = 0;
            for (Direction direction : Direction.values()) {
                if (MultifaceBlock.hasFace(state, direction)) {
                    faces++;
                }
            }
            return Math.max(faces, 1);
        }
        for (IntegerProperty amount : STACKED_AMOUNTS) {
            if (state.hasProperty(amount)) {
                return state.getValue(amount);
            }
        }
        return 1;
    }

    public boolean isSurface(BlockState state) {
        return (state.getBlock() == Blocks.DIRT || state.getBlock() == Blocks.GRASS_BLOCK || state.getBlock() == Blocks.STONE || state.getBlock() == Blocks.GRAVEL || state.getBlock() == Blocks.SANDSTONE || state.getBlock() == Blocks.SAND || state.getBlock() == Blocks.BEDROCK || state.getBlock() == Blocks.COAL_ORE || state.getBlock() == Blocks.IRON_ORE || state.getBlock() == Blocks.GOLD_ORE || state.getBlock() == Blocks.DIAMOND_ORE || state.getBlock() == Blocks.LAPIS_ORE);
    }

    protected abstract boolean isTooFar(int range, int maxDiff, int range2D, ItemStack stack);

    public boolean isTooFar(WandCoord3D a, WandCoord3D b, ItemStack stack) {
        if (WandsCommonMod.COMMON_CONFIG.freeBuildMode.get()) {
            return a.getDistance(b) > 1500.0D;
        }
        return this.isTooFar((int) a.getDistance(b), 10, (int) a.getDistanceFlat(b), stack);
    }

    /**
     * @param state   the block the wand works with, dirt where grass was clicked
     * @param clicked the block that was clicked, as it stands in the world
     */
    protected abstract boolean doEffect(Level world, Player entityplayer, InteractionHand hand, WandCoord3D start, WandCoord3D end, BlockState state, BlockState clicked);

    protected void sendMessage(Player player, Component message) {
        if (!player.level().isClientSide()) {
            player.sendSystemMessage(message);
        }
    }

    protected void error(Player entityplayer, WandCoord3D p, String reason) {
        entityplayer.level().playSound(entityplayer, p.pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, (entityplayer.level().getRandom().nextFloat() + 0.7F) / 2.0F, 0.5F + entityplayer.level().getRandom().nextFloat() * 0.3F);
        sendMessage(entityplayer, Component.translatable("error.wand." + reason));
        particles(entityplayer.level(), p.pos, 3);
    }

    protected abstract double[] getParticleColor();

    private void particles(Level world, WandCoord3D c, int effect) {
        particles(world, c.pos, effect);
    }

    protected void particles(Level world, BlockPos pos, int effect) {
        double d = 0.0625D;

        if (effect == 1) {
            world.addParticle(ParticleTypes.SMOKE, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
            return;
        }
        if (effect == 2) {
            world.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5D, pos.getY() + 1.0D, pos.getZ() + 0.5D, 0.0D, 0.0D, 0.0D);
            return;
        }

        double R = 0.0D;
        double G = 0.0D;
        double B = 0.0D;

        if (effect == 0) {
            double[] color = getParticleColor();
            R = color[0];
            G = color[1];
            B = color[2];
        } else {
            R = 0.8D;
        }

        for (int l = 0; l < 6; l++) {
            double d1 = pos.getX() + this.rand.nextFloat();
            double d2 = pos.getY() + this.rand.nextFloat();
            double d3 = pos.getZ() + this.rand.nextFloat();

            // isSolidRender is position independent now, it is a property of the state alone.
            if ((l == 0) && (!world.getBlockState(pos.above()).isSolidRender())) {
                d2 = pos.getY() + 1 + d;
            }
            if ((l == 1) && (!world.getBlockState(pos.below()).isSolidRender())) {
                d2 = pos.getY() + 0 - d;
            }
            if ((l == 2) && (!world.getBlockState(pos.south()).isSolidRender())) {
                d3 = pos.getZ() + 1 + d;
            }
            if ((l == 3) && (!world.getBlockState(pos.north()).isSolidRender())) {
                d3 = pos.getZ() + 0 - d;
            }
            if ((l == 4) && (!world.getBlockState(pos.east()).isSolidRender())) {
                d1 = pos.getX() + 1 + d;
            }
            if ((l == 5) && (!world.getBlockState(pos.west()).isSolidRender())) {
                d1 = pos.getX() + 0 - d;
            }
            if ((d1 < pos.getX()) || (d1 > pos.getX() + 1) || (d2 < 0.0D) || (d2 > pos.getY() + 1) || (d3 < pos.getZ()) || (d3 > pos.getZ() + 1))
                world.addParticle(DustParticleOptions.REDSTONE, d1, d2, d3, R, G, B);
        }
    }

    /**
     * {@code WandCoord3D} reads and writes against a parent tag, so the sub tag is lifted out of the
     * custom data component; a write must go back through {@code putTag} since custom data returns a copy.
     */
    protected static @Nullable WandCoord3D readStart(Level level, ItemStack stack) {
        CompoundTag root = new CompoundTag();
        root.put(START_KEY, NBTHelper.getTag(stack, START_KEY));
        return WandCoord3D.getFromNBT(level, root, START_KEY);
    }

    protected static void writeStart(ItemStack stack, WandCoord3D coord) {
        CompoundTag root = new CompoundTag();
        coord.writeToNBT(root, START_KEY);
        NBTHelper.putTag(stack, START_KEY, root.getCompoundOrEmpty(START_KEY));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        Level worldIn = context.getLevel();
        Player playerIn = context.getPlayer();
        InteractionHand hand = context.getHand();
        boolean isFree = WandsCommonMod.COMMON_CONFIG.freeBuildMode.get() || playerIn.isCreative();

        final BlockState clicked = worldIn.getBlockState(pos);
        BlockState state = clicked;

        // Grass builds as dirt since it can't be paid for out of the inventory; the building wand grasses the finished surface back over.
        if (state.getBlock() == Blocks.GRASS_BLOCK) {
            state = Blocks.DIRT.defaultBlockState();
        }

        WandCoord3D clicked_current = new WandCoord3D(pos, state);

        if (isIncompatible(state)) {
            error(playerIn, clicked_current, "cantbuild");
            return InteractionResult.SUCCESS;
        }

        ItemStack stack = playerIn.getItemInHand(hand);
        WandCoord3D start = readStart(worldIn, stack);

        if (start == null) {
            SoundType soundType = Services.LEVEL_PROPERTIES.getSoundType(worldIn, pos, null);
            worldIn.playSound((Player) null, pos, soundType.getBreakSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);

            writeStart(stack, clicked_current);

            particles(worldIn, clicked_current, 0);

            NBTHelper.putBoolean(stack, FIRST_USE_KEY, false);
            return InteractionResult.SUCCESS;
        } else {

            if (NBTHelper.getBoolean(stack, FIRST_USE_KEY)) {
                NBTHelper.removeTag(stack, START_KEY);
                error(playerIn, clicked_current, "nostart");
                return InteractionResult.SUCCESS;
            }

            WandCoord3D.findEnds(start, clicked_current);

            if (isTooFar(start, clicked_current, stack)) {
                NBTHelper.removeTag(stack, START_KEY);
                error(playerIn, clicked_current, "toofar");
                return InteractionResult.SUCCESS;
            }

            boolean damage = this.doEffect(worldIn, playerIn, hand, start, clicked_current, state, clicked);

            if (damage) {
                NBTHelper.putBoolean(stack, FIRST_USE_KEY, true);
                if (!isFree) {
                    NBTHelper.removeTag(stack, START_KEY);
                    stack.hurtAndBreak(1, playerIn, hand);
                    return InteractionResult.SUCCESS;
                }
            }
        }

        // Clear out start if we somehow pop out one of the ifs above
        NBTHelper.removeTag(stack, START_KEY);
        return InteractionResult.SUCCESS;
    }

    protected boolean isIncompatible(BlockState state) {
        return false;
    }
}
