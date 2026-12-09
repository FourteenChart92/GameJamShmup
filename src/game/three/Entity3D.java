package game.three;

import org.joml.*;

public class Entity3D
{
	Vector3f pos;
	Hitbox3D hitbox;
	
	public Entity3D(Vector3f pos, Hitbox3D hitbox)
	{
		this.pos = pos;
		this.hitbox = hitbox;
	}
	
	public Hitbox3D getHitbox()
	{
		return hitbox;
	}
	
	public void updatePos(Vector3f pos, Vector3f rot)
	{
		this.pos.x = pos.x;
		this.pos.y = pos.y;
		this.pos.z = pos.z;
		
		hitbox.pos = this.pos;
		hitbox.rot = rot;
	}
	
	public boolean colliding(Entity3D other)
	{
		return hitbox.colliding(other.hitbox);
	}
}