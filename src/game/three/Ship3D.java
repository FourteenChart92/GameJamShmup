package game.three;

import org.joml.*;

public abstract class Ship3D extends Entity3D
{
	public Ship3D(Vector3f pos, Hitbox3D hitbox)
	{
		super(pos, hitbox);
	}
}