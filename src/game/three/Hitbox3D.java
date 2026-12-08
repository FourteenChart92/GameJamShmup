package game.three;

import org.joml.*;

public class Hitbox3D
{
	public Vector3f pos, rot;
	public float w, h, d;
	
	public Hitbox3D(Vector3f pos, float w, float h, float d, Vector3f rot)
	{
		this.pos = pos;
		this.w = w;
		this.h = h;
		this.d = d;
		this.rot = rot;
	}
	
	public boolean colliding(Hitbox3D other)
	{
		// do shit I dunno (but 3D)
		
		return false;
	}
}