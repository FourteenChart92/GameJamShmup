package game.two;

import org.joml.*;

public abstract class Projectile2D extends Entity2D
{
	public Projectile2D(Vector2f pos, Hitbox2D hitbox)
	{
		super(pos, hitbox);
	}
}