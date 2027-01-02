package paulevs.betternether.asm;

import net.minecraft.launchwrapper.IClassTransformer;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class BNTransformer implements IClassTransformer
{
	private static final String HOOKS = "paulevs/betternether/asm/BNHooks";
	private static final String STATE_DESC = "Lnet/minecraft/block/state/IBlockState;";

	@Override
	public byte[] transform(String name, String transformedName, byte[] basicClass)
	{
		if (basicClass == null)
		{
			return null;
		}
		if ("net/minecraft/inventory/ContainerWorkbench".equals(name))
		{
			return patchWorkbench(basicClass);
		}
		if ("net/minecraft/block/BlockNetherWart".equals(name))
		{
			return patchNetherWart(basicClass);
		}
		if ("net/minecraft/block/BlockLiquid".equals(name))
		{
			return patchLiquid(basicClass);
		}
		if ("net/minecraft/item/ItemMap".equals(name))
		{
			return patchItemMap(basicClass);
		}
		if ("net/minecraft/entity/player/EntityPlayer".equals(name))
		{
			return patchEntityPlayer(basicClass);
		}
		if ("net/minecraft/client/renderer/entity/layers/LayerBipedArmor".equals(name))
		{
			return patchArmorLayer(basicClass);
		}
		if ("net/minecraft/client/renderer/EntityRenderer".equals(name))
		{
			return patchEntityRenderer(basicClass);
		}
		if ("net/minecraft/tileentity/TileEntityFurnace".equals(name))
		{
			return patchFurnace(basicClass);
		}
		return basicClass;
	}

	private static byte[] patchFurnace(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "update", "()V");
		if (method == null)
		{
			method = findMethod(node, "func_73660_a", "()V");
		}
		if (method == null)
		{
			return basicClass;
		}
		AbstractInsnNode anchor = null;
		for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext())
		{
			if (insn.getOpcode() == Opcodes.INVOKESTATIC && insn instanceof MethodInsnNode)
			{
				MethodInsnNode call = (MethodInsnNode) insn;
				if ("net/minecraft/tileentity/TileEntityFurnace".equals(call.owner)
						&& ("getItemBurnTime".equals(call.name) || "func_145952_a".equals(call.name))
						&& "(Lnet/minecraft/item/ItemStack;)I".equals(call.desc))
				{
					anchor = call;
					break;
				}
			}
		}
		if (anchor == null)
		{
			return basicClass;
		}
		AbstractInsnNode target = null;
		for (AbstractInsnNode insn = anchor.getNext(); insn != null; insn = insn.getNext())
		{
			if (insn.getOpcode() == Opcodes.PUTFIELD && insn instanceof org.objectweb.asm.tree.FieldInsnNode)
			{
				org.objectweb.asm.tree.FieldInsnNode field = (org.objectweb.asm.tree.FieldInsnNode) insn;
				if ("currentItemBurnTime".equals(field.name) || "field_145963_i".equals(field.name))
				{
					target = insn;
					break;
				}
			}
		}
		if (target == null)
		{
			return basicClass;
		}
		InsnList hook = new InsnList();
		hook.add(new VarInsnNode(Opcodes.ALOAD, 0));
		hook.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "onFurnaceFuelConsumed",
				"(Lnet/minecraft/tileentity/TileEntityFurnace;)V", false));
		method.instructions.insert(target, hook);
		return write(node);
	}

	private static byte[] patchEntityRenderer(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "setupFog", "(IF)V");
		if (method == null)
		{
			method = findMethod(node, "func_78468_a", "(IF)V");
		}
		if (method == null)
		{
			return basicClass;
		}
		String farField = null;
		for (org.objectweb.asm.tree.FieldNode field : node.fields)
		{
			if ("F".equals(field.desc) && ("farPlaneDistance".equals(field.name) || "field_78530_s".equals(field.name)))
			{
				farField = field.name;
				break;
			}
		}
		if (farField == null)
		{
			return basicClass;
		}
		boolean changed = false;
		for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext())
		{
			if (insn.getOpcode() == Opcodes.RETURN)
			{
				InsnList call = new InsnList();
				call.add(new VarInsnNode(Opcodes.ALOAD, 0));
				call.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.GETFIELD,
						"net/minecraft/client/renderer/EntityRenderer", farField, "F"));
				call.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "applyNetherFogRange", "(F)V", false));
				method.instructions.insertBefore(insn, call);
				changed = true;
			}
		}
		return changed ? write(node) : basicClass;
	}

	private static byte[] patchWorkbench(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "canInteractWith", "(Lnet/minecraft/entity/player/EntityPlayer;)Z");
		if (method == null)
		{
			return basicClass;
		}
		InsnList test = new InsnList();
		test.add(new VarInsnNode(Opcodes.ALOAD, 0));
		test.add(new VarInsnNode(Opcodes.ALOAD, 1));
		test.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "canUseWorkbench",
				"(Lnet/minecraft/inventory/ContainerWorkbench;Lnet/minecraft/entity/player/EntityPlayer;)Z", false));
		InsnList body = new InsnList();
		body.add(new InsnNode(Opcodes.ICONST_1));
		body.add(new InsnNode(Opcodes.IRETURN));
		if (!ifAtHead(node, method, test, body))
		{
			return basicClass;
		}
		return write(node);
	}

	private static byte[] patchNetherWart(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "updateTick",
				"(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;" + STATE_DESC + "Ljava/util/Random;)V");
		if (method == null)
		{
			return basicClass;
		}
		InsnList test = new InsnList();
		test.add(new VarInsnNode(Opcodes.ALOAD, 1));
		test.add(new VarInsnNode(Opcodes.ALOAD, 2));
		test.add(new VarInsnNode(Opcodes.ALOAD, 3));
		test.add(new VarInsnNode(Opcodes.ALOAD, 4));
		test.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "netherWartTick",
				"(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;" + STATE_DESC + "Ljava/util/Random;)Z", false));
		InsnList body = new InsnList();
		body.add(new InsnNode(Opcodes.RETURN));
		if (!ifAtHead(node, method, test, body))
		{
			return basicClass;
		}
		return write(node);
	}

	private static byte[] patchLiquid(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "randomDisplayTick",
				"(" + STATE_DESC + "Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Ljava/util/Random;)V");
		if (method == null)
		{
			return basicClass;
		}
		InsnList call = new InsnList();
		call.add(new VarInsnNode(Opcodes.ALOAD, 1));
		call.add(new VarInsnNode(Opcodes.ALOAD, 2));
		call.add(new VarInsnNode(Opcodes.ALOAD, 3));
		call.add(new VarInsnNode(Opcodes.ALOAD, 4));
		call.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "lavaParticles",
				"(" + STATE_DESC + "Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Ljava/util/Random;)V", false));
		method.instructions.insert(call);
		return write(node);
	}

	private static byte[] patchItemMap(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "updateMapData",
				"(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/storage/MapData;)V");
		if (method == null)
		{
			return basicClass;
		}
		InsnList test = new InsnList();
		test.add(new VarInsnNode(Opcodes.ALOAD, 1));
		test.add(new VarInsnNode(Opcodes.ALOAD, 2));
		test.add(new VarInsnNode(Opcodes.ALOAD, 3));
		test.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "updateNetherMap",
				"(Lnet/minecraft/world/World;Lnet/minecraft/entity/Entity;Lnet/minecraft/world/storage/MapData;)Z", false));
		InsnList body = new InsnList();
		body.add(new InsnNode(Opcodes.RETURN));
		if (!ifAtHead(node, method, test, body))
		{
			return basicClass;
		}
		return write(node);
	}

	private static byte[] patchEntityPlayer(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = findMethod(node, "getBedSpawnLocation",
				"(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Z)Lnet/minecraft/util/math/BlockPos;");
		if (method == null)
		{
			return basicClass;
		}
		InsnList test = new InsnList();
		test.add(new VarInsnNode(Opcodes.ALOAD, 0));
		test.add(new VarInsnNode(Opcodes.ALOAD, 1));
		test.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "hasStatueSpawn",
				"(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z", false));
		InsnList body = new InsnList();
		body.add(new VarInsnNode(Opcodes.ALOAD, 0));
		body.add(new VarInsnNode(Opcodes.ALOAD, 1));
		body.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "getStatueSpawn",
				"(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;", false));
		body.add(new InsnNode(Opcodes.ARETURN));
		if (!ifAtHead(node, method, test, body))
		{
			return basicClass;
		}
		return write(node);
	}

	private static byte[] patchArmorLayer(byte[] basicClass)
	{
		ClassNode node = read(basicClass);
		MethodNode method = null;
		String fieldLeggings = null;
		String fieldArmor = null;
		for (MethodNode candidate : node.methods)
		{
			if ("()V".equals(candidate.desc) && named(candidate.name, "initArmor", "func_177177_a"))
			{
				method = candidate;
				if ("initArmor".equals(candidate.name))
				{
					fieldLeggings = "modelLeggings";
					fieldArmor = "modelArmor";
				}
				else
				{
					fieldLeggings = "field_177189_c";
					fieldArmor = "field_177186_d";
				}
				break;
			}
		}
		if (method == null)
		{
			return basicClass;
		}
		InsnList test = new InsnList();
		test.add(new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, "useThinArmor", "()Z", false));
		InsnList body = new InsnList();
		body.add(new VarInsnNode(Opcodes.ALOAD, 0));
		body.add(new TypeInsnNode(Opcodes.NEW, "paulevs/betternether/client/BNThinArmorModel"));
		body.add(new InsnNode(Opcodes.DUP));
		body.add(new org.objectweb.asm.tree.LdcInsnNode(Float.valueOf(0.5F)));
		body.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "paulevs/betternether/client/BNThinArmorModel",
				"<init>", "(F)V", false));
		body.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.PUTFIELD,
				"net/minecraft/client/renderer/entity/layers/LayerBipedArmor", fieldLeggings,
				"Lnet/minecraft/client/model/ModelBase;"));
		body.add(new VarInsnNode(Opcodes.ALOAD, 0));
		body.add(new TypeInsnNode(Opcodes.NEW, "paulevs/betternether/client/BNThinArmorModel"));
		body.add(new InsnNode(Opcodes.DUP));
		body.add(new org.objectweb.asm.tree.LdcInsnNode(Float.valueOf(1.0F)));
		body.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, "paulevs/betternether/client/BNThinArmorModel",
				"<init>", "(F)V", false));
		body.add(new org.objectweb.asm.tree.FieldInsnNode(Opcodes.PUTFIELD,
				"net/minecraft/client/renderer/entity/layers/LayerBipedArmor", fieldArmor,
				"Lnet/minecraft/client/model/ModelBase;"));
		body.add(new InsnNode(Opcodes.RETURN));
		if (!ifAtHead(node, method, test, body))
		{
			return basicClass;
		}
		return write(node);
	}

	private static MethodNode findMethod(ClassNode node, String name, String desc)
	{
		for (MethodNode method : node.methods)
		{
			if (name.equals(method.name) && desc.equals(method.desc))
			{
				return method;
			}
		}
		return null;
	}

	private static boolean named(String name, String mcpName, String srgName)
	{
		return mcpName.equals(name) || srgName.equals(name);
	}

	private static ClassNode read(byte[] bytes)
	{
		ClassNode node = new ClassNode();
		new ClassReader(bytes).accept(node, 0);
		return node;
	}

	private static byte[] write(ClassNode node)
	{
		ClassWriter writer = new ClassWriter(1);
		node.accept(writer);
		return writer.toByteArray();
	}

	private static boolean ifAtHead(ClassNode node, MethodNode method, InsnList test, InsnList body)
	{
		AbstractInsnNode first = method.instructions.getFirst();
		while (first != null && first.getOpcode() < 0)
		{
			if (first instanceof FrameNode)
			{
				return false;
			}
			first = first.getNext();
		}
		LabelNode skip = new LabelNode();
		InsnList insns = new InsnList();
		insns.add(test);
		insns.add(new JumpInsnNode(Opcodes.IFEQ, skip));
		insns.add(body);
		insns.add(skip);
		if ((node.version & 0xFFFF) >= 50)
		{
			insns.add(new FrameNode(Opcodes.F_SAME, 0, null, 0, null));
		}
		method.instructions.insert(insns);
		return true;
	}
}
