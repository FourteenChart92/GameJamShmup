package game.three;

import org.joml.*;

public abstract class Projectile3D extends Entity3D
{
	public Projectile3D(Vector3f pos, Hitbox3D hitbox)
	{
		super(pos, hitbox);
	}
}