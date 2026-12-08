package game.two;

import org.joml.*;

public class Hitbox2D
{
	public Vector2f pos;
	public float w, h, r;
	
	public Hitbox2D(Vector2f pos, float w, float h, float r)
	{
		this.pos = pos;
		this.w = w;
		this.h = h;
		this.r = r;
	}
	
	public boolean colliding(Hitbox2D other)
	{
		// do shit I dunno
		
		return false;
	}
}