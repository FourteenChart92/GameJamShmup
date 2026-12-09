package game.two;

import org.joml.*;

public class Entity2D
{
	public boolean onLevel;
	Vector2f pos;
	Hitbox2D hitbox;
	
	public Entity2D(Vector2f pos, Hitbox2D hitbox)
	{
		this.onLevel = true;
		this.pos = pos;
		this.hitbox = hitbox;
	}
	
	public Hitbox2D getHitbox()
	{
		return hitbox;
	}
	
	public void setParent(Entity parent)
	{
		this.parent = parent;
	}
	
	public void updatePos(Vector3f pos, Vector3f rot)
	{
		this.pos.x = pos.x;
		this.pos.y = pos.z;
		
		hitbox.pos = this.pos;
		hitbox.r = rot.y;
	}
	
	public boolean colliding(Entity2D other)
	{
		return hitbox.colliding(other.hitbox);
	}
}