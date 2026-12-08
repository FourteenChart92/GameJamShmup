package game.two;

import org.joml.*;

public abstract class Entity2D
{
	boolean onLevel;
	Vector2f pos;
	Hitbox2D hitbox;
	
	public Entity2D(Vector2f pos, Hitbox2D hitbox)
	{
		this.pos = pos;
		this.hitbox = hitbox;
	}
	
	public Hitbox2D getHitbox()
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
		this.pos.y = pos.z;
		
		hitbox.pos = this.pos;
	}
	
	public boolean colliding(Entity2D other)
	{
		return hitbox.colliding(other.hitbox);
	}
	
	public abstract void updateLogic(double dt);
}