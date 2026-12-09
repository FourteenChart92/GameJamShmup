package game.two;

import org.joml.*;

public abstract class Ship2D extends Entity2D
{
	public Ship2D(Vector2f pos, Hitbox2D hitbox)
	{
		super(pos, hitbox);
	}
}