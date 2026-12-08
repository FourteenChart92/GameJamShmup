package game.three;

import org.joml.*;

public abstract class Entity3D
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
	
	public void update(double dt)
	{
		updateLogic(dt);
	}
	
	public void updatePos(Vector3f pos)
	{
		this.pos.x = pos.x;
		this.pos.y = pos.y;
		this.pos.z = pos.z;
		
		hitbox.pos = this.pos;
	}
	
	public boolean colliding(Entity3D other)
	{
		return hitbox.colliding(other.hitbox);
	}
	
	public abstract void updateLogic(double dt);
}