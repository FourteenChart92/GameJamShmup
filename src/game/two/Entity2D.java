package game.two;

import org.joml.*;

public class Entity2D
{
	public boolean onLevel;
	Vector2f pos;
	Hitbox2D[] hitboxes;
	
	public Entity2D(Vector2f pos, Hitbox2D[] hitboxes)
	{
		this.onLevel = true;
		this.pos = pos;
		this.hitboxes = hitboxes;
	}
	
	public Hitbox2D[] getHitboxes()
	{
		return hitboxes;
	}
	
	public void updatePos(Vector3f pos, Vector3f rot)
	{
		this.pos.x = pos.x;
		this.pos.y = pos.z;
		
		for (Hitbox2D hitbox : hitboxes) {
			hitbox.pos = new Vector2f(this.pos).add(hitbox.offset);
			hitbox.r = rot.y;
		}
	}
	
	public boolean colliding(Entity2D other)
	{
		for (Hitbox2D hitbox : hitboxes) {
			for (Hitbox2D oHit : other.hitboxes) {
				if (hitbox.colliding(oHit))
					return true;
			}
		}
		
		return false;
	}
}