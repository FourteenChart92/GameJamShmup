package game.two;

import org.joml.*;

import game.Entity;

public abstract class Entity2D
{
	public boolean onLevel;
	Vector2f pos;
	Hitbox2D hitbox;
	Entity parent;
	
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