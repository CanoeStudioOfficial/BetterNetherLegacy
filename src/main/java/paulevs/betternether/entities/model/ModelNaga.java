package paulevs.betternether.entities.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

/**
 * 1.12.2 移植高版本 ModelNaga：完整尾节、背刺几何与游动/地面动画。
 */
public class ModelNaga extends ModelBase
{
	private static final int SPIKE_COUNT = 8;
	private static final int TAIL_COUNT = 4;

	private final ModelRenderer head;
	private final ModelRenderer body;
	private final ModelRenderer[] tail = new ModelRenderer[TAIL_COUNT];
	private final ModelRenderer[] spikes = new ModelRenderer[SPIKE_COUNT];
	private float maxAngle = 0.1F;

	public ModelNaga()
	{
		this.textureWidth = 64;
		this.textureHeight = 64;

		this.head = new ModelRenderer(this, 0, 0);
		this.head.setRotationPoint(0.0F, -9.0F, 0.0F);
		this.head.addBox(-5.0F, -10.0F, -7.0F, 10, 10, 10);

		this.body = new ModelRenderer(this, 40, 0);
		this.body.setRotationPoint(0.0F, -10.0F, 0.0F);
		this.body.addBox(-2.0F, 0.0F, -1.0F, 4, 20, 2);
		this.body.setTextureOffset(0, 20);
		this.body.addBox(-5.0F, 3.0F, -6.0F, 10, 16, 6);

		this.spikes[0] = new ModelRenderer(this, 33, 25);
		this.spikes[0].addBox(0.0F, 0.0F, 0.0F, 10, 18, 0);
		this.spikes[0].rotateAngleY = (float) Math.toRadians(-40.0D);
		this.body.addChild(this.spikes[0]);

		this.spikes[1] = new ModelRenderer(this, 33, 25);
		this.spikes[1].addBox(0.0F, 0.0F, 0.0F, 10, 18, 0);
		this.spikes[1].rotateAngleY = (float) Math.toRadians(-140.0D);
		this.body.addChild(this.spikes[1]);

		float[] tailPitch = new float[] {
				(float) Math.toRadians(45.0F),
				(float) Math.toRadians(45.0F),
				0.0F,
				0.0F
		};

		ModelRenderer tailParent = this.body;
		for (int i = 0; i < TAIL_COUNT; i++)
		{
			int height = (TAIL_COUNT - i) * 4 / TAIL_COUNT;
			if (height < 2)
			{
				height = 2;
			}
			int width = Math.round((float) height / 2.0F);
			if (width < 1)
			{
				width = 1;
			}

			ModelRenderer segment = new ModelRenderer(this, 40, 0);
			segment.addBox(-height * 0.5F, 0.0F, -width * 0.5F, height, 20, width);
			segment.setRotationPoint(0.0F, 19.0F, 0.0F);
			segment.rotateAngleX = tailPitch[i];
			tailParent.addChild(segment);
			this.tail[i] = segment;
			tailParent = segment;

			if (i < TAIL_COUNT - 1)
			{
				int px = 32 + (12 - height * 3);
				int index = (i << 1) + 2;

				this.spikes[index] = new ModelRenderer(this, px, 22);
				this.spikes[index].addBox(0.0F, 0.0F, 0.0F, height * 3, 20, 0);
				this.spikes[index].rotateAngleY = (float) Math.toRadians(-60.0D);
				segment.addChild(this.spikes[index]);

				index++;
				this.spikes[index] = new ModelRenderer(this, px, 22);
				this.spikes[index].addBox(0.0F, 0.0F, 0.0F, height * 3, 20, 0);
				this.spikes[index].rotateAngleY = (float) Math.toRadians(-120.0D);
				segment.addChild(this.spikes[index]);
			}
		}
	}

	@Override
	public void render(Entity entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale)
	{
		this.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, entityIn);
		this.head.render(scale);
		this.body.render(scale);
	}

	@Override
	public void setRotationAngles(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, Entity entityIn)
	{
		float pitch = entityIn != null && entityIn.isInWater() ? 1.0F : 0.0F;
		boolean isSwimming = entityIn != null && entityIn.isInWater();
		boolean isMovingOnGround = entityIn != null && entityIn.onGround
				&& (Math.abs(entityIn.motionX) > 0.01D || Math.abs(entityIn.motionZ) > 0.01D);

		this.head.rotateAngleY = netHeadYaw * 0.017453292F;
		if (pitch > 0.0F)
		{
			if (isSwimming)
			{
				this.head.rotateAngleX = this.lerpAngle(this.head.rotateAngleX, -0.7853982F, pitch);
			}
			else
			{
				this.head.rotateAngleX = this.lerpAngle(this.head.rotateAngleX, headPitch * 0.017453292F, pitch);
			}
		}
		else
		{
			this.head.rotateAngleX = headPitch * 0.017453292F;
		}

		double speed = isMovingOnGround ? 6.0D : 0.5D;
		this.maxAngle = this.lerpAngle(this.maxAngle, speed > 1.0D ? 0.1F : 0.5F, 0.03F);
		double animation = ageInTicks * speed / 20.0D;
		float angle = (float) Math.sin(animation) * this.maxAngle * 0.3F;
		float startAngle = angle;
		this.tail[0].rotateAngleY = angle;
		for (int i = 1; i < this.tail.length; i++)
		{
			angle = (float) Math.atan(Math.sin(i * 1.7D + animation)) * this.maxAngle;
			this.tail[i].rotateAngleZ = angle - startAngle;
			startAngle += angle;
		}

		for (int i = 0; i < this.spikes.length; i++)
		{
			float yaw = ((i & 1) == 0)
					? (float) Math.toRadians(-50.0D + Math.sin(animation * 0.4D + i / 2.0D) * 10.0D)
					: (float) Math.toRadians(-110.0D - Math.sin(animation * 0.4D + i / 2.0D) * 10.0D);
			this.spikes[i].rotateAngleY = yaw;
		}
	}

	private float lerpAngle(float from, float to, float position)
	{
		float angle = (to - from) % 6.2831855F;
		if (angle < -3.1415927F)
		{
			angle += 6.2831855F;
		}
		if (angle >= 3.1415927F)
		{
			angle -= 6.2831855F;
		}
		return from + position * angle;
	}
}
