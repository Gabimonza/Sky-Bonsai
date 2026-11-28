package com.skybonsai.block.entity;

import com.skybonsai.registry.ModBlockEntities;
import com.skybonsai.util.BonsaiDrops;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities.Item;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class BonsaiPotBlockEntity extends BlockEntity {
   private ItemStack soil = ItemStack.EMPTY;
   private ItemStack sapling = ItemStack.EMPTY;
   private int growthTicks = 0;
   private int maxGrowthTicks = 600;
   private boolean isHopping = false;
   private final ItemStacksResourceHandler buffer = new ItemStacksResourceHandler(6) {
      @Override
      protected void onContentsChanged(int slot, ItemStack previousContents) {
         BonsaiPotBlockEntity.this.setChanged();
      }
   };

   public BonsaiPotBlockEntity(BlockPos pos, BlockState state) {
      super((BlockEntityType)ModBlockEntities.BONSAI_POT.get(), pos, state);
   }

   public BonsaiPotBlockEntity(BlockPos pos, BlockState state, boolean isHopping) {
      super((BlockEntityType)ModBlockEntities.BONSAI_POT.get(), pos, state);
      this.isHopping = isHopping;
   }

   public void tick(Level level, BlockPos pos, BlockState state) {
      if (level != null && !level.isClientSide()) {
         if (this.hasSoil() && this.hasSapling()) {
            if (this.growthTicks < this.maxGrowthTicks) {
               this.growthTicks++;
               this.setChanged();
               if (this.growthTicks % 10 == 0) {
                  level.sendBlockUpdated(pos, state, state, 3);
               }
            } else if (this.isHopping) {
               this.harvestAndExport();
            }
         }

         if (this.isHopping && level.getGameTime() % 10L == 0L) {
            this.pushBufferDown();
         }
      }
   }

   public void harvestAndExport() {
      if (this.level != null && !this.level.isClientSide()) {
         for (ItemStack drop : BonsaiDrops.getDrops(this.sapling, this.level.getRandom())) {
            ItemStack remaining = this.exportItem(drop);
            if (!remaining.isEmpty()) {
               for (int slot = 0; slot < this.buffer.size(); slot++) {
                  remaining = this.insertIntoBuffer(slot, remaining);
                  if (remaining.isEmpty()) {
                     break;
                  }
               }
            }
         }

         this.growthTicks = 0;
         this.setChanged();
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   private ItemStack insertIntoBuffer(int slot, ItemStack stack) {
      if (stack.isEmpty()) {
         return stack;
      }

      try (Transaction tx = Transaction.openRoot()) {
         int inserted = this.buffer.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
         if (inserted == 0) {
            return stack;
         }

         tx.commit();
         ItemStack remaining = stack.copy();
         remaining.shrink(inserted);
         return remaining;
      }
   }

   public ItemStack exportItem(ItemStack stack) {
      if (this.level != null && !stack.isEmpty()) {
         BlockPos targetPos = this.getBlockPos().below();
         ResourceHandler<ItemResource> targetHandler = (ResourceHandler<ItemResource>)this.level.getCapability(Item.BLOCK, targetPos, Direction.UP);
         if (targetHandler != null) {
            Transaction tx = Transaction.openRoot();

            ItemStack var8;
            label59: {
               try {
                  int inserted = targetHandler.insert(ItemResource.of(stack), stack.getCount(), tx);
                  if (inserted > 0) {
                     tx.commit();
                     ItemStack remaining = stack.copy();
                     remaining.shrink(inserted);
                     var8 = remaining;
                     break label59;
                  }
               } catch (Throwable var10) {
                  if (tx != null) {
                     try {
                        tx.close();
                     } catch (Throwable var9) {
                        var10.addSuppressed(var9);
                     }
                  }

                  throw var10;
               }

               if (tx != null) {
                  tx.close();
               }

               return stack;
            }

            if (tx != null) {
               tx.close();
            }

            return var8;
         } else {
            return this.level.getBlockEntity(targetPos) instanceof Container container
               ? HopperBlockEntity.addItem(null, container, stack, Direction.UP)
               : stack;
         }
      } else {
         return stack;
      }
   }

   public List<ItemStack> harvestManual() {
      if (this.level == null) {
         return List.of();
      } else {
         List<ItemStack> drops = BonsaiDrops.getDrops(this.sapling, this.level.getRandom());
         this.growthTicks = 0;
         this.setChanged();
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
         return drops;
      }
   }

   private void pushBufferDown() {
      if (this.level != null) {
         for (int i = 0; i < this.buffer.size(); i++) {
            ItemStack stack = this.buffer.getResource(i).toStack(this.buffer.getAmountAsInt(i));
            if (!stack.isEmpty()) {
               ItemStack remaining = this.exportItem(stack);
               try (Transaction tx = Transaction.openRoot()) {
                  this.buffer.set(i, ItemResource.of(remaining), remaining.getCount());
                  tx.commit();
               }
               if (remaining.getCount() != stack.getCount()) {
                  this.setChanged();
               }
            }
         }
      }
   }

   public void boostGrowth(int ticks) {
      if (this.hasSoil() && this.hasSapling()) {
         this.growthTicks += ticks;
         if (this.growthTicks >= this.maxGrowthTicks) {
            this.growthTicks = this.maxGrowthTicks;
            if (this.isHopping) {
               this.harvestAndExport();
               return;
            }
         }

         this.setChanged();
         if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
         }
      }
   }

   public boolean hasSoil() {
      return !this.soil.isEmpty();
   }

   public boolean hasSapling() {
      return !this.sapling.isEmpty();
   }

   public boolean isMature() {
      return this.hasSapling() && this.growthTicks >= this.maxGrowthTicks;
   }

   public float getGrowthRatio() {
      return this.maxGrowthTicks <= 0 ? 1.0F : Math.min(1.0F, (float)this.growthTicks / this.maxGrowthTicks);
   }

   public ItemStack getSoil() {
      return this.soil;
   }

   public void setSoil(ItemStack soil) {
      this.soil = soil;
      this.growthTicks = 0;
      this.setChanged();
      if (this.level != null && !this.level.isClientSide()) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   public ItemStack getSapling() {
      return this.sapling;
   }

   public void setSapling(ItemStack sapling) {
      this.sapling = sapling;
      this.growthTicks = 0;
      this.setChanged();
      if (this.level != null && !this.level.isClientSide()) {
         this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
      }
   }

   public boolean isHopping() {
      return this.isHopping;
   }

   public void setHopping(boolean hopping) {
      this.isHopping = hopping;
      this.setChanged();
   }

   public ResourceHandler<ItemResource> getBuffer() {
      return this.buffer;
   }

   public void dropsContents(Level level, BlockPos pos) {
      if (!this.soil.isEmpty()) {
         Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.soil);
      }

      if (!this.sapling.isEmpty()) {
         Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.sapling);
      }

      for (int i = 0; i < this.buffer.size(); i++) {
         ItemStack stack = this.buffer.getResource(i).toStack(this.buffer.getAmountAsInt(i));
         if (!stack.isEmpty()) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
         }
      }
   }

   protected void saveAdditional(ValueOutput output) {
      super.saveAdditional(output);
      output.putInt("growthTicks", this.growthTicks);
      output.putInt("maxGrowthTicks", this.maxGrowthTicks);
      output.putBoolean("isHopping", this.isHopping);
      if (!this.soil.isEmpty()) {
         output.store("soil", ItemStack.CODEC, this.soil);
      }

      if (!this.sapling.isEmpty()) {
         output.store("sapling", ItemStack.CODEC, this.sapling);
      }

      this.buffer.serialize(output);
   }

   protected void loadAdditional(ValueInput input) {
      super.loadAdditional(input);
      this.growthTicks = input.getIntOr("growthTicks", 0);
      this.maxGrowthTicks = input.getIntOr("maxGrowthTicks", 600);
      this.isHopping = input.getBooleanOr("isHopping", false);
      this.soil = input.read("soil", ItemStack.CODEC).orElse(ItemStack.EMPTY);
      this.sapling = input.read("sapling", ItemStack.CODEC).orElse(ItemStack.EMPTY);
      this.buffer.deserialize(input);
   }

   public Packet<ClientGamePacketListener> getUpdatePacket() {
      return ClientboundBlockEntityDataPacket.create(this);
   }

   public CompoundTag getUpdateTag(Provider registries) {
      CompoundTag tag = super.getUpdateTag(registries);
      tag.putInt("growthTicks", this.growthTicks);
      tag.putInt("maxGrowthTicks", this.maxGrowthTicks);
      tag.putBoolean("isHopping", this.isHopping);
      if (!this.soil.isEmpty()) {
         ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.soil).result().ifPresent(t -> tag.put("soil", t));
      }

      if (!this.sapling.isEmpty()) {
         ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.sapling).result().ifPresent(t -> tag.put("sapling", t));
      }

      return tag;
   }
}
